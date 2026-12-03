package com.yonder.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.LoginRequest;
import com.yonder.backend.dto.RegisterRequest;
import com.yonder.backend.models.User2;
import com.yonder.backend.repositories.Categorie2Repository;
import com.yonder.backend.repositories.Profile2Repository;
import com.yonder.backend.repositories.User2Repository;

@ExtendWith(MockitoExtension.class)
class Auth2ServiceTest {

    @Mock
    private User2Repository userRepository;

    @Mock
    private Profile2Repository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Categorie2Repository categorieRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private Auth2Service authService;

    private RegisterRequest registerRequest;

    @BeforeEach //so we can have a fresh registerRequest object for each test case.
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
    }

    @Test
    void NullEmail() {
        registerRequest.setEmail(null);

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Email is required", exception.getMessage());
        verifyNoInteractions(userRepository, profileRepository, categorieRepository);//It should not have called any of these repositories since the email was null and the exception was thrown before any database operations.
    }

    @Test
    void BlankEmail() {
        registerRequest.setEmail("  ");

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Email is required", exception.getMessage());
    }

    @Test
    void EmailInUse() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(new User2("test@example.com", "existing-hash")));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("Email is already in use", exception.getMessage());
    }

    @Test
    void NullPassword() {
        registerRequest.setPassword(null);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Password needs to be at least 8 characters long", exception.getMessage());
    }

    @Test
    void BlankPassword() {
        registerRequest.setPassword(" ");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Password needs to be at least 8 characters long", exception.getMessage());
    }

    @Test
    void ShortPassword() {
        registerRequest.setPassword("1234567");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.register(registerRequest));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Password needs to be at least 8 characters long", exception.getMessage());
    }

    @Test
    void registerSuccess() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User2.class))).thenAnswer(invocation -> {
            User2 savedUser = invocation.getArgument(0);
            savedUser.setUserId(42L);
            return savedUser;
        });
        when(jwtService.generateToken("test@example.com")).thenReturn("test-token");

        AuthResponse response = authService.register(registerRequest);

        assertEquals(42L, response.getUserId());
        assertEquals("User Successfully registered", response.getMessage());
        assertEquals("test-token", response.getAccessToken());
        verify(userRepository).save(any(User2.class));
        verify(profileRepository).save(any());
        verify(categorieRepository).save(any());
        verify(jwtService).generateToken("test@example.com");
    }

    /// Login Tests

    @Test
    void UnknownEmail() {
        LoginRequest request = new LoginRequest();
        request.setEmail("missing@example.com");
        request.setPassword("password123");
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("wrongpassword");
        User2 user = new User2("user@example.com", "stored-hash");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "stored-hash")).thenReturn(false);

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }

    @Test
    void loginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("TruePassword");
        User2 user = new User2("user@example.com", "stored-hash");
        user.setUserId(42L);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("TruePassword", "stored-hash")).thenReturn(true);
        when(jwtService.generateToken("user@example.com")).thenReturn("test-token");

        AuthResponse response = authService.login(request);

        assertEquals(42L, response.getUserId());
        assertEquals("Login successfull", response.getMessage());
        assertEquals("test-token", response.getAccessToken());
        verify(passwordEncoder).matches("TruePassword", "stored-hash");
        verify(jwtService).generateToken("user@example.com");
    }
}
