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

//Almost the same as the regular controller, just slighly different for the testing of the spring data framework.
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
