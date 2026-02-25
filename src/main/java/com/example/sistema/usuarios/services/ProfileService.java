package com.example.sistema.usuarios.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.usuarios.dtos.ProfileUpdateRequest;
import com.example.sistema.usuarios.dtos.UserResponse;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.mappers.UserMapper;

@Service
public class ProfileService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper = new UserMapper();

    public ProfileService(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile() {
        return userService.getCurrentUser();
    }

    @Transactional
    public UserResponse updateProfile(ProfileUpdateRequest request) {
        User user = userService.getCurrentUserEntity();
        user.setName(request.getName());
        if (request.getCurrency() != null && !request.getCurrency().isBlank()) {
            user.setCurrency(request.getCurrency());
        }
        if (request.getTimezone() != null && !request.getTimezone().isBlank()) {
            user.setTimezone(request.getTimezone());
        }
        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(String currentPassword, String newPassword) {
        User user = userService.getCurrentUserEntity();
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("La contraseña actual es incorrecta");
        }
        if (newPassword.length() < 8) {
            throw new BadRequestException("La nueva contraseña debe tener al menos 8 caracteres");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }
}
