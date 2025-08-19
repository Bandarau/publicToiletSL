package com.myToilet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class UserAcc extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_acc);

        TextView userName = findViewById(R.id.user_name);
        TextView userEmail = findViewById(R.id.user_email);
        Button btnLogout = findViewById(R.id.btn_logout);


        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "No Name");
        String email = prefs.getString("user_email", "No Email");

        userName.setText(name);
        userEmail.setText(email);

        // Logout button
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();  // remove saved data
            editor.apply();

            // Redirect to login screen
            Intent intent = new Intent(UserAcc.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.action_account); // Highlight current

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.action_home) {
                startActivity(new Intent(UserAcc.this, MapActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.action_search) {
                startActivity(new Intent(UserAcc.this, AddToiletActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.action_categories) {
                startActivity(new Intent(UserAcc.this, RatePage.class));
                overridePendingTransition(0, 0);
                return true;
            } else return id == R.id.action_account; // Already here
        });
    }
}
