package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.BottomNavHelper;
import com.example.studenthub.utils.SessionManager;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView rvSubjects;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        BottomNavHelper.setup(this, R.id.navSubjects);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        rvSubjects = findViewById(R.id.rvSubjects);
        rvSubjects.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddSubject);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddSubjectActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        int userId = session.getUserId();

        if (userId == -1) {
            Toast.makeText(this, R.string.error_session,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SubjectAdapter adapter = new SubjectAdapter(
                this, db.getSubjects(userId), userId
        );
        rvSubjects.setAdapter(adapter);
    }
}
