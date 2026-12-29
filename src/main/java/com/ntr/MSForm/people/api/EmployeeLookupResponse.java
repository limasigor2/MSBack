package com.ntr.MSForm.people.api;

public record EmployeeLookupResponse(
		Long id,
		String name,
		String email,
		String phone) {
}
