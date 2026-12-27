
package com.amrita.online_bookstore.user.service;

import com.amrita.online_bookstore.security.JwtService;
import com.amrita.online_bookstore.user.dto.AuthResponse;
import com.amrita.online_bookstore.user.dto.LoginRequest;
import com.amrita.online_bookstore.user.dto.UserRegistrationRequest;
import com.amrita.online_bookstore.user.dto.UserResponse;
import com.amrita.online_bookstore.user.entity.User;
import com.amrita.online_bookstore.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void register_WhenUserIsNew_ShouldRegisterSuccessfully() {

        UserRegistrationRequest request =
                new UserRegistrationRequest(
                        "Amrita",
                        "amrita@example.com",
                        "Password123"
                );

        when(userRepository.existsByEmail("amrita@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        UserResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Amrita", response.name());
        assertEquals("amrita@example.com", response.email());

        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_WhenEmailAlreadyExists_ShouldThrowException() {

        UserRegistrationRequest request =
                new UserRegistrationRequest(
                        "Amrita",
                        "amrita@example.com",
                        "Password123"
                );

        when(userRepository.existsByEmail("amrita@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(request)
        );

        assertEquals(
                "Email is already registered",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void login_WhenCredentialsAreValid_ShouldReturnAuthResponse() {

        User user = new User(
                "Amrita",
                "amrita@example.com",
                "encodedPassword"
        );
        user.setId(1L);

        LoginRequest request =
                new LoginRequest(
                        "amrita@example.com",
                        "Password123"
                );

        when(userRepository.findByEmail("amrita@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Password123",
                "encodedPassword"
        )).thenReturn(true);

        when(jwtService.generateToken("amrita@example.com"))
                .thenReturn("test-jwt-token");

        AuthResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals(1L, response.userId());
        assertEquals("Amrita", response.name());
        assertEquals("amrita@example.com", response.email());
        assertEquals("test-jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());

        verify(jwtService).generateToken("amrita@example.com");
    }

    @Test
    void login_WhenEmailDoesNotExist_ShouldThrowException() {

        LoginRequest request =
                new LoginRequest(
                        "unknown@example.com",
                        "Password123"
                );

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_WhenPasswordIsIncorrect_ShouldThrowException() {

        User user = new User(
                "Amrita",
                "amrita@example.com",
                "encodedPassword"
        );

        LoginRequest request =
                new LoginRequest(
                        "amrita@example.com",
                        "WrongPassword"
                );

        when(userRepository.findByEmail("amrita@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "WrongPassword",
                "encodedPassword"
        )).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.login(request)
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );

        verify(jwtService, never()).generateToken(any());
    }
}
