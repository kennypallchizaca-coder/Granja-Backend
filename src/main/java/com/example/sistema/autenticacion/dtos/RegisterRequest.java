package com.example.sistema.autenticacion.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

	@NotBlank(message = "El nombre es obligatorio")
	private String name;

	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El email no es valido")
	private String email;

	@NotBlank(message = "La contrasena es obligatoria")
	@Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
	private String password;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
