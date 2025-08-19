package com.myToilet;

public class ReviewModel {
    private final String toiletName;
    private final String location;
    private final String type;
    private final float rating;
    private final String comment;

    public ReviewModel(String toiletName, String location, String type, float rating, String comment) {
        this.toiletName = toiletName;
        this.location = location;
        this.type = type;
        this.rating = rating;
        this.comment = comment;
    }

    public String getToiletName() { return toiletName; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
}
