package com.ntr.MSForm.teams;

import com.ntr.MSForm.people.Person;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
		name = "team_memberships",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_team_memberships_person_team",
				columnNames = { "person_id", "team_id" }))
public class TeamMembership {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "person_id", nullable = false)
	private Person person;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	@Column(nullable = false)
	private boolean active = true;

	@Column(name = "removed_by_person_deletion", nullable = false)
	private boolean removedByPersonDeletion;

	protected TeamMembership() {
	}

	public TeamMembership(Person person, Team team) {
		this.person = person;
		this.team = team;
	}

	public Long getId() {
		return id;
	}

	public Team getTeam() {
		return team;
	}

	public Person getPerson() {
		return person;
	}

	public boolean isActive() {
		return active;
	}

	public boolean wasRemovedByPersonDeletion() {
		return removedByPersonDeletion;
	}

	public void removeByPersonDeletion() {
		this.active = false;
		this.removedByPersonDeletion = true;
	}

	public void removeManually() {
		this.active = false;
		this.removedByPersonDeletion = false;
	}

	public void restoreAfterPersonDeletion() {
		this.active = team.isActive();
		this.removedByPersonDeletion = false;
	}

	public void activate() {
		this.active = true;
		this.removedByPersonDeletion = false;
	}
}
