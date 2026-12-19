package com.yonder.backend.dto; 

//for the profile, as it needs to request the user information from the backend. Thus an DTO is needed for the endpoint.

/**
 * Class name: ProfileResponse
 * Date: 10/19/2026
 * Programmer: Christian Bartle
 * Description: Data transfer object containing the profile information
 * returned by the profile endpoint. It includes a user's first name, last
 * name, email, bio, and avatar URL.
 *
 * Functions:
 * - ProfileResponse(String, String, String, String, String): Takes the
 *   first name, last name, email, bio, and avatar URL and stores them in a
 *   new response object.
 * - Getters return the corresponding field value; setters update that value.
 *
 * Data structures:
 * - Five Strings fields: Firstname, lastname, email, bio and avatarUrl.
 */

public class ProfileResponse {
    private String firstName;
    private String lastName;
    private String email;
    private String bio;
    private String avatarUrl;

     public ProfileResponse(String firstName, String lastName, String email, String bio, String avatarUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
