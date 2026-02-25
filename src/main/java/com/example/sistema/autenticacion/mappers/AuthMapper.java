package com.example.sistema.autenticacion.mappers;

import java.time.Instant;

import com.example.sistema.autenticacion.dtos.AuthResponse;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.mappers.UserMapper;

public class AuthMapper {

	private final UserMapper userMapper = new UserMapper();

	public AuthResponse toResponse(String token, Instant expiresAt, User user) {
		return new AuthResponse(token, "Bearer", expiresAt, userMapper.toResponse(user));
	}
}
