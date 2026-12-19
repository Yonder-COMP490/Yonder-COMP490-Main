package com.yonder.backend.dto;

/**
 * Class name: ProfileUpdateRequest
 * Date: 12/04/2026
 * Programmer: Christian Bartle
 * 
 * Description: Data transfer object used by the profile update endpoint to
 * receive and return editable profile details. Email is intentionally excluded
 * so this request cannot change the user's email address.
 *
 * Functions:
 * - ProfileUpdateRequest(): Creates an empty request object for JSON
 *   deserialization.
 * - ProfileUpdateRequest(String, String, String, String): Takes the first
 *   name, last name, bio, and avatar URL and stores them in the object.
 * - Getters return the corresponding field value; setters update that value.
 *
 * Data structures: Stores four String values: firstName, lastName, bio,
 * and avatarUrl.
 */
public class ProfileUpdateRequest {
    //
    private String firstName;
    private String lastName;
    //private String email;
    private String bio;
    private String avatarUrl;

    public ProfileUpdateRequest() {
    }

    public ProfileUpdateRequest(String firstName, String lastName, String bio, String avatarUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.bio = bio;
        this.avatarUrl = avatarUrl;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}
