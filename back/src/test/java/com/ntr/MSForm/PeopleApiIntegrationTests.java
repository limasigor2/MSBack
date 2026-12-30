package com.ntr.MSForm;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import com.ntr.MSForm.auth.api.LoginRequest;
import com.ntr.MSForm.auth.api.TokenResponse;
import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.people.api.PersonResponse;
import com.ntr.MSForm.teams.Team;
import com.ntr.MSForm.teams.TeamMembership;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import com.ntr.MSForm.teams.TeamRepository;
import com.ntr.MSForm.forms.FormDraftRepository;
import com.ntr.MSForm.forms.FormRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PeopleApiIntegrationTests {

	private static final String ADMIN_EMAIL = "admin@example.com";
	private static final String ADMIN_PASSWORD = "admin-password";

	@LocalServerPort
	private int port;

	@Autowired
	private PersonRepository personRepository;

	@Autowired
	private TeamRepository teamRepository;

	@Autowired
	private TeamMembershipRepository membershipRepository;

	@Autowired
	private FormDraftRepository formDraftRepository;

	@Autowired
	private FormRepository formRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtDecoder jwtDecoder;

	private RestTestClient restTestClient;
	private Person admin;
	private Team activeTeam;
	private Team inactiveTeam;
	private Team manuallyRemovedTeam;

	@BeforeEach
	void setUp() {
		restTestClient = RestTestClient.bindToServer()
				.baseUrl("http://localhost:" + port)
				.build();
		formDraftRepository.deleteAll();
		formRepository.deleteAll();
		membershipRepository.deleteAll();
		teamRepository.deleteAll();
		personRepository.deleteAll();

		admin = personRepository.save(new Person(
				"Administrator",
				ADMIN_EMAIL,
				"555-0100",
				PersonRole.ADMIN,
				passwordEncoder.encode(ADMIN_PASSWORD)));
		activeTeam = teamRepository.save(new Team("Active team", true));
		inactiveTeam = teamRepository.save(new Team("Inactive team", false));
		manuallyRemovedTeam = teamRepository.save(new Team("Other team", true));
	}

	@Test
	void employeeCrudAndRestoreOnlyReturnsPriorMembershipsOnActiveTeams() {
		HttpHeaders adminHeaders = authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD);
		Map<String, String> initial = personRequest("  Employee  ", "employee@example.com", "  555-0101  ");
		PersonResponse employeeResponse = restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(initial)
				.exchange()
				.expectStatus().isCreated()
				.returnResult(PersonResponse.class)
				.getResponseBody();

		assertThat(employeeResponse).isNotNull();
		assertThat(employeeResponse.role()).isEqualTo(PersonRole.EMPLOYEE);
		assertThat(employeeResponse.name()).isEqualTo("Employee");
		assertThat(employeeResponse.phone()).isEqualTo("555-0101");

		long employeeId = employeeResponse.id();
		Person employee = personRepository.findById(employeeId).orElseThrow();
		TeamMembership activeMembership = membershipRepository.save(new TeamMembership(employee, activeTeam));
		TeamMembership inactiveTeamMembership = membershipRepository.save(new TeamMembership(employee, inactiveTeam));
		TeamMembership manuallyRemovedMembership =
				membershipRepository.save(new TeamMembership(employee, manuallyRemovedTeam));
		manuallyRemovedMembership.removeManually();
		membershipRepository.save(manuallyRemovedMembership);

		PersonResponse read = restTestClient.get()
				.uri("/api/admin/employees/" + employeeId)
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(read).isNotNull();
		assertThat(read.email()).isEqualTo("employee@example.com");

		PersonResponse updated = restTestClient.put()
				.uri("/api/admin/employees/" + employeeId)
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Updated Employee", "employee@example.com", "555-0199"))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(updated).isNotNull();
		assertThat(updated.phone()).isEqualTo("555-0199");

		restTestClient.delete()
				.uri("/api/admin/employees/" + employeeId)
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(personRepository.findById(employeeId).orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findById(activeMembership.getId()).orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findById(inactiveTeamMembership.getId()).orElseThrow().isActive()).isFalse();

		PersonResponse restored = restTestClient.post()
				.uri("/api/admin/employees/" + employeeId + "/restore")
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(restored).isNotNull();
		assertThat(restored.active()).isTrue();
		assertThat(membershipRepository.findById(activeMembership.getId()).orElseThrow().isActive()).isTrue();
		assertThat(membershipRepository.findById(inactiveTeamMembership.getId()).orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findById(manuallyRemovedMembership.getId()).orElseThrow().isActive()).isFalse();
	}

	@Test
	void loginProducesDatabaseIdentityAndInvalidCredentialsAreRejected() {
		TokenResponse validLogin = restTestClient.post()
				.uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new LoginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TokenResponse.class)
				.getResponseBody();

		assertThat(validLogin).isNotNull();
		assertThat(validLogin.tokenType()).isEqualTo("Bearer");
		assertThat(jwtDecoder.decode(validLogin.accessToken()).getSubject())
				.isEqualTo(admin.getId().toString());
		assertThat(jwtDecoder.decode(validLogin.accessToken()).getClaimAsStringList("roles"))
				.containsExactly("ADMIN");

		String invalidLogin = restTestClient.post()
				.uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new LoginRequest(ADMIN_EMAIL, "wrong-password"))
				.exchange()
				.expectStatus().isUnauthorized()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(invalidLogin).contains("\"error\":\"unauthorized\"");
	}

	@Test
	void managerCrudUsesManagerRoleAndRestoresItsTeamAssignment() {
		HttpHeaders adminHeaders = authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD);
		PersonResponse created = restTestClient.post()
				.uri("/api/admin/managers")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Manager", "manager@example.com", "555-0120"))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(created).isNotNull();
		assertThat(created.role()).isEqualTo(PersonRole.MANAGER);

		Person manager = personRepository.findById(created.id()).orElseThrow();
		PersonResponse read = restTestClient.get()
				.uri("/api/admin/managers/" + created.id())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(read).isNotNull();
		assertThat(read.name()).isEqualTo("Manager");
		assertThat(read.email()).isEqualTo("manager@example.com");
		assertThat(read.phone()).isEqualTo("555-0120");

		TeamMembership membership = membershipRepository.save(new TeamMembership(manager, activeTeam));
		TeamMembership inactiveMembership =
				membershipRepository.save(new TeamMembership(manager, inactiveTeam));
		PersonResponse updated = restTestClient.put()
				.uri("/api/admin/managers/" + created.id())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Manager Updated", "manager@example.com", "555-0121"))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(updated).isNotNull();
		assertThat(updated.name()).isEqualTo("Manager Updated");

		restTestClient.delete()
				.uri("/api/admin/managers/" + created.id())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(membershipRepository.findById(membership.getId()).orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findById(inactiveMembership.getId()).orElseThrow().isActive()).isFalse();

		PersonResponse restored = restTestClient.post()
				.uri("/api/admin/managers/" + created.id() + "/restore")
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(restored).isNotNull();
		assertThat(restored.active()).isTrue();
		assertThat(membershipRepository.findById(membership.getId()).orElseThrow().isActive()).isTrue();
		assertThat(membershipRepository.findById(inactiveMembership.getId()).orElseThrow().isActive()).isFalse();
	}

	@Test
	void managerCannotWritePeopleAndItsExistingTokenStopsWorkingAfterDeletion() {
		Person manager = personRepository.save(new Person(
				"Manager",
				"manager@example.com",
				"555-0102",
				PersonRole.MANAGER,
				passwordEncoder.encode("manager-password")));
		Person employee = personRepository.save(new Person(
				"Employee",
				"employee@example.com",
				"555-0108",
				PersonRole.EMPLOYEE,
				null));
		membershipRepository.save(new TeamMembership(manager, activeTeam));
		HttpHeaders managerHeaders = authenticatedHeaders("manager@example.com", "manager-password");

		restTestClient.get()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(managerHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("No access", "denied@example.com", "555-0103"))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.put()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("No access", "employee@example.com", "555-0109"))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.delete()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.post()
				.uri("/api/admin/managers")
				.headers(headers -> headers.addAll(managerHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("No access", "denied-manager@example.com", "555-0110"))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.put()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("No access", "manager@example.com", "555-0111"))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.delete()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.delete()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD)))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(personRepository.findById(manager.getId()).orElseThrow().isActive()).isFalse();

		String invalidatedTokenResponse = restTestClient.get()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isUnauthorized()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(invalidatedTokenResponse).contains("\"error\":\"unauthorized\"");
	}

	@Test
	void logicallyDeletedEmployeeCannotUseAnAlreadyIssuedToken() {
		Person employee = personRepository.save(new Person(
				"Employee",
				"employee@example.com",
				"555-0112",
				PersonRole.EMPLOYEE,
				passwordEncoder.encode("employee-password")));
		HttpHeaders employeeHeaders = authenticatedHeaders("employee@example.com", "employee-password");

		restTestClient.get()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(employeeHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.delete()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD)))
				.exchange()
				.expectStatus().isNoContent();

		restTestClient.get()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(employeeHeaders))
				.exchange()
				.expectStatus().isUnauthorized();
	}

	@Test
	void employeeAndManagerRoutesRejectWrongRoleRecordsAndMissingRequiredFields() {
		HttpHeaders adminHeaders = authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD);
		Person manager = personRepository.save(new Person(
				"Manager",
				"manager@example.com",
				"555-0104",
				PersonRole.MANAGER,
				null));

		restTestClient.get()
				.uri("/api/admin/employees/" + manager.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNotFound();

		String invalidEmployee = restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", " ", "email", "bad-email", "phone", "555-0105"))
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(invalidEmployee).contains("\"error\":\"bad_request\"");

		PersonResponse employee = restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Employee", "employee@example.com", "555-0106"))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(PersonResponse.class)
				.getResponseBody();
		assertThat(employee).isNotNull();

		String missingEmployeePhone = restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Employee", "email", "missing-phone-employee@example.com"))
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(missingEmployeePhone).contains("\"error\":\"bad_request\"");

		String missingManagerPhone = restTestClient.post()
				.uri("/api/admin/managers")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Manager", "email", "missing-phone-manager@example.com"))
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(missingManagerPhone).contains("\"error\":\"bad_request\"");

		String blankManagerPhoneOnUpdate = restTestClient.put()
				.uri("/api/admin/managers/" + manager.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Manager", "manager@example.com", " "))
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(blankManagerPhoneOnUpdate).contains("\"error\":\"bad_request\"");

		String invalidEmployeeOnUpdate = restTestClient.put()
				.uri("/api/admin/employees/" + employee.id())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest(" ", "bad-email", " "))
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(invalidEmployeeOnUpdate).contains("\"error\":\"bad_request\"");

		String duplicateEmail = restTestClient.post()
				.uri("/api/admin/employees")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(personRequest("Another Employee", "employee@example.com", "555-0107"))
				.exchange()
				.expectStatus().isEqualTo(HttpStatus.CONFLICT)
				.returnResult(String.class)
				.getResponseBody();
		assertThat(duplicateEmail).contains("\"error\":\"conflict\"");
	}

	@Test
	void employeeAndManagerCreateAndUpdateRejectInvalidRequiredFields() {
		HttpHeaders adminHeaders = authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD);
		List<Map<String, String>> invalidRequests = List.of(
				Map.of("email", "person@example.com", "phone", "555-0101"),
				Map.of("name", " ", "email", "person@example.com", "phone", "555-0101"),
				Map.of("name", "Person", "phone", "555-0101"),
				Map.of("name", "Person", "email", " ", "phone", "555-0101"),
				Map.of("name", "Person", "email", "invalid-email", "phone", "555-0101"),
				Map.of("name", "Person", "email", "person@example.com"),
				Map.of("name", "Person", "email", "person@example.com", "phone", " "));

		Map.of(
				"/api/admin/employees", PersonRole.EMPLOYEE,
				"/api/admin/managers", PersonRole.MANAGER)
				.forEach((collection, role) -> {
					String email = role == PersonRole.EMPLOYEE
							? "employee-fields@example.com"
							: "manager-fields@example.com";
					Person person = personRepository.save(new Person(
							"Valid Person",
							email,
							"555-0170",
							role,
							null));

					for (Map<String, String> invalidRequest : invalidRequests) {
						assertRejectedPersonCreate(collection, adminHeaders, invalidRequest);
						assertRejectedPersonUpdate(collection + "/" + person.getId(), adminHeaders, invalidRequest);
					}
				});
	}

	private void assertRejectedPersonCreate(
			String collection,
			HttpHeaders adminHeaders,
			Map<String, String> invalidRequest) {
		String response = restTestClient.post()
				.uri(collection)
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(invalidRequest)
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(response).contains("\"error\":\"bad_request\"");
	}

	private void assertRejectedPersonUpdate(
			String resource,
			HttpHeaders adminHeaders,
			Map<String, String> invalidRequest) {
		String response = restTestClient.put()
				.uri(resource)
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(invalidRequest)
				.exchange()
				.expectStatus().isBadRequest()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(response).contains("\"error\":\"bad_request\"");
	}

	private HttpHeaders authenticatedHeaders(String email, String password) {
		TokenResponse response = restTestClient.post()
				.uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new LoginRequest(email, password))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TokenResponse.class)
				.getResponseBody();
		assertThat(response).isNotNull();
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(response.accessToken());
		headers.setContentType(MediaType.APPLICATION_JSON);
		return headers;
	}

	private static Map<String, String> personRequest(String name, String email, String phone) {
		return Map.of("name", name, "email", email, "phone", phone);
	}
}
