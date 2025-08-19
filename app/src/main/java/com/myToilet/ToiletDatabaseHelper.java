package com.myToilet;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

public class ToiletDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "toilets.db";
    private static final int DATABASE_VERSION = 4; // incremented for new favorite column

    // --- Toilets Table ---
    private static final String TABLE_TOILETS = "toilets";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_IS_CLEAN = "isClean";
    private static final String COLUMN_IMAGE_PATH = "imagePath";
    private static final String COLUMN_LATITUDE = "latitude";
    private static final String COLUMN_LONGITUDE = "longitude";
    private static final String COLUMN_IS_FAVORITE = "isFavorite"; // new column

    // --- Reviews Table ---
    private static final String TABLE_REVIEWS = "reviews";
    private static final String COLUMN_REVIEW_ID = "id";
    private static final String COLUMN_REVIEW_TOILET = "toilet_name";
    private static final String COLUMN_REVIEW_LOCATION = "location";
    private static final String COLUMN_REVIEW_TYPE = "type";
    private static final String COLUMN_REVIEW_RATING = "rating";
    private static final String COLUMN_REVIEW_COMMENT = "comment";

    public ToiletDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TOILETS_TABLE = "CREATE TABLE " + TABLE_TOILETS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_RATING + " REAL,"
                + COLUMN_IS_CLEAN + " INTEGER,"
                + COLUMN_IMAGE_PATH + " TEXT,"
                + COLUMN_LATITUDE + " REAL,"
                + COLUMN_LONGITUDE + " REAL,"
                + COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(CREATE_TOILETS_TABLE);

        String CREATE_REVIEWS_TABLE = "CREATE TABLE " + TABLE_REVIEWS + "("
                + COLUMN_REVIEW_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_REVIEW_TOILET + " TEXT,"
                + COLUMN_REVIEW_LOCATION + " TEXT,"
                + COLUMN_REVIEW_TYPE + " TEXT,"
                + COLUMN_REVIEW_RATING + " REAL,"
                + COLUMN_REVIEW_COMMENT + " TEXT"
                + ")";
        db.execSQL(CREATE_REVIEWS_TABLE);

        insertDefaultToilets(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_TOILETS + " ADD COLUMN " + COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0");
        }
    }

    // --- Default Toilets ---
    private void insertDefaultToilets(SQLiteDatabase db) {
        insertToilet(db, "Public Toilet A", "Public", 4.2f, true, null, 6.9271, 79.8612);
        insertToilet(db, "Restaurant Toilet B", "Restaurant", 3.8f, false, null, 6.9278, 79.8620);
        insertToilet(db, "Shopping Mall Toilet C", "Mall", 4.5f, true, null, 6.9265, 79.8605);
    }

    private void insertToilet(SQLiteDatabase db, String name, String type, float rating,
                              boolean isClean, String imagePath, double latitude, double longitude) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_IS_CLEAN, isClean ? 1 : 0);
        values.put(COLUMN_IMAGE_PATH, imagePath);
        values.put(COLUMN_LATITUDE, latitude);
        values.put(COLUMN_LONGITUDE, longitude);
        values.put(COLUMN_IS_FAVORITE, 0);
        db.insert(TABLE_TOILETS, null, values);
    }

    // --- Toilets Methods ---
    public boolean insertToilet(String name, double latitude, double longitude, float rating,
                                String type, boolean isClean, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_IS_CLEAN, isClean ? 1 : 0);
        values.put(COLUMN_IMAGE_PATH, imagePath);
        values.put(COLUMN_LATITUDE, latitude);
        values.put(COLUMN_LONGITUDE, longitude);
        values.put(COLUMN_IS_FAVORITE, 0);
        long result = db.insert(TABLE_TOILETS, null, values);
        db.close();
        return result != -1;
    }

    public List<ToiletModel> getAllToilets() {
        List<ToiletModel> toiletList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOILETS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                toiletList.add(getToiletFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return toiletList;
    }

    public ToiletModel getToiletByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOILETS, null, COLUMN_NAME + "=?", new String[]{name}, null, null, null);
        ToiletModel toilet = null;
        if (cursor.moveToFirst()) {
            toilet = getToiletFromCursor(cursor);
        }
        cursor.close();
        db.close();
        return toilet;
    }

    private ToiletModel getToiletFromCursor(Cursor cursor) {
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
        float rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_RATING));
        boolean isClean = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_CLEAN)) == 1;
        String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH));
        double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE));
        double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE));
        boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_FAVORITE)) == 1;

        return new ToiletModel(name, type, rating, isClean, imagePath, new LatLng(latitude, longitude), isFavorite);
    }

    // --- Reviews Methods ---
    public boolean insertReview(String toiletName, String location, String type, float rating, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REVIEW_TOILET, toiletName);
        values.put(COLUMN_REVIEW_LOCATION, location);
        values.put(COLUMN_REVIEW_TYPE, type);
        values.put(COLUMN_REVIEW_RATING, rating);
        values.put(COLUMN_REVIEW_COMMENT, comment);
        long result = db.insert(TABLE_REVIEWS, null, values);
        db.close();
        return result != -1;
    }

    public List<ReviewModel> getReviewsByToilet(String toiletName) {
        List<ReviewModel> reviewList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_REVIEWS, null, COLUMN_REVIEW_TOILET + "=?",
                new String[]{toiletName}, null, null, COLUMN_REVIEW_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_LOCATION));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_TYPE));
                float rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_RATING));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_COMMENT));

                reviewList.add(new ReviewModel(toiletName, location, type, rating, comment));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reviewList;
    }

    public List<ReviewModel> getAllReviews() {
        List<ReviewModel> reviewList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_REVIEWS, null, null, null, null, null, COLUMN_REVIEW_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                String toiletName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_TOILET));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_LOCATION));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_TYPE));
                float rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_RATING));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW_COMMENT));

                reviewList.add(new ReviewModel(toiletName, location, type, rating, comment));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reviewList;
    }


    // 1. Average Rating
    public float getAverageRating(String toiletName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT AVG(" + COLUMN_REVIEW_RATING + ") as avg_rating FROM " + TABLE_REVIEWS + " WHERE " + COLUMN_REVIEW_TOILET + "=?",
                new String[]{toiletName});
        float avgRating = 0;
        if (cursor.moveToFirst()) {
            avgRating = cursor.getFloat(cursor.getColumnIndexOrThrow("avg_rating"));
        }
        cursor.close();
        db.close();
        return avgRating;
    }

    // 2. Review Count
    public int getReviewCount(String toiletName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) as count FROM " + TABLE_REVIEWS + " WHERE " + COLUMN_REVIEW_TOILET + "=?",
                new String[]{toiletName});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
        }
        cursor.close();
        db.close();
        return count;
    }

    // 3. Search Toilets
    public List<ToiletModel> searchToilets(String keyword) {
        List<ToiletModel> toilets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOILETS, null,
                COLUMN_NAME + " LIKE ? OR " + COLUMN_TYPE + " LIKE ?",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"},
                null, null, null);
        if (cursor.moveToFirst()) {
            do {
                toilets.add(getToiletFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return toilets;
    }

    // 4. Favorites
    public void setFavorite(String toiletName, boolean isFav) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_FAVORITE, isFav ? 1 : 0);
        db.update(TABLE_TOILETS, values, COLUMN_NAME + "=?", new String[]{toiletName});
        db.close();
    }

    public List<ToiletModel> getFavoriteToilets() {
        List<ToiletModel> toilets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOILETS, null, COLUMN_IS_FAVORITE + "=?", new String[]{"1"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                toilets.add(getToiletFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return toilets;
    }

    // 5. Delete Review
    public boolean deleteReview(int reviewId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_REVIEWS, COLUMN_REVIEW_ID + "=?", new String[]{String.valueOf(reviewId)});
        db.close();
        return result > 0;
    }
}
