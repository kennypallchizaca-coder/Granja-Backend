package com.example.sistema.usuarios.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.sistema.usuarios.repositories.UserRepository;
import com.example.sistema.usuarios.utils.UserPrincipal;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByEmail(username)
				.map(UserPrincipal::new)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}
}
