package com.ntr.MSForm.forms;

public class FormInactiveException extends RuntimeException {
	public FormInactiveException() {
		super("The team is inactive.");
	}
}
