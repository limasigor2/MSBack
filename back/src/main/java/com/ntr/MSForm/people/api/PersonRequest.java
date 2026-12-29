package com.ntr.MSForm.people.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PersonRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotBlank String phone) {
}
