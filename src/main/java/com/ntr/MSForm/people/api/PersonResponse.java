package com.ntr.MSForm.people.api;

import com.ntr.MSForm.people.PersonRole;

public record PersonResponse(
		Long id,
		String name,
		String email,
		String phone,
		PersonRole role,
		boolean active) {
}
