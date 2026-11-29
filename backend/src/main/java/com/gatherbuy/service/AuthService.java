package com.gatherbuy.service;

import com.gatherbuy.domain.User;
import com.gatherbuy.domain.UserRole;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.repository.UserRepository;
import com.gatherbuy.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public User register(String username, String email, String password) {
        log.info("Attempting to register user with email: {}", email);

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("User with this email already exists");
        }

        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("User with this username already exists");
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordHash)
                .role(UserRole.USER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Successfully registered user: {} with id: {}", savedUser.getEmail(), savedUser.getId());

        return savedUser;
    }

    @Transactional(readOnly = true)
    public String login(String email, String password) {
        log.info("Attempting login for email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Invalid email or password"));

        if (!user.getEnabled()) {
            throw new BusinessException("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );

        log.info("Successfully logged in user: {}", user.getEmail());
        return token;
    }

    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
    }
}
