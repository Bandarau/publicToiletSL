package com.myToilet;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegName, etRegEmail, etRegPassword, etRegConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private UserDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new UserDBHelper(this);

        etRegName = findViewById(R.id.etRegName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etRegName.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String password = etRegPassword.getText().toString().trim();
            String confirmPassword = etRegConfirmPassword.getText().toString().trim();

            if (name.isEmpty()) {
                etRegName.setError("Name is required");
                etRegName.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                etRegEmail.setError("Email is required");
                etRegEmail.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                etRegPassword.setError("Password is required");
                etRegPassword.requestFocus();
                return;
            }
            if (!password.equals(confirmPassword)) {
                etRegConfirmPassword.setError("Passwords do not match");
                etRegConfirmPassword.requestFocus();
                return;
            }

            if (dbHelper.checkUser(email)) {
                Toast.makeText(this, "Email already registered!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.addUser(name, email, password)) {
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                // Save name and email
                SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("user_name", name);
                editor.putString("user_email", email);
                editor.apply();

                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Registration failed!", Toast.LENGTH_SHORT).show();
            }
        });

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }
}
