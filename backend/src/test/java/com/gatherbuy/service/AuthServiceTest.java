package com.gatherbuy.service;

import com.gatherbuy.domain.User;
import com.gatherbuy.domain.UserRole;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.repository.UserRepository;
import com.gatherbuy.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .role(UserRole.USER)
                .enabled(true)
                .build();
    }

    @Test
    void register_Success() {
        // Given
        String username = "newuser";
        String email = "new@example.com";
        String password = "password123";
        String hashedPassword = "hashedPassword";

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(hashedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });

        // When
        User result = authService.register(username, email, password);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(username);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getPasswordHash()).isEqualTo(hashedPassword);
        assertThat(result.getRole()).isEqualTo(UserRole.USER);
        assertThat(result.getEnabled()).isTrue();

        verify(userRepository).existsByEmail(email);
        verify(userRepository).existsByUsername(username);
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_EmailAlreadyExists_ThrowsException() {
        // Given
        String username = "newuser";
        String email = "existing@example.com";
        String password = "password123";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> authService.register(username, email, password))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("email already exists");

        verify(userRepository).existsByEmail(email);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_UsernameAlreadyExists_ThrowsException() {
        // Given
        String username = "existinguser";
        String email = "new@example.com";
        String password = "password123";

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.existsByUsername(username)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> authService.register(username, email, password))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("username already exists");

        verify(userRepository).existsByEmail(email);
        verify(userRepository).existsByUsername(username);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        // Given
        String email = "test@example.com";
        String password = "password123";
        String token = "jwt-token";

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(password, testUser.getPasswordHash())).thenReturn(true);
        when(jwtTokenProvider.generateToken(
                testUser.getId(),
                testUser.getEmail(),
                testUser.getRole().name()
        )).thenReturn(token);

        // When
        String result = authService.login(email, password);

        // Then
        assertThat(result).isEqualTo(token);

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).matches(password, testUser.getPasswordHash());
        verify(jwtTokenProvider).generateToken(
                testUser.getId(),
                testUser.getEmail(),
                testUser.getRole().name()
        );
    }

    @Test
    void login_InvalidEmail_ThrowsException() {
        // Given
        String email = "nonexistent@example.com";
        String password = "password123";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> authService.login(email, password))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        // Given
        String email = "test@example.com";
        String password = "wrongpassword";

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(password, testUser.getPasswordHash())).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> authService.login(email, password))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).matches(password, testUser.getPasswordHash());
        verify(jwtTokenProvider, never()).generateToken(any(), anyString(), anyString());
    }

    @Test
    void login_DisabledUser_ThrowsException() {
        // Given
        String email = "test@example.com";
        String password = "password123";
        testUser.setEnabled(false);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When / Then
        assertThatThrownBy(() -> authService.login(email, password))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("disabled");

        verify(userRepository).findByEmail(email);
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void getUserById_Success() {
        // Given
        UUID userId = testUser.getId();
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        User result = authService.getUserById(userId);

        // Then
        assertThat(result).isEqualTo(testUser);
        verify(userRepository).findById(userId);
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> authService.getUserById(userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not found");

        verify(userRepository).findById(userId);
    }

    @Test
    void getUserByEmail_Success() {
        // Given
        String email = "test@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // When
        User result = authService.getUserByEmail(email);

        // Then
        assertThat(result).isEqualTo(testUser);
        verify(userRepository).findByEmail(email);
    }

    @Test
    void getUserByEmail_NotFound_ThrowsException() {
        // Given
        String email = "nonexistent@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> authService.getUserByEmail(email))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not found");

        verify(userRepository).findByEmail(email);
    }
}
