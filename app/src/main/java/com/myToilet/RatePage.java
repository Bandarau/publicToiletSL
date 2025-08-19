package com.myToilet;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class RatePage extends AppCompatActivity {

    private ImageView toiletImage;
    private TextView toiletName, toiletType, cleanStatus;
    private RatingBar toiletRating;
    private EditText toiletComment;
    private Button submitButton, btnViewReviews;
    private BottomNavigationView bottomNavigationView;

    private ToiletDatabaseHelper dbHelper;
    private ToiletModel currentToilet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rate_page);

        // --- UI Elements ---
        toiletImage = findViewById(R.id.toilet_image);
        toiletName = findViewById(R.id.toilet_name);
        toiletType = findViewById(R.id.toilet_type);
        cleanStatus = findViewById(R.id.clean_status);
        toiletRating = findViewById(R.id.toilet_rating);
        toiletComment = findViewById(R.id.toilet_comment);
        submitButton = findViewById(R.id.submit_rating);
        btnViewReviews = findViewById(R.id.btn_view_reviews);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        dbHelper = new ToiletDatabaseHelper(this);

        // --- Load Toilet Data ---
        Intent intent = getIntent();
        String selectedToiletName = intent.getStringExtra("toilet_name");

        if (selectedToiletName != null) {
            currentToilet = dbHelper.getToiletByName(selectedToiletName);
        } else {
            List<ToiletModel> allToilets = dbHelper.getAllToilets();
            if (!allToilets.isEmpty()) {
                currentToilet = allToilets.get(0); // default first toilet
            }
        }

        if (currentToilet != null) {
            toiletName.setText(currentToilet.getName());
            toiletType.setText("Type: " + currentToilet.getType());
            cleanStatus.setText(currentToilet.isClean() ? "✅ Clean" : "❌ Not Clean");

            String imagePath = currentToilet.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                toiletImage.setImageURI(Uri.parse(imagePath));
            } else {
                toiletImage.setImageResource(R.drawable.ic_home); // default image
            }
        }

        // --- Submit Review ---
        submitButton.setOnClickListener(v -> {
            if (currentToilet == null) return;

            float rating = toiletRating.getRating();
            String comment = toiletComment.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.insertReview(
                    currentToilet.getName(),
                    currentToilet.getLocationString(),
                    currentToilet.getType(),
                    rating,
                    comment
            );

            if (success) {
                Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                toiletRating.setRating(0);
                toiletComment.setText("");
            } else {
                Toast.makeText(this, "Error saving review. Try again.", Toast.LENGTH_SHORT).show();
            }
        });

        // --- View Reviews ---
        btnViewReviews.setOnClickListener(v -> {
            if (currentToilet == null) return;

            Intent reviewIntent = new Intent(RatePage.this, ReviewsActivity.class);
            reviewIntent.putExtra("toilet_name", currentToilet.getName());
            startActivity(reviewIntent);
        });

        // --- Bottom Navigation ---
        bottomNavigationView.setSelectedItemId(R.id.action_categories);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_home) {
                startActivity(new Intent(this, MapActivity.class));
                overridePendingTransition(0, 0);
            } else if (id == R.id.action_search) {
                startActivity(new Intent(this, AddToiletActivity.class));
                overridePendingTransition(0, 0);
            } else if (id == R.id.action_categories) {
                return true; // already here
            } else if (id == R.id.action_account) {
                startActivity(new Intent(this, UserAcc.class));
                overridePendingTransition(0, 0);
            }
            return true;
        });
    }
}
