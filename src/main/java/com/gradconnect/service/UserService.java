package com.gradconnect.service;

import com.gradconnect.dto.UserResponse;
import com.gradconnect.entity.User;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getRole().name(), user.getCreatedAt());
    }
}