package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.SessionManager;

public class TasksActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;
    private RecyclerView rvTasks;
    private TextView tvNoTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvNoTasks = findViewById(R.id.tvNoTasks);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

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

        var tasks = db.getTasks(userId);

        tvNoTasks.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        rvTasks.setVisibility(tasks.isEmpty() ? View.GONE : View.VISIBLE);

        rvTasks.setAdapter(new TaskAdapter(this, tasks));
    }
}
