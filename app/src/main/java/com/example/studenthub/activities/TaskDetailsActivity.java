
package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.SessionManager;

public class TaskDetailsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Task task;
    private int userId;

    public static void open(Context context, int taskId) {
        Intent intent = new Intent(context, TaskDetailsActivity.class);
        intent.putExtra("task_id", taskId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        db = new DatabaseHelper(this);
        userId = new SessionManager(this).getUserId();

        int taskId = getIntent().getIntExtra("task_id", -1);

        if (userId == -1 || taskId == -1) {
            finish();
            return;
        }

        task = db.getTaskById(taskId, userId);

        if (task == null) {
            Toast.makeText(this, R.string.no_tasks, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnEditTask).setOnClickListener(v -> editTask());
        findViewById(R.id.btnChangeStatus).setOnClickListener(v -> changeStatus());
        findViewById(R.id.btnDeleteTask).setOnClickListener(v -> confirmDelete());

        showDetails();
    }

    private void showDetails() {
        ((android.widget.TextView) findViewById(R.id.tvDetailTitle))
                .setText(task.getTitle());

        ((android.widget.TextView) findViewById(R.id.tvDetailDescription))
                .setText(task.getDescription() == null ? "" : task.getDescription());

        ((android.widget.TextView) findViewById(R.id.tvDetailSubject))
                .setText(task.getSubjectName());

        ((android.widget.TextView) findViewById(R.id.tvDetailDate))
                .setText(getString(R.string.task_due_date) + ": " + task.getDueDate());

        ((android.widget.TextView) findViewById(R.id.tvDetailPriority))
                .setText(getString(R.string.task_priority) + ": " + task.getPriority());

        ((android.widget.TextView) findViewById(R.id.tvDetailStatus))
                .setText(getString(R.string.task_status) + ": " + task.getStatus());
    }

    private void editTask() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, 0, padding, 0);

        EditText title = new EditText(this);
        title.setHint(R.string.task_title_hint);
        title.setText(task.getTitle());

        EditText description = new EditText(this);
        description.setHint(R.string.task_description_hint);
        description.setText(task.getDescription());
        description.setMinLines(2);

        Spinner priority = new Spinner(this);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        priority.setAdapter(adapter);

        if (Task.PRIORITY_MEDIUM.equals(task.getPriority())) priority.setSelection(1);
        else if (Task.PRIORITY_HIGH.equals(task.getPriority())) priority.setSelection(2);
        else priority.setSelection(0);

        layout.addView(title);
        layout.addView(description);
        layout.addView(priority);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.task_edit)
                .setView(layout)
                .setPositiveButton(R.string.task_save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String newTitle = title.getText().toString().trim();

                    if (newTitle.isEmpty()) {
                        title.setError(getString(R.string.task_title_required));
                        return;
                    }

                    String newPriority = priority.getSelectedItemPosition() == 0
                            ? Task.PRIORITY_LOW
                            : priority.getSelectedItemPosition() == 2
                            ? Task.PRIORITY_HIGH : Task.PRIORITY_MEDIUM;

                    Task updated = new Task(
                            task.getId(), newTitle,
                            description.getText().toString().trim(),
                            task.getDueDate(), newPriority,
                            task.getStatus(), task.getSubjectId(),
                            userId, task.getSubjectName());

                    if (db.updateTask(updated) > 0) {
                        Toast.makeText(this, R.string.task_updated,
                                Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        task = updated;
                        showDetails();
                    } else {
                        Toast.makeText(this, R.string.task_add_error,
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        dialog.show();
    }

    private void changeStatus() {
        String[] statuses = getResources().getStringArray(R.array.task_status_options);

        new AlertDialog.Builder(this)
                .setTitle(R.string.task_change_status)
                .setItems(statuses, (dialog, which) -> {
                    String status = which == 0 ? Task.STATUS_TODO
                            : which == 1 ? Task.STATUS_IN_PROGRESS
                            : Task.STATUS_DONE;

                    if (db.updateTaskStatus(task.getId(), userId, status) > 0) {
                        task.setStatus(status);
                        showDetails();
                        Toast.makeText(this, R.string.task_status_updated,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.task_delete)
                .setMessage(getString(R.string.task_delete_confirm)
                        + "\n\n" + task.getTitle())
                .setPositiveButton(R.string.task_delete, (d, w) -> {
                    if (db.deleteTask(task.getId(), userId) > 0) {
                        Toast.makeText(this, R.string.task_deleted,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
