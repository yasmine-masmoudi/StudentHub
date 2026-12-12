package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.utils.BottomNavHelper;
import com.example.studenthub.utils.SessionManager;

public class HomeActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        BottomNavHelper.setup(this, R.id.navHome);

        session = new SessionManager(this);

        Button btnSubjects = findViewById(R.id.btnSubjects);
        Button btnTasks = findViewById(R.id.btnTasks);
        ImageButton btnProfile = findViewById(R.id.btnProfile);        Button btnLogout = findViewById(R.id.btnLogout);

        btnSubjects.setOnClickListener(v ->
                startActivity(new Intent(this, SubjectsActivity.class)));
        btnTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TasksActivity.class)));

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            session.logout();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
