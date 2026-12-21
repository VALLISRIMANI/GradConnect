package com.gradconnect.service;

import com.gradconnect.dto.AuthResponse;

import com.gradconnect.dto.LoginRequest;
import com.gradconnect.dto.RegisterRequest;
import com.gradconnect.entity.Role;
import com.gradconnect.entity.User;
import com.gradconnect.entity.UsageEventType;
import com.gradconnect.exception.ConflictException;
import com.gradconnect.exception.ResourceNotFoundException;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsageTrackingService usageTrackingService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService, UsageTrackingService usageTrackingService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usageTrackingService = usageTrackingService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }

        // Public registration ALWAYS creates a normal USER, never an ADMIN.
        User user = new User(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                Role.USER);
        userRepository.save(user);
        usageTrackingService.record(user.getId(), UsageEventType.REGISTER, null);

        return buildResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Throws AuthenticationException if the email/password is wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setLastLoginAt(LocalDateTime.now());   // saved automatically when the transaction commits
        usageTrackingService.record(user.getId(), UsageEventType.LOGIN, null);
        
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", user.getEmail(), user.getFullName(), user.getRole().name());
    }
}