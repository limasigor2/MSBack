package com.ntr.MSForm.teams.api;

import java.net.URI;
import java.util.List;

import com.ntr.MSForm.teams.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams")
public class ManagerTeamController {

	private final TeamService teamService;

	public ManagerTeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@GetMapping
	public List<TeamSummaryResponse> list(@AuthenticationPrincipal Jwt jwt) {
		return teamService.listForManager(
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
	}

	@PostMapping
	public ResponseEntity<TeamResponse> create(
			@Valid @RequestBody ManagerTeamCreateRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		TeamResponse team = teamService.createForManager(
				request,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
		return ResponseEntity.created(URI.create("/api/teams/" + team.id())).body(team);
	}

	@PutMapping("/{id}")
	public TeamResponse rename(
			@PathVariable long id,
			@Valid @RequestBody TeamRenameRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		return teamService.renameForManager(
				id,
				request,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable long id, @AuthenticationPrincipal Jwt jwt) {
		teamService.deleteForManager(id, userId(jwt), jwt.getClaimAsStringList("roles"));
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/employees/{personId}")
	public TeamResponse addEmployee(
			@PathVariable long id,
			@PathVariable long personId,
			@AuthenticationPrincipal Jwt jwt) {
		return teamService.addEmployeeForManager(
				id,
				personId,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
	}

	@DeleteMapping("/{id}/employees/{personId}")
	public ResponseEntity<Void> removeEmployee(
			@PathVariable long id,
			@PathVariable long personId,
			@AuthenticationPrincipal Jwt jwt) {
		teamService.removeEmployeeForManager(
				id,
				personId,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/managers/{personId}")
	public TeamResponse addManager(
			@PathVariable long id,
			@PathVariable long personId,
			@AuthenticationPrincipal Jwt jwt) {
		return teamService.addManagerForManager(
				id,
				personId,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
	}

	@DeleteMapping("/{id}/managers/{personId}")
	public ResponseEntity<Void> removeManager(
			@PathVariable long id,
			@PathVariable long personId,
			@AuthenticationPrincipal Jwt jwt) {
		teamService.removeManagerForManager(
				id,
				personId,
				userId(jwt),
				jwt.getClaimAsStringList("roles"));
		return ResponseEntity.noContent().build();
	}

	private static long userId(Jwt jwt) {
		return Long.parseLong(jwt.getSubject());
	}
}
