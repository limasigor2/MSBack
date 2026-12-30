package com.ntr.MSForm.forms;

public class FormAccessException extends RuntimeException {
	public FormAccessException() {
		super("The team is not available for this session.");
	}
}
