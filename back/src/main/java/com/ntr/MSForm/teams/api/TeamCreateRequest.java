package com.ntr.MSForm.teams.api;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;

public record TeamCreateRequest(
		@NotBlank String name,
		@NotNull @Size(min = 1) List<@NotNull @Positive Long> managerIds) {
}
