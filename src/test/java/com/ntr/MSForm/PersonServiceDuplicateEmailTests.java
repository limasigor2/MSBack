package com.ntr.MSForm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.ntr.MSForm.people.DuplicateEmailException;
import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.people.PersonService;
import com.ntr.MSForm.people.api.PersonRequest;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class PersonServiceDuplicateEmailTests {

	private final PersonRepository personRepository = mock(PersonRepository.class);
	private final PersonService personService =
			new PersonService(personRepository, mock(TeamMembershipRepository.class));

	@Test
	void concurrentCreateDuplicateIsTranslatedToConflict() {
		when(personRepository.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
		when(personRepository.saveAndFlush(any(Person.class)))
				.thenThrow(duplicateEmailConstraintViolation());

		assertThatThrownBy(() -> personService.create(
				PersonRole.EMPLOYEE,
				new PersonRequest("Person", "person@example.com", "555-0100")))
				.isInstanceOf(DuplicateEmailException.class);
	}

	@Test
	void concurrentUpdateDuplicateIsTranslatedToConflict() {
		Person person = new Person("Person", "person@example.com", "555-0100", PersonRole.EMPLOYEE, null);
		when(personRepository.findById(1L)).thenReturn(java.util.Optional.of(person));
		when(personRepository.findByEmailIgnoreCaseAndIdNot("other@example.com", 1L))
				.thenReturn(java.util.Optional.empty());
		when(personRepository.saveAndFlush(any(Person.class)))
				.thenThrow(duplicateEmailConstraintViolation());

		assertThatThrownBy(() -> personService.update(
				1L,
				PersonRole.EMPLOYEE,
				new PersonRequest("Person", "other@example.com", "555-0100")))
				.isInstanceOf(DuplicateEmailException.class);
	}

	@Test
	void simultaneousCreatesTranslateTheLosingUniqueConstraintWrite() throws Exception {
		CountDownLatch duplicateChecksComplete = new CountDownLatch(2);
		AtomicInteger writes = new AtomicInteger();
		when(personRepository.existsByEmailIgnoreCase("person@example.com")).thenAnswer(invocation -> {
			duplicateChecksComplete.countDown();
			if (!duplicateChecksComplete.await(5, TimeUnit.SECONDS)) {
				throw new IllegalStateException("Both duplicate checks did not reach the race barrier.");
			}
			return false;
		});
		when(personRepository.saveAndFlush(any(Person.class))).thenAnswer(invocation -> {
			if (writes.incrementAndGet() == 1) {
				return invocation.getArgument(0);
			}
			throw duplicateEmailConstraintViolation();
		});

		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			var first = executor.submit(this::createPerson);
			var second = executor.submit(this::createPerson);
			assertThat(List.of(
					first.get(5, TimeUnit.SECONDS),
					second.get(5, TimeUnit.SECONDS)))
					.containsExactlyInAnyOrder(true, false);
		}
	}

	private boolean createPerson() {
		try {
			personService.create(
					PersonRole.EMPLOYEE,
					new PersonRequest("Person", "person@example.com", "555-0100"));
			return true;
		} catch (DuplicateEmailException exception) {
			return false;
		}
	}

	private static DataIntegrityViolationException duplicateEmailConstraintViolation() {
		ConstraintViolationException cause =
				new ConstraintViolationException("duplicate email", null, "uk_persons_email");
		return new DataIntegrityViolationException("duplicate email", cause);
	}
}
