
package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.BottomNavHelper;
import com.example.studenthub.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;
    private RecyclerView rvTasks;
    private TextView tvNoTasks;
    private EditText etSearchTask;
    private Button btnFilters;

    private TextView tvTotalTasks, tvCompletedTasks, tvOverdueTasks;

    private ArrayList<Task> allTasks;
    private ArrayList<String> subjectNames;

    private int statusFilter = 0;
    private String selectedSubject = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        if (session.getUserId() == -1) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_tasks);
        BottomNavHelper.setup(this, R.id.navTasks);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvNoTasks = findViewById(R.id.tvNoTasks);
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks);
        tvOverdueTasks = findViewById(R.id.tvOverdueTasks);
        etSearchTask = findViewById(R.id.etSearchTask);
        btnFilters = findViewById(R.id.btnFilters);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        etSearchTask.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFilters.setOnClickListener(v -> showFilters());

        Button btnAdd = findViewById(R.id.btnAddTask);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (session.getUserId() == -1) {
            redirectToLogin();
            return;
        }

        allTasks = db.getTasks(session.getUserId());

        int completed = 0;
        int overdue = 0;

        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT).format(new Date());

        LinkedHashSet<String> subjects = new LinkedHashSet<>();

        for (Task task : allTasks) {
            if (Task.STATUS_DONE.equals(task.getStatus())) {
                completed++;
            } else if (task.getDueDate() != null
                    && task.getDueDate().compareTo(today) < 0) {
                overdue++;
            }

            if (task.getSubjectName() != null
                    && !task.getSubjectName().trim().isEmpty()) {
                subjects.add(task.getSubjectName());
            }
        }

        tvTotalTasks.setText(String.valueOf(allTasks.size()));
        tvCompletedTasks.setText(String.valueOf(completed));
        tvOverdueTasks.setText(String.valueOf(overdue));

        subjectNames = new ArrayList<>(subjects);

        if (selectedSubject != null
                && !subjectNames.contains(selectedSubject)) {
            selectedSubject = null;
        }

        updateFilterButton();
        applyFilters();
    }

    private void showFilters() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 *
                getResources().getDisplayMetrics().density);
        layout.setPadding(padding, 0, padding, 0);

        TextView statusLabel = new TextView(this);
        statusLabel.setText(R.string.filter_status);
        statusLabel.setTextColor(getColor(R.color.text_dark));
        statusLabel.setPadding(0, 12, 0, 6);

        Spinner spStatus = new Spinner(this);

        ArrayAdapter<CharSequence> statusAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.task_filter_options,
                        android.R.layout.simple_spinner_item);

        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spStatus.setAdapter(statusAdapter);
        spStatus.setSelection(statusFilter);

        TextView subjectLabel = new TextView(this);
        subjectLabel.setText(R.string.filter_subject);
        subjectLabel.setTextColor(getColor(R.color.text_dark));
        subjectLabel.setPadding(0, 16, 0, 6);

        Spinner spSubject = new Spinner(this);

        ArrayList<String> subjects = new ArrayList<>();
        subjects.add(getString(R.string.all_subjects));
        subjects.addAll(subjectNames);

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjects);

        subjectAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spSubject.setAdapter(subjectAdapter);

        int selectedPosition = selectedSubject == null
                ? 0 : subjects.indexOf(selectedSubject);

        spSubject.setSelection(Math.max(0, selectedPosition));

        layout.addView(statusLabel);
        layout.addView(spStatus);
        layout.addView(subjectLabel);
        layout.addView(spSubject);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.filters)
                .setView(layout)
                .setPositiveButton(R.string.apply_filters, null)
                .setNeutralButton(R.string.reset_filters, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        statusFilter =
                                spStatus.getSelectedItemPosition();

                        int position =
                                spSubject.getSelectedItemPosition();

                        selectedSubject = position == 0
                                ? null : subjects.get(position);

                        updateFilterButton();
                        applyFilters();
                        dialog.dismiss();
                    });

            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                    .setOnClickListener(v -> {
                        statusFilter = 0;
                        selectedSubject = null;
                        updateFilterButton();
                        applyFilters();
                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    private void updateFilterButton() {
        boolean active = statusFilter != 0
                || selectedSubject != null;

        btnFilters.setText(active
                ? getString(R.string.filters_active)
                : getString(R.string.filters));
    }

    private void applyFilters() {
        if (allTasks == null) return;

        ArrayList<Task> filtered = new ArrayList<>();

        String search = etSearchTask.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT).format(new Date());

        for (Task task : allTasks) {

            boolean matchesSearch = task.getTitle() != null
                    && task.getTitle().toLowerCase(Locale.ROOT)
                    .contains(search);

            boolean matchesSubject = selectedSubject == null
                    || selectedSubject.equals(task.getSubjectName());

            boolean matchesStatus;

            switch (statusFilter) {
                case 1:
                    matchesStatus =
                            Task.STATUS_TODO.equals(task.getStatus());
                    break;

                case 2:
                    matchesStatus =
                            Task.STATUS_IN_PROGRESS.equals(task.getStatus());
                    break;

                case 3:
                    matchesStatus =
                            Task.STATUS_DONE.equals(task.getStatus());
                    break;

                case 4:
                    matchesStatus =
                            !Task.STATUS_DONE.equals(task.getStatus())
                                    && task.getDueDate() != null
                                    && task.getDueDate().compareTo(today) < 0;
                    break;

                default:
                    matchesStatus = true;
            }

            if (matchesSearch && matchesSubject && matchesStatus) {
                filtered.add(task);
            }
        }

        tvNoTasks.setVisibility(
                filtered.isEmpty() ? View.VISIBLE : View.GONE);

        rvTasks.setVisibility(
                filtered.isEmpty() ? View.GONE : View.VISIBLE);

        rvTasks.setAdapter(new TaskAdapter(this, filtered));
    }

    private void redirectToLogin() {
        session.logout();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
