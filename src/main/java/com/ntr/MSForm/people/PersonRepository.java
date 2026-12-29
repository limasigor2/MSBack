package com.ntr.MSForm.people;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {

	Optional<Person> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	Optional<Person> findByEmailIgnoreCaseAndIdNot(String email, Long id);

	List<Person> findAllByRoleAndActiveTrue(PersonRole role);
}
