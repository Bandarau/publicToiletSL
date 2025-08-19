package com.myToilet;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AddToiletActivity extends AppCompatActivity {

    private EditText nameInput, latInput, lngInput;
    private RatingBar ratingBar;
    private Spinner typeSpinner;
    private CheckBox cleanCheck;
    private ImageView toiletImage;
    private Uri imageUri = null; // store selected image

    private ToiletDatabaseHelper dbHelper;

    // Launcher for picking location
    private ActivityResultLauncher<Intent> locationPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_toilet);

        // --- UI Components ---
        nameInput = findViewById(R.id.input_name);
        latInput = findViewById(R.id.input_lat);
        lngInput = findViewById(R.id.input_lng);
        ratingBar = findViewById(R.id.input_rating);
        typeSpinner = findViewById(R.id.spinner_type);
        cleanCheck = findViewById(R.id.checkbox_clean);
        toiletImage = findViewById(R.id.toilet_image);

        Button saveButton = findViewById(R.id.btn_save);
        Button pickLocationBtn = findViewById(R.id.btn_pick_location);
        Button uploadImageBtn = findViewById(R.id.btn_upload_image);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        dbHelper = new ToiletDatabaseHelper(this);

        // --- Image Picker ---
        ActivityResultLauncher<Intent> imagePickerLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        toiletImage.setImageURI(imageUri); // show selected image
                    }
                });

        uploadImageBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // --- Location Picker ---
        locationPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        double lat = result.getData().getDoubleExtra("lat", 0);
                        double lng = result.getData().getDoubleExtra("lng", 0);
                        latInput.setText(String.valueOf(lat));
                        lngInput.setText(String.valueOf(lng));
                    }
                });

        pickLocationBtn.setOnClickListener(v -> {
            Intent intent = new Intent(AddToiletActivity.this, LocationPickerActivity.class);
            locationPickerLauncher.launch(intent);
        });

        // --- Save Button ---
        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String latStr = latInput.getText().toString().trim();
            String lngStr = lngInput.getText().toString().trim();

            if (name.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                float rating = ratingBar.getRating();
                String type = typeSpinner.getSelectedItem().toString();
                boolean isClean = cleanCheck.isChecked();
                String imagePath = (imageUri != null) ? imageUri.toString() : null;

                // Save to DB
                dbHelper.insertToilet(name, lat, lng, rating, type, isClean, imagePath);

                Toast.makeText(this, "Toilet added successfully!", Toast.LENGTH_SHORT).show();

                // Return to MapActivity with RESULT_OK so it refreshes
                setResult(RESULT_OK);
                finish();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid coordinates", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Bottom Navigation ---
        bottomNavigationView.setSelectedItemId(R.id.action_search);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_home) {
                startActivity(new Intent(this, MapActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.action_search) {
                return true;
            } else if (id == R.id.action_categories) {
                startActivity(new Intent(this, RatePage.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.action_account) {
                startActivity(new Intent(this, UserAcc.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
