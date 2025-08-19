package com.myToilet;

import com.google.android.gms.maps.model.LatLng;

public class ToiletModel {

    private final String name;
    private final LatLng location;
    private final float rating;
    private final String type;
    private final String imagePath;
    private final boolean isClean;
    private final boolean isFavorite;

    // Constructor
    public ToiletModel(String name, String type, float rating, boolean isClean, String imagePath, LatLng location, boolean isFavorite) {
        this.name = name;
        this.type = type;
        this.rating = rating;
        this.isClean = isClean;
        this.imagePath = imagePath;
        this.location = location;
        this.isFavorite = isFavorite;
    }

    // Getters
    public String getName() {
        return name;
    }

    public LatLng getLocation() {
        return location;
    }

    public float getRating() {
        return rating;
    }

    public String getType() {
        return type;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isClean() {
        return isClean;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    // Helper method to get location as "latitude,longitude"
    public String getLocationString() {
        return location.latitude + "," + location.longitude;
    }
}
