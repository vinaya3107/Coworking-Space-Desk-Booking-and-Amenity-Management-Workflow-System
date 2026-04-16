package com.coworking.repository;

import com.coworking.entity.User;
import com.coworking.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find all users with a specific role
    List<User> findByRole(UserRole role);

    // Check if email already exists
    boolean existsByEmail(String email);

    // Find by email
    Optional<User> findByEmail(String email);
}
