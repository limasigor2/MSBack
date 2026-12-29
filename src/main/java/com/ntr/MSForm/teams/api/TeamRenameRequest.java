package com.ntr.MSForm.teams.api;

import jakarta.validation.constraints.NotBlank;

public record TeamRenameRequest(@NotBlank String name) {
}
