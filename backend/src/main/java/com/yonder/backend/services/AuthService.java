package com.yonder.backend.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.LoginRequest;
import com.yonder.backend.dto.RegisterRequest;

import com.yonder.backend.models.Profile;
import com.yonder.backend.models.User;
import com.yonder.backend.models.Categorie;
import com.yonder.backend.repositories.ProfileRepository;
import com.yonder.backend.repositories.UserRepository;
import com.yonder.backend.repositories.CategorieRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Class name: AuthService
 * Date: 12/03/2026
 * Programmer: Christian Bartle
 * Description: Handles user registration and login, including password
 * encoding, authentication, and JWT generation.
 *
 * Important functions:
 * - register(RegisterRequest): Takes registration details and returns an
 *   AuthResponse containing a status message, user ID, and JWT. Validates the
 *   email and password; raises AuthException for invalid input or a duplicate
 *   email. Saves the user, profile, and category preferences in a transaction.
 * - login(LoginRequest): Takes an email and password and returns an
 *   AuthResponse containing a status message, user ID, and JWT on success.
 *   Raises AuthException with UNAUTHORIZED status when authentication fails.
 *
 * Data structures: Uses RegisterRequest and LoginRequest as input DTOs,
 * AuthResponse as the output DTO, User/Profile/Categorie as persisted entities,
 * and repositories to access those records.
 *
 * Algorithm: Registration validates input, encodes the password with the
 * configured PasswordEncoder, and saves the related records transactionally.
 * Login delegates credential verification to Spring Security's
 * AuthenticationManager, then looks up the user and generates a JWT. These
 * framework-provided components avoid storing plaintext passwords and avoid
 * implementing authentication and token handling manually.
 */

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder encryptPassword;
    private final CategorieRepository categorieRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, ProfileRepository profileRepository,
            PasswordEncoder encryptPassword, CategorieRepository categorieRepository, JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.encryptPassword = encryptPassword;
        this.categorieRepository = categorieRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request){
        if(request.getEmail() == null || request.getEmail().isBlank()){
            throw new AuthException("Email is required", HttpStatus.BAD_REQUEST);
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new AuthException("Email is already in use", HttpStatus.CONFLICT);
        }

        if(request.getPassword() == null || request.getPassword().isBlank() || request.getPassword().length() < 8){
            throw new AuthException("Password needs to be at least 8 characters long", HttpStatus.BAD_REQUEST);
        }


        //if the email isnt empty nor its on use, and the password is at least 8 characters long, then the user gets created. Perhaps later we add a add a verification code to be sent to the email in question to complete registration.

        User user = new User(
            request.getEmail(), 
            encryptPassword.encode(request.getPassword())
        );
        user = userRepository.save(user);

        // Create the associated profile; registration does not collect profile details.
        Profile profile = new Profile(
            user, 
            null, 
            null, 
            null, 
            null); 
        profileRepository.save(profile);
        

        // Save the category preference scores submitted with registration.
        Categorie categorie = new Categorie(
            user, 
            request.getCatMuseum(), 
            request.getCatRestaurants(), 
            request.getCatBeaches(), 
            request.getCatParks(), 
            request.getCatMalls()
        );
        categorieRepository.save(categorie);

        return new AuthResponse("User Successfully registered", user.getUserId(), jwtService.generateToken(user));
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException exception) {
            throw new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() ->
                new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED));

        //Added JWT access token. 
        String accessToken = jwtService.generateToken(user);
        return new AuthResponse("Login successfull", user.getUserId(), accessToken);

    }
}