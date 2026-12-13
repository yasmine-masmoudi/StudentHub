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
        View view = LayoutInflater.from(parent.getContext())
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


    private void showDetails(Subject subject) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.dialog_subject_details, null);

        TextView name = view.findViewById(R.id.tvDetailSubjectName);
        TextView code = view.findViewById(R.id.tvDetailSubjectCode);
        TextView teacher = view.findViewById(R.id.tvDetailTeacher);
        TextView description = view.findViewById(R.id.tvDetailDescription);

        name.setText(subject.getName());
        code.setText(subject.getCode());
        teacher.setText(subject.getTeacher() == null
                || subject.getTeacher().trim().isEmpty()
                ? "Non renseigné" : subject.getTeacher());

        description.setText(subject.getDescription() == null
                || subject.getDescription().trim().isEmpty()
                ? "Aucune description" : subject.getDescription());

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setPositiveButton(R.string.edit_subject,
                        (d, which) -> editSubject(subject))
                .setNegativeButton(R.string.close, null)
                .setNeutralButton(R.string.delete_subject,
                        (d, which) -> confirmDelete(subject))
                .create();

        dialog.show();
    }

    private void editSubject(Subject subject) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * context.getResources()
                .getDisplayMetrics().density);
        layout.setPadding(padding, 0, padding, 0);

        EditText name = new EditText(context);
        name.setHint(R.string.subject_name);
        name.setText(subject.getName());

        EditText code = new EditText(context);
        code.setHint(R.string.subject_code);
        code.setText(subject.getCode());

        EditText teacher = new EditText(context);
        teacher.setHint(R.string.teacher_name);
        teacher.setText(subject.getTeacher());

        EditText description = new EditText(context);
        description.setHint(R.string.subject_description);
        description.setText(subject.getDescription());
        description.setMinLines(2);

        layout.addView(name);
        layout.addView(code);
        layout.addView(teacher);
        layout.addView(description);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(R.string.subject_edit_title)
                .setView(layout)
                .setPositiveButton(R.string.save_subject, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {
                            String newName = name.getText().toString().trim();
                            String newCode = code.getText().toString().trim();

                            if (newName.isEmpty() || newCode.isEmpty()) {
                                Toast.makeText(context,
                                        R.string.subject_name_required,
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            Subject updated = new Subject(
                                    subject.getId(),
                                    newName,
                                    newCode,
                                    teacher.getText().toString().trim(),
                                    description.getText().toString().trim(),
                                    userId
                            );

                            if (db.updateSubject(updated) > 0) {
                                int index = subjects.indexOf(subject);
                                if (index != -1) {
                                    subjects.set(index, updated);
                                    notifyItemChanged(index);
                                }

                                Toast.makeText(context,
                                        R.string.subject_updated,
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            } else {
                                Toast.makeText(context,
                                        R.string.error_updating_subject,
                                        Toast.LENGTH_SHORT).show();
                            }
                        }));

        dialog.show();
    }

    private void confirmDelete(Subject subject) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(context.getString(
                        R.string.confirm_delete_message,
                        subject.getName()))
                .setPositiveButton(R.string.delete_subject,
                        (dialog, which) -> {
                            if (db.deleteSubject(subject.getId(), userId) > 0) {
                                int index = subjects.indexOf(subject);
                                if (index != -1) {
                                    subjects.remove(index);
                                    notifyItemRemoved(index);
                                }

                                Toast.makeText(context,
                                        R.string.subject_deleted,
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context,
                                        R.string.error_deleting_subject,
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, code;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvSubjectName);
            code = itemView.findViewById(R.id.tvSubjectCode);
        }
    }
}
