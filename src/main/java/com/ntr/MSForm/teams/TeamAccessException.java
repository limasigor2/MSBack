package com.ntr.MSForm.teams;

public class TeamAccessException extends RuntimeException {

	public TeamAccessException() {
		super("You are not allowed to access this team.");
	}
}
