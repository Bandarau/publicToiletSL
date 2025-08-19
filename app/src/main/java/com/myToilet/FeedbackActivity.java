package com.myToilet;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class FeedbackActivity extends AppCompatActivity {

    private ListView toiletListView;
    private ToiletDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback); // <-- new layout file name

        toiletListView = findViewById(R.id.toilet_list);
        dbHelper = new ToiletDatabaseHelper(this);

        // Get all toilets from DB
        List<ToiletModel> toilets = dbHelper.getAllToilets();
        List<String> toiletNames = new ArrayList<>();
        for (ToiletModel toilet : toilets) {
            toiletNames.add(toilet.getName());
        }

        if (toiletNames.isEmpty()) {
            toiletNames.add("No toilets available");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, toiletNames);
        toiletListView.setAdapter(adapter);

        // Handle toilet click -> feedback dialog
        toiletListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedToilet = toiletNames.get(position);
            if (selectedToilet.equals("No toilets available")) return;

            // Feedback form (rating + comment)
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(30, 20, 30, 20);

            final RatingBar ratingBar = new RatingBar(this);
            ratingBar.setNumStars(5);
            ratingBar.setStepSize(1);
            layout.addView(ratingBar);

            final EditText commentInput = new EditText(this);
            commentInput.setHint("Enter your comment");
            layout.addView(commentInput);

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Feedback for " + selectedToilet)
                    .setView(layout)
                    .setPositiveButton("Submit", (dialog, which) -> {
                        float rating = ratingBar.getRating();
                        String comment = commentInput.getText().toString().trim();

                        if (rating == 0 || comment.isEmpty()) {
                            Toast.makeText(this, "Please provide rating & comment", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        dbHelper.insertReview(selectedToilet, "Unknown", "Unisex", rating, comment);
                        Toast.makeText(this, "Feedback added!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}
