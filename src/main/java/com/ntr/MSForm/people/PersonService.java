package com.ntr.MSForm.people;

import java.util.List;
import java.util.Locale;

import com.ntr.MSForm.people.api.EmployeeLookupResponse;
import com.ntr.MSForm.people.api.PersonRequest;
import com.ntr.MSForm.people.api.PersonResponse;
import com.ntr.MSForm.teams.TeamMembership;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import com.ntr.MSForm.teams.TeamAccessException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonService {

	private final PersonRepository personRepository;
	private final TeamMembershipRepository membershipRepository;

	public PersonService(PersonRepository personRepository, TeamMembershipRepository membershipRepository) {
		this.personRepository = personRepository;
		this.membershipRepository = membershipRepository;
	}

	@Transactional
	public PersonResponse create(PersonRole role, PersonRequest request) {
		String email = normalizeEmail(request.email());
		if (personRepository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateEmailException();
		}

		Person person = new Person(
				request.name().trim(),
				email,
				request.phone().trim(),
				role,
				null);
		return toResponse(savePerson(person));
	}

	@Transactional(readOnly = true)
	public PersonResponse get(long id, PersonRole role) {
		return toResponse(findPerson(id, role));
	}

	@Transactional
	public PersonResponse update(long id, PersonRole role, PersonRequest request) {
		Person person = findPerson(id, role);
		String email = normalizeEmail(request.email());
		if (personRepository.findByEmailIgnoreCaseAndIdNot(email, id).isPresent()) {
			throw new DuplicateEmailException();
		}

		person.updateProfile(request.name().trim(), email, request.phone().trim());
		return toResponse(savePerson(person));
	}

	@Transactional
	public void delete(long id, PersonRole role) {
		Person person = findPerson(id, role);
		if (!person.isActive()) {
			return;
		}

		person.setActive(false);
		personRepository.save(person);
		List<TeamMembership> activeMemberships =
				membershipRepository.findAllByPerson_IdAndActiveTrue(person.getId());
		activeMemberships.forEach(TeamMembership::removeByPersonDeletion);
		membershipRepository.saveAll(activeMemberships);
	}

	@Transactional
	public PersonResponse restore(long id, PersonRole role) {
		Person person = findPerson(id, role);
		person.setActive(true);
		personRepository.save(person);

		List<TeamMembership> removedMemberships =
				membershipRepository.findAllByPerson_IdAndRemovedByPersonDeletionTrue(person.getId());
		removedMemberships.forEach(TeamMembership::restoreAfterPersonDeletion);
		membershipRepository.saveAll(removedMemberships);
		return toResponse(person);
	}

	@Transactional(readOnly = true)
	public List<EmployeeLookupResponse> lookupActiveEmployees(
			String search,
			long userId,
			List<String> roles) {
		if (!roles.contains("MANAGER")) {
			throw new TeamAccessException();
		}
		personRepository.findById(userId)
				.filter(Person::isActive)
				.filter(person -> person.getRole() == PersonRole.MANAGER)
				.orElseThrow(TeamAccessException::new);

		String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
		return personRepository.findAllByRoleAndActiveTrue(PersonRole.EMPLOYEE).stream()
				.filter(person -> normalizedSearch.isEmpty()
						|| person.getName().toLowerCase(Locale.ROOT).contains(normalizedSearch)
						|| person.getEmail().toLowerCase(Locale.ROOT).contains(normalizedSearch)
						|| person.getPhone().toLowerCase(Locale.ROOT).contains(normalizedSearch))
				.map(person -> new EmployeeLookupResponse(
						person.getId(),
						person.getName(),
						person.getEmail(),
						person.getPhone()))
				.toList();
	}

	private Person findPerson(long id, PersonRole role) {
		return personRepository.findById(id)
				.filter(person -> person.getRole() == role)
				.orElseThrow(PersonNotFoundException::new);
	}

	private Person savePerson(Person person) {
		try {
			return personRepository.saveAndFlush(person);
		} catch (DataIntegrityViolationException exception) {
			if (isDuplicateEmail(exception)) {
				throw new DuplicateEmailException();
			}
			throw exception;
		}
	}

	private static boolean isDuplicateEmail(DataIntegrityViolationException exception) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof ConstraintViolationException violation) {
				return "uk_persons_email".equalsIgnoreCase(violation.getConstraintName());
			}
			cause = cause.getCause();
		}
		return false;
	}

	private static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private static PersonResponse toResponse(Person person) {
		return new PersonResponse(
				person.getId(),
				person.getName(),
				person.getEmail(),
				person.getPhone(),
				person.getRole(),
				person.isActive());
	}
}
