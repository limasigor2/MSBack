package com.ntr.MSForm.forms;

public class FormNotFoundException extends RuntimeException {
	public FormNotFoundException() {
		super("The form was not found in this team.");
	}
}
