package com.myToilet;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ToiletDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_toilet_detail);

        TextView nameTxt = findViewById(R.id.toiletName);
        TextView typeTxt = findViewById(R.id.toiletType);
        TextView ratingTxt = findViewById(R.id.toiletRating);
        TextView cleanTxt = findViewById(R.id.toiletClean);
        ImageView imageView = findViewById(R.id.toiletImage);

        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String type = intent.getStringExtra("type");
        float rating = intent.getFloatExtra("rating", 0);
        boolean isClean = intent.getBooleanExtra("isClean", false);
        String imagePath = intent.getStringExtra("imagePath");

        nameTxt.setText("Name: " + name);
        typeTxt.setText("Type: " + type);
        ratingTxt.setText("Rating: " + rating);
        cleanTxt.setText(isClean ? "Clean" : "Not Clean");

        if (imagePath != null && !imagePath.isEmpty()) {
            imageView.setImageURI(Uri.parse(imagePath));
        }
    }
}
