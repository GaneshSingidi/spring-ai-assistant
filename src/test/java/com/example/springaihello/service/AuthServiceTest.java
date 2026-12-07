package com.example.springaihello.service;

import com.example.springaihello.dto.AuthRequest;
import com.example.springaihello.dto.AuthResponse;
import com.example.springaihello.entity.AppUser;
import com.example.springaihello.repository.AppUserRepository;
import com.example.springaihello.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_ShouldHashPasswordAndReturnJwtToken() {
        // Arrange
        AuthRequest request = new AuthRequest("ganesh_dev", "Password@123", "ADMIN");
        when(userRepository.existsByUsername("ganesh_dev")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("$2a$10$hashedPassword");
        when(jwtService.generateToken(any(AppUser.class))).thenReturn("mocked-jwt-token");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertThat(response.token()).isEqualTo("mocked-jwt-token");
        assertThat(response.username()).isEqualTo("ganesh_dev");
        assertThat(response.role()).isEqualTo("ROLE_ADMIN");
        verify(userRepository, times(1)).save(any(AppUser.class));
    }

    @Test
    void register_WhenUsernameAlreadyExists_ShouldThrowException() {
        // Arrange
        AuthRequest request = new AuthRequest("existing_user", "Password@123", "USER");
        when(userRepository.existsByUsername("existing_user")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username already exists");

        verify(userRepository, never()).save(any());
    }
}
