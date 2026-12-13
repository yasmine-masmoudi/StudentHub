
package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Task;
import com.example.studenthub.utils.BottomNavHelper;
import com.example.studenthub.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private SessionManager session;
    private DatabaseHelper db;
    private LinearLayout upcomingContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        if (session.getUserId() == -1) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_home);
        BottomNavHelper.setup(this, R.id.navHome);

        db = new DatabaseHelper(this);
        upcomingContainer = findViewById(R.id.upcomingDeadlinesContainer);

        Button btnSubjects = findViewById(R.id.btnSubjects);
        Button btnTasks = findViewById(R.id.btnTasks);
        ImageButton btnProfile = findViewById(R.id.btnProfile);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnSubjects.setOnClickListener(v ->
                startActivity(new Intent(this, SubjectsActivity.class)));

        btnTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TasksActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && upcomingContainer != null) {
            loadUpcomingDeadlines();
        }
    }

    private void loadUpcomingDeadlines() {
        upcomingContainer.removeAllViews();

        int userId = session.getUserId();

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        ArrayList<Task> tasks = db.getTasks(userId);

        String today = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT
        ).format(new Date());

        int count = 0;

        for (Task task : tasks) {

            String status = task.getStatus();

            // Ignorer les tâches terminées
            if (status == null ||
                    status.equalsIgnoreCase(Task.STATUS_DONE)) {
                continue;
            }

            String dueDate = task.getDueDate();

            // Afficher uniquement les échéances d'aujourd'hui ou futures
            if (dueDate == null || dueDate.compareTo(today) < 0) {
                continue;
            }

            addDeadlineCard(task);
            count++;

            if (count == 5) {
                break;
            }
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("Aucune échéance à venir pour le moment.");
            empty.setTextColor(getColor(R.color.text_gray));
            empty.setTextSize(14);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(16, 24, 16, 24);

            upcomingContainer.addView(empty);
        }
    }

    private void addDeadlineCard(Task task) {

        int padding = dp(14);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(padding, padding, padding, padding);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setElevation(dp(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(task.getTitle());
        title.setTextColor(getColor(R.color.navy));
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);

        TextView subject = new TextView(this);
        subject.setText("Matière : " +
                (task.getSubjectName() == null ||
                        task.getSubjectName().trim().isEmpty()
                        ? "Non renseignée"
                        : task.getSubjectName()));

        subject.setTextColor(getColor(R.color.text_gray));
        subject.setTextSize(13);
        subject.setPadding(0, dp(5), 0, 0);

        TextView date = new TextView(this);
        date.setText("Échéance : " + formatDate(task.getDueDate()));
        date.setTextColor(getColor(R.color.navy));
        date.setTextSize(13);
        date.setPadding(0, dp(5), 0, 0);

        TextView priority = new TextView(this);
        priority.setText("Priorité : " + task.getPriority());
        priority.setTextColor(getColor(R.color.text_gray));
        priority.setTextSize(13);
        priority.setPadding(0, dp(5), 0, 0);

        card.addView(title);
        card.addView(subject);
        card.addView(date);
        card.addView(priority);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, TasksActivity.class);
            startActivity(intent);
        });

        upcomingContainer.addView(card);
    }

    private String formatDate(String date) {
        try {
            SimpleDateFormat input = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.ROOT
            );

            SimpleDateFormat output = new SimpleDateFormat(
                    "dd/MM/yyyy", Locale.getDefault()
            );

            return output.format(input.parse(date));

        } catch (ParseException | NullPointerException e) {
            return date == null ? "" : date;
        }
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmer la déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Déconnexion", (dialog, which) ->
                        redirectToLogin())
                .setNegativeButton("Annuler", null)
                .show();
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
