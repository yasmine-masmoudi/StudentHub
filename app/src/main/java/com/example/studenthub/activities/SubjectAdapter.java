package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.models.Subject;

import java.util.ArrayList;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Subject> subjects;
    private final int userId;
    private final DatabaseHelper db;

    public SubjectAdapter(Context context, ArrayList<Subject> subjects, int userId) {
        this.context = context;
        this.subjects = subjects;
        this.userId = userId;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subject subject = subjects.get(position);

        holder.name.setText(subject.getName());
        holder.code.setText(subject.getCode());

        holder.itemView.setOnClickListener(v -> showDetails(subject));
    }

    private void showDetails(Subject s) {
        new AlertDialog.Builder(context)
                .setTitle(s.getName())
                .setMessage("Code: " + s.getCode()
                        + "\nTeacher: " + s.getTeacher()
                        + "\nDescription: " + s.getDescription())
                .setPositiveButton("Edit", (dialog, which) -> editSubject(s))
                .setNegativeButton("Close", null)
                .setNeutralButton("Delete", (dialog, which) -> confirmDelete(s))
                .show();
    }

    private void editSubject(Subject s) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        EditText name = new EditText(context);
        name.setHint("Subject name");
        name.setText(s.getName());

        EditText code = new EditText(context);
        code.setHint("Subject code");
        code.setText(s.getCode());

        EditText teacher = new EditText(context);
        teacher.setHint("Teacher");
        teacher.setText(s.getTeacher());

        EditText description = new EditText(context);
        description.setHint("Description");
        description.setText(s.getDescription());

        layout.addView(name);
        layout.addView(code);
        layout.addView(teacher);
        layout.addView(description);

        new AlertDialog.Builder(context)
                .setTitle("Edit subject")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String n = name.getText().toString().trim();
                    String c = code.getText().toString().trim();

                    if (n.isEmpty() || c.isEmpty()) {
                        Toast.makeText(context, "Name and code are required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    s.setName(n);
                    s.setCode(c);
                    s.setTeacher(teacher.getText().toString().trim());
                    s.setDescription(description.getText().toString().trim());

                    if (db.updateSubject(s) > 0) {
                        Toast.makeText(context, "Subject updated",
                                Toast.LENGTH_SHORT).show();
                        notifyDataSetChanged();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(Subject s) {
        new AlertDialog.Builder(context)
                .setTitle("Delete subject?")
                .setMessage("Are you sure you want to delete " + s.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (db.deleteSubject(s.getId(), userId) > 0) {
                        subjects.remove(s);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Subject deleted",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, code;

        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvSubjectName);
            code = itemView.findViewById(R.id.tvSubjectCode);
        }
    }
}
