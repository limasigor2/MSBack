package com.ntr.MSForm;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import com.ntr.MSForm.auth.api.LoginRequest;
import com.ntr.MSForm.auth.api.TokenResponse;
import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.teams.Team;
import com.ntr.MSForm.teams.TeamMembership;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import com.ntr.MSForm.teams.TeamRepository;
import com.ntr.MSForm.forms.FormDraftRepository;
import com.ntr.MSForm.forms.FormRepository;
import com.ntr.MSForm.teams.api.TeamResponse;
import com.ntr.MSForm.teams.api.TeamPersonResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TeamApiIntegrationTests {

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

	private RestTestClient restTestClient;
	private HttpHeaders adminHeaders;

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

		personRepository.save(new Person(
				"Administrator",
				ADMIN_EMAIL,
				"555-0100",
				PersonRole.ADMIN,
				passwordEncoder.encode(ADMIN_PASSWORD)));
		adminHeaders = authenticatedHeaders(ADMIN_EMAIL, ADMIN_PASSWORD);
	}

	@Test
	void adminCreatesTeamsWithMultipleManagersAndPreservesIdempotentMemberships() {
		Person managerOne = personRepository.save(new Person(
				"Manager One", "manager-one@example.com", "555-0201",
				PersonRole.MANAGER, null));
		Person managerTwo = personRepository.save(new Person(
				"Manager Two", "manager-two@example.com", "555-0202",
				PersonRole.MANAGER, null));
		Person employee = personRepository.save(new Person(
				"Employee", "employee@example.com", "555-0203",
				PersonRole.EMPLOYEE, passwordEncoder.encode("employee-password")));

		TeamResponse first = restTestClient.post()
				.uri("/api/admin/teams")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Team Alpha", "managerIds", List.of(managerOne.getId(), managerTwo.getId())))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(first).isNotNull();
		assertThat(first.active()).isTrue();
		assertThat(first.managers()).extracting(TeamPersonResponse.class::cast)
				.extracting(teamPerson -> teamPerson.id())
				.containsExactlyInAnyOrder(managerOne.getId(), managerTwo.getId());

		restTestClient.post()
				.uri("/api/admin/teams")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Invalid team", "managerIds", List.of()))
				.exchange()
				.expectStatus().isBadRequest();

		TeamResponse second = restTestClient.post()
				.uri("/api/admin/teams")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Team Beta", "managerIds", List.of(managerOne.getId())))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(second).isNotNull();
		assertThat(second.managers()).extracting(teamPerson -> teamPerson.id())
				.containsExactly(managerOne.getId());

		restTestClient.post()
				.uri("/api/admin/teams/" + second.id() + "/managers/" + managerOne.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk();
		assertThat(membershipRepository.findAllByTeam_IdAndActiveTrue(second.id()))
				.extracting(membership -> membership.getPerson().getId())
				.containsExactly(managerOne.getId());

		for (long teamId : List.of(first.id(), second.id())) {
			restTestClient.post()
					.uri("/api/admin/teams/" + teamId + "/employees/" + employee.getId())
					.headers(headers -> headers.addAll(adminHeaders))
					.exchange()
					.expectStatus().isOk();
			restTestClient.post()
					.uri("/api/admin/teams/" + teamId + "/employees/" + employee.getId())
					.headers(headers -> headers.addAll(adminHeaders))
					.exchange()
					.expectStatus().isOk();
		}

		assertThat(membershipRepository.findAllByPerson_IdAndActiveTrue(employee.getId()))
				.hasSize(2);
		assertThat(membershipRepository.findAllByTeam_IdAndActiveTrue(first.id()))
				.extracting(membership -> membership.getPerson().getId())
				.containsExactlyInAnyOrder(managerOne.getId(), managerTwo.getId(), employee.getId());

		HttpHeaders employeeHeaders = authenticatedHeaders("employee@example.com", "employee-password");
		String employeeRead = restTestClient.get()
				.uri("/api/teams/" + first.id())
				.headers(headers -> headers.addAll(employeeHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(employeeRead).doesNotContain("managers").doesNotContain("employees");

		restTestClient.delete()
				.uri("/api/admin/teams/" + first.id() + "/employees/" + employee.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(membershipRepository.findByTeam_IdAndPerson_Id(first.id(), employee.getId())
				.orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findByTeam_IdAndPerson_Id(second.id(), employee.getId())
				.orElseThrow().isActive()).isTrue();

		restTestClient.delete()
				.uri("/api/admin/teams/" + first.id() + "/managers/" + managerTwo.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(membershipRepository.findByTeam_IdAndPerson_Id(first.id(), managerTwo.getId())
				.orElseThrow().isActive()).isFalse();
	}

	@Test
	void renameDeleteRestoreAndInactiveAdminReadsPreserveAssociations() {
		Person manager = personRepository.save(new Person(
				"Manager", "manager@example.com", "555-0210",
				PersonRole.MANAGER, passwordEncoder.encode("manager-password")));
		Person employee = personRepository.save(new Person(
				"Employee", "employee@example.com", "555-0211",
				PersonRole.EMPLOYEE, passwordEncoder.encode("employee-password")));
		Team team = teamRepository.save(new Team("Original", true));
		membershipRepository.save(new TeamMembership(manager, team));
		membershipRepository.save(new TeamMembership(employee, team));

		TeamResponse renamed = restTestClient.put()
				.uri("/api/admin/teams/" + team.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Renamed"))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(renamed).isNotNull();
		assertThat(renamed.name()).isEqualTo("Renamed");

		restTestClient.put()
				.uri("/api/admin/teams/" + team.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", " "))
				.exchange()
				.expectStatus().isBadRequest();

		restTestClient.delete()
				.uri("/api/admin/teams/" + team.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(teamRepository.findById(team.getId()).orElseThrow().isActive()).isFalse();
		assertThat(membershipRepository.findAllByTeam_IdAndActiveTrue(team.getId())).hasSize(2);

		TeamResponse inactive = restTestClient.get()
				.uri("/api/admin/teams/" + team.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(inactive).isNotNull();
		assertThat(inactive.active()).isFalse();
		assertThat(inactive.managers()).extracting(teamPerson -> teamPerson.id()).containsExactly(manager.getId());
		assertThat(inactive.employees()).extracting(teamPerson -> teamPerson.id()).containsExactly(employee.getId());

		HttpHeaders managerHeaders = authenticatedHeaders("manager@example.com", "manager-password");
		String inactiveManagerRead = restTestClient.get()
				.uri("/api/teams/" + team.getId())
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(inactiveManagerRead)
				.contains("\"id\":" + team.getId())
				.contains("\"name\":\"Renamed\"")
				.contains("\"active\":false")
				.doesNotContain("managers")
				.doesNotContain("employees");

		HttpHeaders employeeHeaders = authenticatedHeaders("employee@example.com", "employee-password");
		restTestClient.get()
				.uri("/api/teams/" + team.getId())
				.headers(headers -> headers.addAll(employeeHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.put()
				.uri("/api/admin/teams/" + team.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Not allowed"))
				.exchange()
				.expectStatus().isBadRequest();

		TeamResponse restored = restTestClient.post()
				.uri("/api/admin/teams/" + team.getId() + "/restore")
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(restored).isNotNull();
		assertThat(restored.active()).isTrue();
		assertThat(restored.managers()).extracting(teamPerson -> teamPerson.id()).containsExactly(manager.getId());
		assertThat(restored.employees()).extracting(teamPerson -> teamPerson.id()).containsExactly(employee.getId());
	}

	@Test
	void managerlessTeamKeepsEmployeeMembershipAndAdminCanAssignReplacementManager() {
		Person originalManager = personRepository.save(new Person(
				"Original Manager", "original-manager@example.com", "555-0220",
				PersonRole.MANAGER, null));
		Person replacement = personRepository.save(new Person(
				"Replacement", "replacement@example.com", "555-0221",
				PersonRole.MANAGER, null));
		Person employee = personRepository.save(new Person(
				"Employee", "managerless-employee@example.com", "555-0222",
				PersonRole.EMPLOYEE, passwordEncoder.encode("managerless-employee-password")));

		TeamResponse team = restTestClient.post()
				.uri("/api/admin/teams")
				.headers(headers -> headers.addAll(adminHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Managerless continuity", "managerIds", List.of(originalManager.getId())))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(team).isNotNull();

		restTestClient.post()
				.uri("/api/admin/teams/" + team.id() + "/employees/" + employee.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk();
		restTestClient.delete()
				.uri("/api/admin/managers/" + originalManager.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isNoContent();

		TeamResponse managerless = restTestClient.get()
				.uri("/api/admin/teams/" + team.id())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(managerless).isNotNull();
		assertThat(managerless.active()).isTrue();
		assertThat(managerless.managers()).isEmpty();
		assertThat(managerless.employees()).extracting(teamPerson -> teamPerson.id()).containsExactly(employee.getId());

		HttpHeaders employeeHeaders = authenticatedHeaders(
				"managerless-employee@example.com", "managerless-employee-password");
		restTestClient.get()
				.uri("/api/teams/" + team.id())
				.headers(headers -> headers.addAll(employeeHeaders))
				.exchange()
				.expectStatus().isOk();

		TeamResponse reassigned = restTestClient.post()
				.uri("/api/admin/teams/" + team.id() + "/managers/" + replacement.getId())
				.headers(headers -> headers.addAll(adminHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(reassigned.managers()).extracting(teamPerson -> teamPerson.id()).containsExactly(replacement.getId());
		assertThat(reassigned.employees()).extracting(teamPerson -> teamPerson.id()).containsExactly(employee.getId());
	}

	@Test
	void managerOrganizesOnlyAssignedTeamsAndLookupsOnlyActiveEmployees() {
		Person actingManager = personRepository.save(new Person(
				"Acting Manager", "acting-manager@example.com", "555-0230",
				PersonRole.MANAGER, passwordEncoder.encode("acting-password")));
		Person otherManager = personRepository.save(new Person(
				"Other Manager", "other-manager@example.com", "555-0231",
				PersonRole.MANAGER, passwordEncoder.encode("other-password")));
		Person employee = personRepository.save(new Person(
				"Active Employee", "active.employee@example.com", "555-0232",
				PersonRole.EMPLOYEE, passwordEncoder.encode("employee-password")));
		Person deletedEmployee = personRepository.save(new Person(
				"Deleted Employee", "deleted.employee@example.com", "555-0233",
				PersonRole.EMPLOYEE, null));
		deletedEmployee.setActive(false);
		personRepository.save(deletedEmployee);

		HttpHeaders actingHeaders = authenticatedHeaders(
				"acting-manager@example.com", "acting-password");
		HttpHeaders otherHeaders = authenticatedHeaders(
				"other-manager@example.com", "other-password");

		TeamResponse created = restTestClient.post()
				.uri("/api/teams")
				.headers(headers -> headers.addAll(actingHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Manager-owned Team"))
				.exchange()
				.expectStatus().isCreated()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(created).isNotNull();
		assertThat(created.managers()).extracting(teamPerson -> teamPerson.id())
				.containsExactly(actingManager.getId());

		String managerList = restTestClient.get()
				.uri("/api/teams")
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(managerList).contains("Manager-owned Team");

		restTestClient.get()
				.uri("/api/teams")
				.headers(headers -> headers.addAll(otherHeaders))
				.exchange()
				.expectStatus().isOk()
				.expectBody(String.class)
				.value(body -> assertThat(body).doesNotContain("Manager-owned Team"));

		restTestClient.put()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(otherHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Forbidden rename"))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.post()
				.uri("/api/teams/" + created.id() + "/employees/" + employee.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk();
		restTestClient.post()
				.uri("/api/teams/" + created.id() + "/employees/" + employee.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk();
		assertThat(membershipRepository.findAllByTeam_IdAndActiveTrue(created.id()))
				.extracting(membership -> membership.getPerson().getId())
				.containsExactlyInAnyOrder(actingManager.getId(), employee.getId());

		restTestClient.post()
				.uri("/api/teams/" + created.id() + "/employees/" + deletedEmployee.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isBadRequest();

		restTestClient.post()
				.uri("/api/teams/" + created.id() + "/managers/" + otherManager.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk();
		restTestClient.post()
				.uri("/api/teams/" + created.id() + "/managers/" + otherManager.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk();
		assertThat(membershipRepository.findAllByTeam_IdAndActiveTrue(created.id()))
				.extracting(membership -> membership.getPerson().getId())
				.contains(actingManager.getId(), otherManager.getId(), employee.getId());

		TeamResponse renamed = restTestClient.put()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(actingHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Renamed by Manager"))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(renamed).isNotNull();
		assertThat(renamed.name()).isEqualTo("Renamed by Manager");

		TeamResponse managerRead = restTestClient.get()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TeamResponse.class)
				.getResponseBody();
		assertThat(managerRead).isNotNull();
		assertThat(managerRead.employees()).extracting(teamPerson -> teamPerson.id()).containsExactly(employee.getId());
		assertThat(managerRead.managers()).extracting(teamPerson -> teamPerson.id())
				.containsExactlyInAnyOrder(actingManager.getId(), otherManager.getId());

		String lookup = restTestClient.get()
				.uri("/api/employees/lookup?search=active")
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(lookup)
				.contains("Active Employee")
				.contains("active.employee@example.com")
				.contains("555-0232")
				.doesNotContain("Deleted Employee");

		restTestClient.get()
				.uri("/api/admin/employees/" + employee.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isForbidden();

		restTestClient.delete()
				.uri("/api/teams/" + created.id() + "/employees/" + employee.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(membershipRepository.findByTeam_IdAndPerson_Id(created.id(), employee.getId())
				.orElseThrow().isActive()).isFalse();

		restTestClient.delete()
				.uri("/api/teams/" + created.id() + "/managers/" + otherManager.getId())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(membershipRepository.findByTeam_IdAndPerson_Id(created.id(), otherManager.getId())
				.orElseThrow().isActive()).isFalse();

		restTestClient.delete()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isNoContent();
		assertThat(teamRepository.findById(created.id()).orElseThrow().isActive()).isFalse();

		restTestClient.delete()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(actingHeaders))
				.exchange()
				.expectStatus().isBadRequest();

		restTestClient.put()
				.uri("/api/teams/" + created.id())
				.headers(headers -> headers.addAll(actingHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "Must be rejected"))
				.exchange()
				.expectStatus().isBadRequest();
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
}
