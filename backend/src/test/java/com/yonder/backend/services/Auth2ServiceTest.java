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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.LoginRequest;
import com.yonder.backend.dto.RegisterRequest;
import com.yonder.backend.models.User;
import com.yonder.backend.repositories.CategorieRepository;
import com.yonder.backend.repositories.ProfileRepository;
import com.yonder.backend.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class Auth2ServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CategorieRepository categorieRepository;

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
                .thenReturn(Optional.of(new User("test@example.com", "existing-hash")));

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
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setUserId(42L);
            return savedUser;
        });
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("test-token");

        AuthResponse response = authService.register(registerRequest);

        assertEquals(42L, response.getUserId());
        assertEquals("User Successfully registered", response.getMessage());
        assertEquals("test-token", response.getAccessToken());
        verify(userRepository).save(any(User.class));
        verify(profileRepository).save(any());
        verify(categorieRepository).save(any());
        verify(jwtService).generateToken(any(UserDetails.class));
    }

    /// Login Tests

    @Test
    void UnknownEmail() {
        LoginRequest request = new LoginRequest();
        request.setEmail("missing@example.com");
        request.setPassword("password123");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("wrongpassword");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        AuthException exception = assertThrows(
                AuthException.class,
                () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void loginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("TruePassword");
        User user = new User("user@example.com", "stored-hash");
        user.setUserId(42L);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("test-token");

        AuthResponse response = authService.login(request);

        assertEquals(42L, response.getUserId());
        assertEquals("Login successfull", response.getMessage());
        assertEquals("test-token", response.getAccessToken());
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(jwtService).generateToken(any(UserDetails.class));
    }
}
