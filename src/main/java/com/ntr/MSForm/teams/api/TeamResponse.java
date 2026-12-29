package com.ntr.MSForm.teams.api;

import java.util.List;

public record TeamResponse(
		Long id,
		String name,
		boolean active,
		List<TeamPersonResponse> managers,
		List<TeamPersonResponse> employees) {
}
