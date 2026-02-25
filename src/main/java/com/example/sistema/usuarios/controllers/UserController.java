package com.example.sistema.usuarios.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.usuarios.dtos.UserResponse;
import com.example.sistema.usuarios.dtos.UserRoleUpdateRequest;
import com.example.sistema.usuarios.dtos.UserUpdateRequest;
import com.example.sistema.usuarios.services.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public UserResponse me() {
		return userService.getCurrentUser();
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public PageResponse<UserResponse> list(Pageable pageable) {
		return userService.listUsers(pageable);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse get(@PathVariable Long id) {
		return userService.getUser(id);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
		return userService.updateUser(id, request);
	}

	@PutMapping("/{id}/roles")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse updateRoles(@PathVariable Long id, @Valid @RequestBody UserRoleUpdateRequest request) {
		return userService.updateRoles(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	public void disable(@PathVariable Long id) {
		userService.disableUser(id);
	}
}
