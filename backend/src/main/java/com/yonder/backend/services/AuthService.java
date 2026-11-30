package com.yonder.backend.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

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
 * Date: 10/21/2026
 * Programmer: Christian Bartle
 *
 * Description: Handles user registration and login, including checking
 * credentials and encoding passwords. Uses UserRepository.java to access user
 * records in the database, and it uses ProfileRepository.java to create a profile
 * entry in the profile table when creating a user.
 *
 * Functions:
 * - register(RegisterRequest): Accepts registration details, checks that the
 *   email is present and not already registered, encodes the password, saves
 *   the user, and returns an AuthResponse with the result, user ID, and
 *   creation timestamp. It also creates an entry in the profile table, as each user
 *   has their own profile. Throws IllegalArgumentException for a missing or
 *   already-used email. We will most likely remove the creation timestamp from the
 *   response, as it is not needed by the front end; it was just for testing.
 *
 * - login(LoginRequest): Accepts an email and password, looks up the user,
 *   verifies the password against its stored hash, and returns an
 *   AuthResponse on success. Throws IllegalArgumentException if the user
 *   is not in the User table (no existing user with the email)
 *   or if the password does not match with the stored hash.
 *
 * Data structures: Uses RegisterRequest and LoginRequest, DTOs (Data Transfer
 * Objects) for input, User for user data, and AuthResponse for output.
 * userRepository returns an {@code Optional<User>} when searching by email.
 *
 * Algorithm:
 * - Registration checks if a user entered an email and whether it is a duplicate
 *   (if it already exists in the database). If the email is valid and not in the
 *   database, it then creates a new User object, sets the email and password hash,
 *   and saves it to the database, returning an AuthResponse with the result.
 *   The password is encoded using hashing before saving it to the database,
 *   so the original password is not stored.
 *   When creating a User, we also create a profile, even though most fields are
 *   empty because the user is not asked to create their profile yet. This ensures
 *   each user in the database has a corresponding profile row, linked using the
 *   user's ID as a foreign key.
 *
 * - Login retrieves the user and asks PasswordEncoder
 *  to compare the submitted password with the stored hash;
 *  the password is never compared or stored as plaintext.
 *  Currently it returns an AuthResponse with the result, user ID, and creation
 *  timestamp, but idealy it should only return the result, User ID and a
 *  auuthentication token, as the creation timestamp is not needed by the front end
 *  and as mentioned before, this was just for testing. The authentication tokens are
 *  yet to be implemented.
 */

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder encryptPassword;
    private final CategorieRepository categorieRepository;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, ProfileRepository profileRepository,
            PasswordEncoder encryptPassword, CategorieRepository categorieRepository, JwtService jwtService) {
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

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(encryptPassword.encode(request.getPassword()));
        user = userRepository.save(user);

        //When a user is created, a profile should also be created for that user and introduced into the database profile table. Since the registration doesnt ask for any profile related information, the profile object is created with most fields null exept for the UserId.
        Profile profile = new Profile(user.getUserId(), null, null, null, null);
        profileRepository.save(profile);
        

        //When a user is created, they are promped to select from 1-5(on the front end) on these 5 categories, which then get saved to the Categories table.
        Categorie categorie = new Categorie(user.getUserId(), request.getCatMuseum(), request.getCatRestaurants(), request.getCatBeaches(), request.getCatParks(), request.getCatMalls());
        categorieRepository.save(categorie);

        return new AuthResponse("User Successfully registered", user.getUserId(), user.getCreatedAt(), jwtService.generateToken(user.getEmail())); //Returns a JWT authentication token when created. Lasts 1 hour. If we dont want to log-in after user registration but have them log in manually, then replace last term with a null return.
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() ->
                new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED));

        if(!encryptPassword.matches(request.getPassword(), user.getPasswordHash())){
            throw new AuthException("Invalid password and/or username", HttpStatus.UNAUTHORIZED);
        }
        //Added JWT access token. 
        String accessToken = jwtService.generateToken(user.getEmail());
        return new AuthResponse("Login successfull", user.getUserId(), user.getCreatedAt(), accessToken);

    }
}

/// Blackbox testing of the login/register flow. These classes are used (write down which files are used). Input, output, did it pass or not. Repeat.
/// 
/// ctrl + click on the green highlithed takes you to the document that
//  shows which errors return what numbers.