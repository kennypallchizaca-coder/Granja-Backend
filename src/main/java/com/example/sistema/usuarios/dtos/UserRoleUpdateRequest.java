package com.example.sistema.usuarios.dtos;

import java.util.Set;

import com.example.sistema.usuarios.entities.Role;

import jakarta.validation.constraints.NotEmpty;

public class UserRoleUpdateRequest {

	@NotEmpty(message = "Debe proporcionar roles")
	private Set<Role> roles;

	public Set<Role> getRoles() {
		return roles;
	}

	public void setRoles(Set<Role> roles) {
		this.roles = roles;
	}
}
