package com.ntr.MSForm.teams.api;

import java.util.List;

import com.ntr.MSForm.teams.TeamService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams")
public class TeamReadController {

	private final TeamService teamService;

	public TeamReadController(TeamService teamService) {
		this.teamService = teamService;
	}

	@GetMapping("/{id}")
	public Object get(
			@PathVariable long id,
			@AuthenticationPrincipal Jwt jwt) {
		List<String> roles = jwt.getClaimAsStringList("roles");
		return teamService.getForUser(id, Long.parseLong(jwt.getSubject()), roles);
	}
}
