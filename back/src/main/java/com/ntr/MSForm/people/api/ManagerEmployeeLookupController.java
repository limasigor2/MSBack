package com.ntr.MSForm.people.api;

import java.util.List;

import com.ntr.MSForm.people.PersonService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class ManagerEmployeeLookupController {

	private final PersonService personService;

	public ManagerEmployeeLookupController(PersonService personService) {
		this.personService = personService;
	}

	@GetMapping("/lookup")
	public List<EmployeeLookupResponse> lookup(
			@RequestParam(required = false, defaultValue = "") String search,
			@AuthenticationPrincipal Jwt jwt) {
		return personService.lookupActiveEmployees(
				search,
				Long.parseLong(jwt.getSubject()),
				jwt.getClaimAsStringList("roles"));
	}
}
