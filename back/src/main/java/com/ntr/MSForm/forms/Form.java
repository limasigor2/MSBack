package com.ntr.MSForm.forms;

import java.util.UUID;

import com.ntr.MSForm.teams.Team;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "forms")
public class Form {

	@Id
	private UUID id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	protected Form() {
	}

	public Form(UUID id, Team team) {
		this.id = id;
		this.team = team;
	}

	public UUID getId() {
		return id;
	}

	public Team getTeam() {
		return team;
	}
}
