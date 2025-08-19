package com.myToilet;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ReviewsActivity extends AppCompatActivity {

    private ListView reviewsListView;
    private ToiletDatabaseHelper dbHelper;
    private ArrayList<String> reviewList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews);

        reviewsListView = findViewById(R.id.reviews_list_view);
        dbHelper = new ToiletDatabaseHelper(this);
        reviewList = new ArrayList<>();

        // Get toilet name from intent
        String toiletName = getIntent().getStringExtra("toilet_name");
        if (toiletName == null) {
            Toast.makeText(this, "No toilet selected", Toast.LENGTH_SHORT).show();
            return;
        }

        loadReviews(toiletName);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, reviewList);
        reviewsListView.setAdapter(adapter);
    }

    private void loadReviews(String toiletName) {
        List<ReviewModel> reviews = dbHelper.getReviewsByToilet(toiletName);

        if (reviews.isEmpty()) {
            reviewList.add("No reviews yet for this toilet.");
        } else {
            for (ReviewModel review : reviews) {
                String display = "🚻 " + review.getToiletName() +
                        "\n⭐ Rating: " + review.getRating() +
                        "\n💬 Comment: " + review.getComment();
                reviewList.add(display);
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
