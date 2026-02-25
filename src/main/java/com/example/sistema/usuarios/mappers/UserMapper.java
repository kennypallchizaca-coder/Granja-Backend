package com.example.sistema.usuarios.mappers;

import com.example.sistema.usuarios.dtos.UserResponse;
import com.example.sistema.usuarios.entities.User;

public class UserMapper {

	public UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.isEnabled(), user.getRoles(),
				user.getCurrency(), user.getTimezone(), user.getCreatedAt(), user.getUpdatedAt());
	}
}
