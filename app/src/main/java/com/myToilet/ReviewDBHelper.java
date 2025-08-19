package com.myToilet;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

import java.util.ArrayList;
import java.util.List;

public class ReviewDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "reviews.db";
    private static final int DB_VERSION = 2;
    private static final String TABLE_NAME = "reviews";

    // Column names
    private static final String COL_ID = "id";
    private static final String COL_TOILET_NAME = "toilet_name";
    private static final String COL_LOCATION = "location";
    private static final String COL_TOILET_TYPE = "toilet_type";
    private static final String COL_RATING = "rating";
    private static final String COL_COMMENT = "comment";

    public ReviewDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TOILET_NAME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_TOILET_TYPE + " TEXT, " +
                COL_RATING + " REAL, " +
                COL_COMMENT + " TEXT)";
        db.execSQL(query);
    }

    // Insert a new review
    public void insertReview(String toiletName, String location, String toiletType, float rating, String comment) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TOILET_NAME, toiletName);
        values.put(COL_LOCATION, location);
        values.put(COL_TOILET_TYPE, toiletType);
        values.put(COL_RATING, rating);
        values.put(COL_COMMENT, comment);
        db.insert(TABLE_NAME, null, values);
    }

    // Get all reviews for a specific toilet
    public List<String> getReviewsForToilet(String toiletName) {
        List<String> reviews = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_RATING + ", " + COL_COMMENT +
                " FROM " + TABLE_NAME + " WHERE " + COL_TOILET_NAME + " = ?", new String[]{toiletName});

        while (cursor.moveToNext()) {
            float rating = cursor.getFloat(0);
            String comment = cursor.getString(1);
            reviews.add("⭐ " + rating + " — " + comment);
        }
        cursor.close();
        return reviews;
    }

    //get all reviews in database
    public List<String> getAllReviews() {
        List<String> reviews = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_TOILET_NAME + ", " + COL_RATING + ", " + COL_COMMENT + " FROM " + TABLE_NAME, null);
        while (cursor.moveToNext()) {
            String toilet = cursor.getString(0);
            float rating = cursor.getFloat(1);
            String comment = cursor.getString(2);
            reviews.add(toilet + ": ⭐ " + rating + " — " + comment);
        }
        cursor.close();
        return reviews;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}
