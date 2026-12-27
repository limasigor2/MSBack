package com.ntr.MSForm.people;

public class DuplicateEmailException extends RuntimeException {

	public DuplicateEmailException() {
		super("A person with this email address already exists.");
	}
}
