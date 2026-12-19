package com.yonder.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Class name: Profile
 * Date: 12/10/2026
 * Programmer: Christian Bartle

 * Description: Represents a user's profile and corresponds to a row in the
 * profiles table. A profile is associated one-to-one with a User, sharing the
 * user's ID as its primary key.
 *
 * Functions:
 * - Profile(): Creates an empty Profile object for JPA.
 * - Profile(User, String, String, String, String): Creates a profile with its
 *   associated user, first name, last name, bio, and avatar URL.
 * - Getters and setters access the user and profile fields.
 *
 * Data structures: Stores the user ID as a Long and the profile fields as Strings.
 */
@Entity
@Table(name = "profiles")
public class Profile {
    //Mapings are 1 to 1 directly using @Column.
    
    @Id
    @Column(name = "user_id")
    private Long userId;

    //to handle foreign key contrain of userId
    @MapsId 
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
    //

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    protected Profile() {
    }

    public Profile(User user, String firstName, String lastName, String bio, String avatarUrl) {
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.bio = bio;
        this.avatarUrl = avatarUrl;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
