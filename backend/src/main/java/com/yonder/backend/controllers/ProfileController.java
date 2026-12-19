package com.yonder.backend.controllers;

import com.yonder.backend.repositories.ProfileRepository;
import com.yonder.backend.repositories.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.yonder.backend.dto.AuthResponse;
import com.yonder.backend.dto.CloudinaryUploadSignatureResponse;
import com.yonder.backend.dto.ProfileResponse;
import com.yonder.backend.dto.ProfileUpdateRequest;
import com.yonder.backend.dto.RegisterRequest;
import com.yonder.backend.models.User;
import com.yonder.backend.services.CloudinarySignatureService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class name: ProfileController
 * Date: 12/05/2026
 * Programmer: Christian Bartle
 *
 * Description: Provides REST API endpoints for retrieving and updating the
 * authenticated user's profile and requesting a Cloudinary avatar-upload
 * signature. It handles HTTP requests and responses; profile persistence is
 * performed through ProfileRepository, and upload-signature creation is
 * delegated to CloudinarySignatureService.
 *
 * Functions:
 * - getMyProfile(User): Accepts the authenticated user; returns an HTTP
 *   response containing a ProfileResponse, or 404 if the profile is not found.
 * - createAvatarUploadSignature(User): Accepts the authenticated user; returns
 *   an HTTP response containing the signed Cloudinary upload details.
 * - updateProfile(User, ProfileUpdateRequest): Accepts the authenticated user
 *   and updated profile fields; saves them and returns the updated values, or
 *   404 if the profile is not found.
 *
 * Data structures: Uses User, ProfileUpdateRequest, ProfileResponse, 
 * CloudinaryUploadSignatureResponse and ProfileRepository. 
 * Uses User as the authenticated principal,
 * ProfileUpdateRequest for profile update data, ProfileResponse for profile
 * data, CloudinaryUploadSignatureResponse for upload details, and
 * ProfileRepository to access profile records.
 *
 * Note: The authenticated user's ID determines which profile is accessed.
 * Authentication is handled by Spring Security. 
 */
@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173") //needed or it wont accept the front end.

public class ProfileController {
    private final ProfileRepository profileRepository;
    private final CloudinarySignatureService cloudinarySignatureService;

public ProfileController(
    ProfileRepository profileRepository,
    CloudinarySignatureService cloudinarySignatureService
) {
    this.profileRepository = profileRepository;
    this.cloudinarySignatureService = cloudinarySignatureService;
}

    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(
        @AuthenticationPrincipal User user) {
        return profileRepository.findById(user.getUserId())//not using a service, but the repsitory directly, since this is a simple get request.
            .map(profile -> ResponseEntity.ok(
                new ProfileResponse(
                    profile.getFirstName(),
                    profile.getLastName(),
                    user.getEmail(),  //or getUsername(), since the email is the username. User model has both getEmail() and getUsername() methods. The getUsername() override method was necesary as it is inhereted by the UserDetails interface and used by Spring Security. 
                    profile.getBio(),
                    profile.getAvatarUrl())))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/me/avatar-upload-signature")
    public ResponseEntity<CloudinaryUploadSignatureResponse> createAvatarUploadSignature(
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(
            cloudinarySignatureService.createAvatarUploadSignature(user.getUserId()));
    }

    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/me/update")
    public ResponseEntity<ProfileUpdateRequest> updateProfile(
        @AuthenticationPrincipal User user, //we get the user from the JWT token, which is passed in the header of the request. The other endpoints work like this too.
        @RequestBody ProfileUpdateRequest updateRequest) {
        return profileRepository.findById(user.getUserId())
            .map(profile -> {
                profile.setFirstName(updateRequest.getFirstName());
                profile.setLastName(updateRequest.getLastName());
                profile.setBio(updateRequest.getBio());
                profile.setAvatarUrl(updateRequest.getAvatarUrl());
                profileRepository.save(profile);
                return ResponseEntity.ok(
                    new ProfileUpdateRequest(
                        profile.getFirstName(),
                        profile.getLastName(),
                        profile.getBio(),
                        profile.getAvatarUrl()));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
