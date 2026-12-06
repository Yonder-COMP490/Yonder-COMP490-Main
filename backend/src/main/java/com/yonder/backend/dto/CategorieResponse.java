package com.yonder.backend.dto;

public class CategorieResponse {
    //
    private int museums;
    private int restaurants;
    private int beaches;
    private int parks;
    private int malls;

     public CategorieResponse(int museums, int restaurants, int beaches,int parks, int malls ) {
        this.museums = museums;
        this.restaurants = restaurants;
        this.beaches = beaches;
        this.parks = parks;
        this.malls = malls;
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
