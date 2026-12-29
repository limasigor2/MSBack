package com.ntr.MSForm.people;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "persons", uniqueConstraints = @UniqueConstraint(
		name = "uk_persons_email",
		columnNames = "email"))
public class Person {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, columnDefinition = "text")
	private String name;

	@Column(nullable = false, length = 254)
	private String email;

	@Column(nullable = false, columnDefinition = "text")
	private String phone;

	@Column(name = "password_hash", length = 100)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PersonRole role;

	@Column(nullable = false)
	private boolean active = true;

	protected Person() {
	}

	public Person(String name, String email, String phone, PersonRole role, String passwordHash) {
		this.name = name;
		this.email = email;
		this.phone = phone;
		this.role = role;
		this.passwordHash = passwordHash;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public String getPhone() {
		return phone;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public PersonRole getRole() {
		return role;
	}

	public boolean isActive() {
		return active;
	}

	public void updateProfile(String name, String email, String phone) {
		this.name = name;
		this.email = email;
		this.phone = phone;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
