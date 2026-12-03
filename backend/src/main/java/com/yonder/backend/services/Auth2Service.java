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


@Service
public class Auth2Service {
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder encryptPassword;
    private final CategorieRepository categorieRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public Auth2Service(UserRepository userRepository, ProfileRepository profileRepository,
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

        //When a user is created, a profile should also be created for that user and introduced into the database profile table. Since the registration doesnt ask for any profile related information, the profile object is created with most fields null exept for the UserId.
        Profile profile = new Profile(
            user, 
            null, 
            null, 
            null, 
            null); 
        profileRepository.save(profile);
        

        //When a user is created, they are promped to select from 1-5(on the front end) on these 5 categories, which then get saved to the Categories table.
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