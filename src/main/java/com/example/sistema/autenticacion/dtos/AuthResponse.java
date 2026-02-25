package com.example.sistema.autenticacion.dtos;

import java.time.Instant;

import com.example.sistema.usuarios.dtos.UserResponse;

public class AuthResponse {

	private String token;
	private String tokenType;
	private Instant expiresAt;
	private UserResponse user;

	public AuthResponse(String token, String tokenType, Instant expiresAt, UserResponse user) {
		this.token = token;
		this.tokenType = tokenType;
		this.expiresAt = expiresAt;
		this.user = user;
	}

	public String getToken() {
		return token;
	}

	public String getTokenType() {
		return tokenType;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public UserResponse getUser() {
		return user;
	}
}
