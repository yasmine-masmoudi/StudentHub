package com.example.studenthub.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Subject;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Spinner spSubject, spPriority;
    private Button btnDate;
    private DatabaseHelper db;
    private SessionManager session;

    private ArrayList<Subject> subjects;
    private String selectedDate = "";

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        etTitle = findViewById(R.id.etTaskTitle);
        etDescription = findViewById(R.id.etTaskDescription);
        spSubject = findViewById(R.id.spTaskSubject);
        spPriority = findViewById(R.id.spTaskPriority);
        btnDate = findViewById(R.id.btnTaskDate);
        Button btnAdd = findViewById(R.id.btnAddTask);

        int userId = session.getUserId();

        if (userId == -1) {
            Toast.makeText(this, R.string.error_session,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadSubjects(userId);
        setupPrioritySpinner();
        btnDate.setOnClickListener(v -> showDatePicker());

        btnAdd.setOnClickListener(v -> saveTask(userId));
    }

    private void loadSubjects(int userId) {
        subjects = db.getSubjects(userId);

        ArrayAdapter<Subject> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjects
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSubject.setAdapter(adapter);
    }

    private void setupPrioritySpinner() {
        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.priority_options,
                        android.R.layout.simple_spinner_item
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPriority.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    selectedDate = dateFormat.format(selected.getTime());
                    btnDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        picker.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        picker.show();
    }

    private void saveTask(int userId) {
        String title = etTitle.getText().toString().trim();
        String description =
                etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.task_title_required));
            etTitle.requestFocus();
            return;
        }

        if (subjects.isEmpty()) {
            Toast.makeText(this, R.string.no_subjects_available,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, R.string.task_date_required,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Subject subject = (Subject) spSubject.getSelectedItem();

        if (subject == null) {
            Toast.makeText(this, R.string.task_subject_required,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String priority;
        switch (spPriority.getSelectedItemPosition()) {
            case 0:
                priority = Task.PRIORITY_LOW;
                break;
            case 2:
                priority = Task.PRIORITY_HIGH;
                break;
            default:
                priority = Task.PRIORITY_MEDIUM;
        }

        Task task = new Task(
                title,
                description,
                selectedDate,
                priority,
                Task.STATUS_TODO,
                subject.getId(),
                userId
        );

        long result = db.addTask(task);

        if (result != -1) {
            Toast.makeText(this, R.string.task_added,
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.task_add_error,
                    Toast.LENGTH_SHORT).show();
        }
    }
}
