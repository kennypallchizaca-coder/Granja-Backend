package com.example.sistema.usuarios.dtos;

import java.time.Instant;
import java.util.Set;

import com.example.sistema.usuarios.entities.Role;

public class UserResponse {

	private Long id;
	private String name;
	private String email;
	private boolean enabled;
	private Set<Role> roles;
	private String role; // Primary role as string for frontend compatibility
	private String currency;
	private String timezone;
	private Instant createdAt;
	private Instant updatedAt;

	public UserResponse(Long id, String name, String email, boolean enabled, Set<Role> roles,
			String currency, String timezone, Instant createdAt, Instant updatedAt) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.enabled = enabled;
		this.roles = roles;
		this.role = roles.contains(Role.ADMIN) ? "ADMIN" : "USER";
		this.currency = currency;
		this.timezone = timezone;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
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

	public boolean isEnabled() {
		return enabled;
	}

	public Set<Role> getRoles() {
		return roles;
	}

	public String getRole() {
		return role;
	}

	public String getCurrency() {
		return currency;
	}

	public String getTimezone() {
		return timezone;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
