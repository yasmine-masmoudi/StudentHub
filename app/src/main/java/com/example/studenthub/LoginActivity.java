package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        tvGoRegister.setOnClickListener(v -> {

            Toast.makeText(this, "Clic détecté !", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}