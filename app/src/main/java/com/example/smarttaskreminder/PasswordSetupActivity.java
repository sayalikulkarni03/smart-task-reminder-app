package com.example.smarttaskreminder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PasswordSetupActivity extends AppCompatActivity {

    EditText etPassword, etConfirmPassword, etFavPet;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_setup);

        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etFavPet = findViewById(R.id.etFavPet);
        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            String favPet = etFavPet.getText().toString().trim().toLowerCase();

            if (password.isEmpty() || confirmPassword.isEmpty() || favPet.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            } else {
                SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                prefs.edit()
                        .putString("password", password)
                        .putString("fav_pet", favPet)
                        .apply();
                Toast.makeText(this, "Setup complete!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(PasswordSetupActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
}
