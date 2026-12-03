package com.yonder.backend.models;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;


@Entity 
@Table(name= "categories")
public class Categorie2 {

    @Id
    @Column(name = "user_id")
    private Long userId;

    //to handle foreign key contrain of userId
    @MapsId 
    @OneToOne
    @JoinColumn(name = "user_id")
    private User2 user; //user is a reference to the related User2 entity, so we could do for example, profile.getUser().getEmail(). and get the Users id by accessing the profile object.

    //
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

    protected Categorie2() {
    }

    public Categorie2(User2 user, int museums, int restaurants, int beaches,int parks, int malls ) {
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


