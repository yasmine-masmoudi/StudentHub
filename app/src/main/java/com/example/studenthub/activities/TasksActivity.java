
package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;
    private RecyclerView rvTasks;
    private TextView tvNoTasks, tvTaskSummary;
    private Spinner spTaskFilter;

    private ArrayList<Task> allTasks;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvNoTasks = findViewById(R.id.tvNoTasks);
        tvTaskSummary = findViewById(R.id.tvTaskSummary);
        spTaskFilter = findViewById(R.id.spTaskFilter);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        ArrayAdapter<CharSequence> filters =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.task_filter_options,
                        android.R.layout.simple_spinner_item
                );

        filters.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTaskFilter.setAdapter(filters);

        spTaskFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view, int position, long id) {
                        applyFilter(position);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) { }
                });

        Button btnAdd = findViewById(R.id.btnAddTask);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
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

        allTasks = db.getTasks(userId);

        int completed = 0;
        int overdue = 0;
        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT).format(new Date());

        for (Task task : allTasks) {
            if (Task.STATUS_DONE.equals(task.getStatus())) {
                completed++;
            } else if (task.getDueDate() != null
                    && task.getDueDate().compareTo(today) < 0) {
                overdue++;
            }
        }

        tvTaskSummary.setText(getString(
                R.string.task_summary_format,
                allTasks.size(), completed, overdue));

        applyFilter(spTaskFilter.getSelectedItemPosition());
    }

    private void applyFilter(int filter) {
        if (allTasks == null) return;

        ArrayList<Task> filtered = new ArrayList<>();
        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT).format(new Date());

        for (Task task : allTasks) {
            boolean include;

            switch (filter) {
                case 1:
                    include = Task.STATUS_TODO.equals(task.getStatus());
                    break;
                case 2:
                    include = Task.STATUS_IN_PROGRESS.equals(task.getStatus());
                    break;
                case 3:
                    include = Task.STATUS_DONE.equals(task.getStatus());
                    break;
                case 4:
                    include = !Task.STATUS_DONE.equals(task.getStatus())
                            && task.getDueDate() != null
                            && task.getDueDate().compareTo(today) < 0;
                    break;
                default:
                    include = true;
            }

            if (include) filtered.add(task);
        }

        tvNoTasks.setVisibility(
                filtered.isEmpty() ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(
                filtered.isEmpty() ? View.GONE : View.VISIBLE);

        adapter = new TaskAdapter(this, filtered);
        rvTasks.setAdapter(adapter);
    }
}
