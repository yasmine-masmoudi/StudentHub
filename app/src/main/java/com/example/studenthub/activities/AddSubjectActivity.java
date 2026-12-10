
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

    EditText etName, etCode, etTeacher, etDescription;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        etName = findViewById(R.id.etSubjectName);
        etCode = findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etTeacher);
        etDescription = findViewById(R.id.etDescription);

        Button btnSave = findViewById(R.id.btnSaveSubject);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String code = etCode.getText().toString().trim();
            String teacher = etTeacher.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, R.string.error_required_fields,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = session.getUserId();
            if (userId == -1) {
                Toast.makeText(this, R.string.error_session,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Subject subject = new Subject(name, code, teacher, description, userId);
            long result = db.addSubject(subject);

            if (result != -1) {
                Toast.makeText(this, R.string.subject_added,
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.error_saving_subject,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
