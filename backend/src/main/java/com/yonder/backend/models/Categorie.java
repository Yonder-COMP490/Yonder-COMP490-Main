package com.yonder.backend.models;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Class name: Categorie
 * Date: 12/04/2026
 * Programmer: Christian Bartle
 * 
 * Description: Represents a user's category preferences and corresponds to a row
 * in the categories table. Each category preference stores an integer score for
 * museums, restaurants, beaches, parks, and malls.
 *
 * Functions:
 * - Categorie(): Creates an empty Categorie object for JPA.
 * - Categorie(User, int, int, int, int, int): Creates category preferences using
 *   the associated user and each category score.
 * - Getters and setters access the user ID and preference scores.
 *
 * Data structures: Stores the user ID as a Long and category preferences as int values.
 * The user ID is also the primary key and is mapped to the associated User entity.
 */
@Entity 
@Table(name= "categories")
public class Categorie {

    @Id
    @Column(name = "user_id")
    private Long userId;

    // Maps the shared primary key to the associated User entity.
    @MapsId 
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "museums")
    private int museums;

    @Column(name = "restaurants")
    private int restaurants;

    @Column(name = "beaches")
    private int beaches;

    @Column(name = "parks")
    private int parks;

    @Column(name = "malls")
    private int malls;

    protected Categorie() {
    }

    public Categorie(User user, int museums, int restaurants, int beaches,int parks, int malls ) {
        this.user = user;
        this.museums = museums;
        this.restaurants = restaurants;
        this.beaches = beaches;
        this.parks = parks;
        this.malls = malls;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getMuseums() {
        return museums;
    }

    public void setMuseums(int museums) {
        this.museums = museums;
    }

    public int getRestaurants(){
        return restaurants;
    }

    public void setRestaurants(int restaurants){
        this.restaurants = restaurants;
    }
    
    public int getBeaches(){
        return beaches;
    }

    public void setBeaches(int beaches){
        this.beaches = beaches;
    }

    public int getParks(){
        return parks;
    }

    public void setParks(int parks){
        this.parks = parks;
    }
    
    public int getMalls(){
        return malls;
    }

    public void setMalls(int malls) {
        this.malls = malls;
    }
}


