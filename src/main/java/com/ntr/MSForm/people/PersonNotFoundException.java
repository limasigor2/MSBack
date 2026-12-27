package com.ntr.MSForm.people;

public class PersonNotFoundException extends RuntimeException {

	public PersonNotFoundException() {
		super("Person not found.");
	}
}
