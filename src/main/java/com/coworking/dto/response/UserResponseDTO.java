package com.coworking.dto.response;

import com.coworking.enums.UserRole;

import java.time.LocalDateTime;

public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private String phoneNumber;
    private LocalDateTime createdAt;

    public UserResponseDTO() {}

    private UserResponseDTO(Builder b) {
        this.id = b.id; this.name = b.name; this.email = b.email;
        this.role = b.role; this.phoneNumber = b.phoneNumber; this.createdAt = b.createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private String name; private String email;
        private UserRole role; private String phoneNumber; private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder role(UserRole role) { this.role = role; return this; }
        public Builder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserResponseDTO build() { return new UserResponseDTO(this); }
    }
}
