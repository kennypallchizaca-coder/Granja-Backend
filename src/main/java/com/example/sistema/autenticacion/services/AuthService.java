package com.example.sistema.autenticacion.services;

import java.time.Instant;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.sistema.autenticacion.dtos.AuthRequest;
import com.example.sistema.autenticacion.dtos.AuthResponse;
import com.example.sistema.autenticacion.dtos.RegisterRequest;
import com.example.sistema.autenticacion.mappers.AuthMapper;
import com.example.sistema.autenticacion.utils.JwtService;
import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.usuarios.entities.Role;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.repositories.UserRepository;
import com.example.sistema.usuarios.utils.UserUtils;

@Service
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final AuthMapper authMapper = new AuthMapper();

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String normalizedEmail = UserUtils.normalizeEmail(request.getEmail());
		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new BadRequestException("El email ya esta registrado");
		}
		User user = new User();
		user.setName(request.getName());
		user.setEmail(normalizedEmail);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRoles(Set.of(Role.USER));
		User saved = userRepository.save(user);
		log.info("Usuario registrado: {}", saved.getEmail());
		String token = jwtService.generateToken(saved.getEmail());
		Instant expiresAt = jwtService.getExpirationInstant();
		return authMapper.toResponse(token, expiresAt, saved);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(AuthRequest request) {
		String normalizedEmail = UserUtils.normalizeEmail(request.getEmail());
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword()));
		String email = authentication.getName();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new BadRequestException("Credenciales invalidas"));
		log.info("Usuario autenticado: {}", email);
		String token = jwtService.generateToken(email);
		Instant expiresAt = jwtService.getExpirationInstant();
		return authMapper.toResponse(token, expiresAt, user);
	}
}
