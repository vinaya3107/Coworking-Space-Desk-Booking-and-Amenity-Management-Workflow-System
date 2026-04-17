package com.coworking.controller;

import com.coworking.dto.request.UserRequestDTO;
import com.coworking.dto.response.UserResponseDTO;
import com.coworking.enums.UserRole;
import com.coworking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** POST /api/users — Create a new user */
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(requesterId, request));
    }

    /** GET /api/users?role=ADMIN — Get all users, optionally filtered by role */
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getUsers(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @RequestParam(required = false) UserRole role) {
        if (role != null) {
            return ResponseEntity.ok(userService.getUsersByRole(requesterId, role));
        }
        return ResponseEntity.ok(userService.getAllUsers(requesterId));
    }

    /** PUT /api/users/{id} — Update a user */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(requesterId, id, request));
    }

    /** DELETE /api/users/{id} — Delete a user */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @PathVariable Long id) {
        userService.deleteUser(requesterId, id);
        return ResponseEntity.noContent().build();
    }
}
