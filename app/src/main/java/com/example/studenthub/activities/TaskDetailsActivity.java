
package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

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

        db = new DatabaseHelper(this);
        userId = new SessionManager(this).getUserId();

        int taskId = getIntent().getIntExtra("task_id", -1);

        if (userId == -1 || taskId == -1) {
            finish();
            return;
        }

        task = db.getTaskById(taskId, userId);

        if (task == null) {
            Toast.makeText(this, R.string.no_tasks,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        showDetails();
    }


    private void showDetails() {
        String message =
                (task.getDescription() == null ? "" : task.getDescription())
                        + "\n\n" + getString(R.string.task_due_date)
                        + ": " + task.getDueDate()
                        + "\n" + getString(R.string.task_priority)
                        + ": " + task.getPriority()
                        + "\n" + getString(R.string.task_status)
                        + ": " + task.getStatus()
                        + "\n" + task.getSubjectName();

        new AlertDialog.Builder(this)
                .setTitle(task.getTitle())
                .setMessage(message)
                .setPositiveButton(R.string.task_edit,
                        (dialog, which) -> showEditDialog())
                .setNeutralButton(R.string.task_change_status,
                        (dialog, which) -> showStatusDialog())
                .setNegativeButton(R.string.task_delete,
                        (dialog, which) -> confirmDelete())
                .setOnCancelListener(dialog -> finish())
                .show();
    }



    private void showEditDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = 32;
        layout.setPadding(padding, 8, padding, 8);

        EditText title = new EditText(this);
        title.setHint(R.string.task_title_hint);
        title.setText(task.getTitle());

        EditText description = new EditText(this);
        description.setHint(R.string.task_description_hint);
        description.setText(task.getDescription());

        EditText date = new EditText(this);
        date.setHint(R.string.task_due_date_hint);
        date.setText(task.getDueDate());
        date.setFocusable(false);
        date.setOnClickListener(v -> showDatePicker(date));

        layout.addView(title);
        layout.addView(description);
        layout.addView(date);

        new AlertDialog.Builder(this)
                .setTitle(R.string.task_edit)
                .setView(layout)
                .setPositiveButton(R.string.task_save, (dialog, which) -> {
                    String newTitle = title.getText().toString().trim();

                    if (newTitle.isEmpty() || date.getText().toString().isEmpty()) {
                        Toast.makeText(this, R.string.task_title_required,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    task.setTitle(newTitle);
                    task.setDescription(description.getText().toString().trim());
                    task.setDueDate(date.getText().toString());

                    if (db.updateTask(task) > 0) {
                        Toast.makeText(this, R.string.task_updated,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showDatePicker(EditText dateField) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    dateField.setText(new SimpleDateFormat(
                            "yyyy-MM-dd", Locale.ROOT
                    ).format(selected.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        picker.show();
    }

    private void showStatusDialog() {
        String[] statuses = {
                getString(R.string.status_todo),
                getString(R.string.status_progress),
                getString(R.string.status_done)
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.task_change_status)
                .setItems(statuses, (dialog, which) -> {
                    String status;

                    if (which == 0) status = Task.STATUS_TODO;
                    else if (which == 1) status = Task.STATUS_IN_PROGRESS;
                    else status = Task.STATUS_DONE;

                    if (db.updateTaskStatus(task.getId(), userId, status) > 0) {
                        Toast.makeText(this, R.string.task_status_updated,
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.task_delete)
                .setMessage(R.string.task_delete_confirm)
                .setPositiveButton(R.string.task_delete, (dialog, which) -> {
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
