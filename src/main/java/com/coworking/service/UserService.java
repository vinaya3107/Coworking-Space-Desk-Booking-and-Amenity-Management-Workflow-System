package com.coworking.service;

import com.coworking.dto.request.UserRequestDTO;
import com.coworking.dto.response.UserResponseDTO;
import com.coworking.entity.User;
import com.coworking.enums.UserRole;
import com.coworking.exception.BusinessException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponseDTO createUser(Long requesterId, UserRequestDTO request) {
        log.info("Creating user with email: {}", request.getEmail());

        verifyRole(requesterId, UserRole.ADMIN, "Only ADMIN can create users.");

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("A user with email '" + request.getEmail() + "' already exists.");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .role(request.getRole())
                .phoneNumber(request.getPhoneNumber())
                .build();

        User saved = userRepository.save(user);
        log.info("User created with id: {}", saved.getId());
        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers(Long requesterId) {
        verifyRole(requesterId, UserRole.ADMIN, "Only ADMIN can view all users.");
        return userRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByRole(Long requesterId, UserRole role) {
        verifyRole(requesterId, UserRole.ADMIN, "Only ADMIN can filter users by role.");
        return userRepository.findByRole(role)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional(readOnly = true)
    public void verifyRole(Long requesterId, UserRole requiredRole, String errorMessage) {
        if (requesterId == null) {
            throw new BusinessException("Unauthorized: Missing requester ID.");
        }
        User requester = getUserEntityById(requesterId);
        if (requester.getRole() != requiredRole) {
            throw new BusinessException("Forbidden: " + errorMessage);
        }
    }

    @Transactional
    public UserResponseDTO updateUser(Long requesterId, Long userId, UserRequestDTO request) {
        log.info("Updating user id: {}", userId);
        verifyRole(requesterId, UserRole.ADMIN, "Only ADMIN can update users.");

        User user = getUserEntityById(userId);
        
        // Prevent changing to an existing email belonging to another user
        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("A user with email '" + request.getEmail() + "' already exists.");
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(request.getPassword());
        }
        user.setRole(request.getRole());
        user.setPhoneNumber(request.getPhoneNumber());

        User saved = userRepository.save(user);
        return toResponseDTO(saved);
    }

    @Transactional
    public void deleteUser(Long requesterId, Long userId) {
        log.info("Deleting user id: {}", userId);
        verifyRole(requesterId, UserRole.ADMIN, "Only ADMIN can delete users.");
        
        User user = getUserEntityById(userId);
        userRepository.delete(user);
    }

    private UserResponseDTO toResponseDTO(User user) {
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
