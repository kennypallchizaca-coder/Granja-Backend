package com.example.sistema.autenticacion.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistema.autenticacion.dtos.AuthRequest;
import com.example.sistema.autenticacion.dtos.AuthResponse;
import com.example.sistema.autenticacion.dtos.RegisterRequest;
import com.example.sistema.autenticacion.services.AuthService;
import com.example.sistema.usuarios.dtos.UserResponse;
import com.example.sistema.usuarios.services.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

	private final AuthService authService;
	private final UserService userService;

	public AuthController(AuthService authService, UserService userService) {
		this.authService = authService;
		this.userService = userService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody AuthRequest request) {
		return authService.login(request);
	}

	@GetMapping("/me")
	public UserResponse me() {
		return userService.getCurrentUser();
	}
}
