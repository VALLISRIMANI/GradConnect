package com.gradconnect.service;

import com.gradconnect.dto.AuthResponse;
import com.gradconnect.dto.RegisterRequest;
import com.gradconnect.entity.Role;
import com.gradconnect.entity.User;
import com.gradconnect.exception.ConflictException;
import com.gradconnect.repository.UserRepository;
import com.gradconnect.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private UsageTrackingService usageTrackingService;

    @InjectMocks private AuthService authService;

    @Test
    void register_savesUserWithHashedPasswordAndUserRole() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("HASHED");
        when(jwtService.generateToken("asha@example.com", "USER")).thenReturn("token123");

        AuthResponse response = authService.register(
                new RegisterRequest("Asha", "  Asha@Example.com ", "password123"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals("asha@example.com", saved.getEmail());   // trimmed + lower-cased
        assertEquals("HASHED", saved.getPasswordHash());      // never the plain password
        assertEquals(Role.USER, saved.getRole());
        assertEquals("token123", response.token());
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () ->
                authService.register(new RegisterRequest("Asha", "asha@example.com", "password123")));

        verify(userRepository, never()).save(any());
    }
}