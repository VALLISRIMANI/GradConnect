package com.gradconnect.repository;

import com.gradconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByLastLoginAtAfter(java.time.LocalDateTime since);
    long countByCreatedAtAfter(java.time.LocalDateTime since);
}