package com.coworking.service;

import com.coworking.dto.request.LoginRequestDTO;
import com.coworking.dto.response.UserResponseDTO;
import com.coworking.entity.User;
import com.coworking.exception.BusinessException;
import com.coworking.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException("Invalid credentials");
        }

        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .phoneNumber(user.getPhoneNumber())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
