package com.ntr.MSForm.people.api;

import java.net.URI;

import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.people.PersonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminPersonController {

	private final PersonService personService;

	public AdminPersonController(PersonService personService) {
		this.personService = personService;
	}

	@PostMapping("/employees")
	public ResponseEntity<PersonResponse> createEmployee(@Valid @RequestBody PersonRequest request) {
		return create(PersonRole.EMPLOYEE, "employees", request);
	}

	@GetMapping("/employees/{id}")
	public PersonResponse getEmployee(@PathVariable long id) {
		return personService.get(id, PersonRole.EMPLOYEE);
	}

	@PutMapping("/employees/{id}")
	public PersonResponse updateEmployee(@PathVariable long id, @Valid @RequestBody PersonRequest request) {
		return personService.update(id, PersonRole.EMPLOYEE, request);
	}

	@DeleteMapping("/employees/{id}")
	public ResponseEntity<Void> deleteEmployee(@PathVariable long id) {
		personService.delete(id, PersonRole.EMPLOYEE);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/employees/{id}/restore")
	public PersonResponse restoreEmployee(@PathVariable long id) {
		return personService.restore(id, PersonRole.EMPLOYEE);
	}

	@PostMapping("/managers")
	public ResponseEntity<PersonResponse> createManager(@Valid @RequestBody PersonRequest request) {
		return create(PersonRole.MANAGER, "managers", request);
	}

	@GetMapping("/managers/{id}")
	public PersonResponse getManager(@PathVariable long id) {
		return personService.get(id, PersonRole.MANAGER);
	}

	@PutMapping("/managers/{id}")
	public PersonResponse updateManager(@PathVariable long id, @Valid @RequestBody PersonRequest request) {
		return personService.update(id, PersonRole.MANAGER, request);
	}

	@DeleteMapping("/managers/{id}")
	public ResponseEntity<Void> deleteManager(@PathVariable long id) {
		personService.delete(id, PersonRole.MANAGER);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/managers/{id}/restore")
	public PersonResponse restoreManager(@PathVariable long id) {
		return personService.restore(id, PersonRole.MANAGER);
	}

	private ResponseEntity<PersonResponse> create(PersonRole role, String resource, PersonRequest request) {
		PersonResponse person = personService.create(role, request);
		URI location = URI.create("/api/admin/" + resource + "/" + person.id());
		return ResponseEntity.created(location).body(person);
	}
}
