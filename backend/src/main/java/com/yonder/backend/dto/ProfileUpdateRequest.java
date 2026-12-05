package com.yonder.backend.dto; 

//for the profile. As the user needs to update their profile the first time, and might want to update it again. Thus a different DTO is needed. The user cant change the email, as it is the unique identifier for the user. Thus it is not included in this DTO. At least, for the time being.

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
