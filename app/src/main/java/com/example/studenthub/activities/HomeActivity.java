package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.utils.SessionManager;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Button btnSubjects = findViewById(R.id.btnSubjects);

        btnSubjects.setOnClickListener(v ->
                startActivity(new Intent(this, SubjectsActivity.class)));

        Button btnLogout = findViewById(R.id.btnLogout);
        SessionManager session = new SessionManager(this);

        btnLogout.setOnClickListener(v -> {
            session.logout();

            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}