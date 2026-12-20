package com.gradconnect.config;

import com.gradconnect.entity.Role;
import com.gradconnect.entity.User;
import com.gradconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin at startup, if ADMIN_EMAIL and ADMIN_PASSWORD are set. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminSeeder(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.admin.email:}") String adminEmail,
                       @Value("${app.admin.password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminEmail.isBlank() || adminPassword.isBlank()) return;
        String email = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmail(email)) return;

        userRepository.save(new User("Platform Admin", email,
                passwordEncoder.encode(adminPassword), Role.ADMIN));
    }
}