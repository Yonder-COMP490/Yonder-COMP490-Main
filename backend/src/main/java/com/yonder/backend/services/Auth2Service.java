package com.yonder.backend.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.LoginRequest;
import com.yonder.backend.dto.RegisterRequest;

import com.yonder.backend.models.Profile2;
import com.yonder.backend.models.User2;
import com.yonder.backend.models.Categorie2;
import com.yonder.backend.repositories.Profile2Repository;
import com.yonder.backend.repositories.User2Repository;
import com.yonder.backend.repositories.Categorie2Repository;
import org.springframework.transaction.annotation.Transactional;


@Service
public class Auth2Service {
    private final User2Repository userRepository;
    private final Profile2Repository profileRepository;
    private final PasswordEncoder encryptPassword;
    private final Categorie2Repository categorieRepository;
    private final JwtService jwtService;

    public Auth2Service(User2Repository userRepository, Profile2Repository profileRepository,
            PasswordEncoder encryptPassword, Categorie2Repository categorieRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.encryptPassword = encryptPassword;
        this.categorieRepository = categorieRepository;
        this.jwtService = jwtService;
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

        User2 user = new User2(
            request.getEmail(), 
            encryptPassword.encode(request.getPassword())
        );
        user = userRepository.save(user);

        //When a user is created, a profile should also be created for that user and introduced into the database profile table. Since the registration doesnt ask for any profile related information, the profile object is created with most fields null exept for the UserId.
        Profile2 profile = new Profile2(
            user, 
            null, 
            null, 
            null, 
            null); 
        profileRepository.save(profile);
        

        //When a user is created, they are promped to select from 1-5(on the front end) on these 5 categories, which then get saved to the Categories table.
        Categorie2 categorie = new Categorie2(
            user, 
            request.getCatMuseum(), 
            request.getCatRestaurants(), 
            request.getCatBeaches(), 
            request.getCatParks(), 
            request.getCatMalls()
        );
        categorieRepository.save(categorie);

        return new AuthResponse("User Successfully registered", user.getUserId(), jwtService.generateToken(user.getEmail())); //Returns a JWT authentication token when created. Lasts 1 hour. If we dont want to log-in after user registration but have them log in manually, then replace last term with a null return.
    }

    public AuthResponse login(LoginRequest request) {
        User2 user = userRepository.findByEmail(request.getEmail()).orElseThrow(() ->
                new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED));

        if(!encryptPassword.matches(request.getPassword(), user.getPasswordHash())){
            throw new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED);
        }
        //Added JWT access token. 
        String accessToken = jwtService.generateToken(user.getEmail());
        return new AuthResponse("Login successfull", user.getUserId(), accessToken);

    }
}