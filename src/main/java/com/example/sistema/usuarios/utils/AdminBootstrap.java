package com.example.sistema.usuarios.utils;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.sistema.usuarios.entities.Role;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.repositories.UserRepository;

@Component
public class AdminBootstrap implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.email:}")
	private String adminEmail;

	@Value("${app.admin.password:}")
	private String adminPassword;

	@Value("${app.admin.name:Administrador}")
	private String adminName;

	public AdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
			return;
		}
		String normalizedEmail = UserUtils.normalizeEmail(adminEmail);
		if (userRepository.existsByEmail(normalizedEmail)) {
			return;
		}
		User admin = new User();
		admin.setName(adminName);
		admin.setEmail(normalizedEmail);
		admin.setPassword(passwordEncoder.encode(adminPassword));
		admin.setRoles(Set.of(Role.ADMIN, Role.USER));
		userRepository.save(admin);
		log.info("Usuario ADMIN inicial creado: {}", normalizedEmail);
	}
}
