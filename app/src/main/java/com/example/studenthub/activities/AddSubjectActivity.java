package com.example.studenthub.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Subject;
import com.example.studenthub.utils.SessionManager;

public class AddSubjectActivity extends AppCompatActivity {

    private EditText etName, etCode, etTeacher, etDescription;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        etName = findViewById(R.id.etSubjectName);
        etCode = findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etTeacher);
        etDescription = findViewById(R.id.etDescription);

        Button btnSave = findViewById(R.id.btnSaveSubject);
        btnSave.setOnClickListener(v -> saveSubject());
    }

    private void saveSubject() {
        String name = etName.getText().toString().trim();
        String code = etCode.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.subject_name_required));
            etName.requestFocus();
            return;
        }

        if (code.isEmpty()) {
            etCode.setError(getString(R.string.subject_name_required));
            etCode.requestFocus();
            return;
        }

        int userId = session.getUserId();

        if (userId == -1) {
            Toast.makeText(this, R.string.error_session,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Subject subject = new Subject(
                name,
                code,
                etTeacher.getText().toString().trim(),
                etDescription.getText().toString().trim(),
                userId
        );

        long result = db.addSubject(subject);

        if (result != -1) {
            Toast.makeText(this, R.string.subject_added,
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.error_saving_subject,
                    Toast.LENGTH_SHORT).show();
        }
    }
}
