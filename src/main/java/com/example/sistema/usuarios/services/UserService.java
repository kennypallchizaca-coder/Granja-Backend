package com.example.sistema.usuarios.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.common.exceptions.NotFoundException;
import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.usuarios.dtos.UserResponse;
import com.example.sistema.usuarios.dtos.UserRoleUpdateRequest;
import com.example.sistema.usuarios.dtos.UserUpdateRequest;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.mappers.UserMapper;
import com.example.sistema.usuarios.repositories.UserRepository;
import com.example.sistema.usuarios.utils.UserUtils;

@Service
@SuppressWarnings("null")
public class UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper = new UserMapper();

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser() {
		return userMapper.toResponse(getCurrentUserEntity());
	}

	@Transactional(readOnly = true)
	public PageResponse<UserResponse> listUsers(Pageable pageable) {
		Page<UserResponse> page = userRepository.findAll(pageable).map(userMapper::toResponse);
		return PageResponse.from(page);
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
		return userMapper.toResponse(user);
	}

	@Transactional
	public UserResponse updateUser(Long id, UserUpdateRequest request) {
		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
		String normalizedEmail = UserUtils.normalizeEmail(request.getEmail());
		if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
			throw new BadRequestException("El email ya esta en uso");
		}
		user.setName(request.getName());
		user.setEmail(normalizedEmail);
		if (request.getEnabled() != null) {
			user.setEnabled(request.getEnabled());
		}
		return userMapper.toResponse(userRepository.save(user));
	}

	@Transactional
	public UserResponse updateRoles(Long id, UserRoleUpdateRequest request) {
		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
		user.setRoles(request.getRoles());
		return userMapper.toResponse(userRepository.save(user));
	}

	@Transactional
	public void disableUser(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
		user.setEnabled(false);
		userRepository.save(user);
	}

	@Transactional(readOnly = true)
	public User getCurrentUserEntity() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null) {
			throw new NotFoundException("Usuario no autenticado");
		}
		String email = authentication.getName();
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
	}
}
