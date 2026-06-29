package com.banking.serviceimpl;

import com.banking.entity.User;
import com.banking.entity.User.UserStatus;
import com.banking.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * Custom UserDetailsService for Spring Security.
 * Loads user by username for authentication.
 * Handles PENDING status and hardcoded ADMIN credentials.
 */
@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Hardcoded admin credentials
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_RAW_PASSWORD = "admin123";

    /**
     * Use @Lazy on PasswordEncoder to break circular dependency
     * between SecurityConfig (creates PasswordEncoder) and CustomUserDetailsService
     * (used in SecurityConfig).
     */
    @Autowired
    public CustomUserDetailsService(UserRepository userRepository,
                                    @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by username: {}", username);

        // Check if it's the hardcoded admin
        if (ADMIN_USERNAME.equals(username)) {
            log.debug("Admin login detected");
            return org.springframework.security.core.userdetails.User.builder()
                    .username(ADMIN_USERNAME)
                    .password(passwordEncoder.encode(ADMIN_RAW_PASSWORD))
                    .roles("ADMIN")
                    .build();
        }

        // Find user in the database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No account found with username: " + username));

        // Check if the user is ACTIVE
        if (user.getStatus() == UserStatus.PENDING) {
            throw new DisabledException("Your account is awaiting admin approval. Please wait.");
        }

        if (user.getStatus() == UserStatus.REJECTED) {
            throw new DisabledException("Your account has been rejected. Please contact support.");
        }

        // Build and return Spring Security UserDetails
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(user.getRole())))
                .build();
    }
}
