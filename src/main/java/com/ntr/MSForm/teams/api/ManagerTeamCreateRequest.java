package com.ntr.MSForm.teams.api;

import jakarta.validation.constraints.NotBlank;

public record ManagerTeamCreateRequest(@NotBlank String name) {
}
