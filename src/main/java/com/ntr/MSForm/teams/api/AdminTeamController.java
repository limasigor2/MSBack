package com.ntr.MSForm.teams.api;

import java.net.URI;
import java.util.List;

import com.ntr.MSForm.teams.TeamService;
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
@RequestMapping("/api/admin/teams")
public class AdminTeamController {

	private final TeamService teamService;

	public AdminTeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@PostMapping
	public ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamCreateRequest request) {
		TeamResponse team = teamService.create(request);
		return ResponseEntity.created(URI.create("/api/admin/teams/" + team.id())).body(team);
	}

	@GetMapping
	public List<TeamResponse> list() {
		return teamService.list();
	}

	@GetMapping("/{id}")
	public TeamResponse get(@PathVariable long id) {
		return teamService.get(id);
	}

	@PutMapping("/{id}")
	public TeamResponse rename(@PathVariable long id, @Valid @RequestBody TeamRenameRequest request) {
		return teamService.rename(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable long id) {
		teamService.delete(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/restore")
	public TeamResponse restore(@PathVariable long id) {
		return teamService.restore(id);
	}

	@PostMapping("/{id}/employees/{personId}")
	public TeamResponse addEmployee(@PathVariable long id, @PathVariable long personId) {
		return teamService.addEmployee(id, personId);
	}

	@DeleteMapping("/{id}/employees/{personId}")
	public ResponseEntity<Void> removeEmployee(@PathVariable long id, @PathVariable long personId) {
		teamService.removeEmployee(id, personId);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/managers/{personId}")
	public TeamResponse addManager(@PathVariable long id, @PathVariable long personId) {
		return teamService.addManager(id, personId);
	}

	@DeleteMapping("/{id}/managers/{personId}")
	public ResponseEntity<Void> removeManager(@PathVariable long id, @PathVariable long personId) {
		teamService.removeManager(id, personId);
		return ResponseEntity.noContent().build();
	}
}
