package com.ntr.MSForm.teams;

public class TeamNotFoundException extends RuntimeException {

	public TeamNotFoundException() {
		super("Team not found.");
	}
}
