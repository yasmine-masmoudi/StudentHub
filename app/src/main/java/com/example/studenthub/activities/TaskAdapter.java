package com.example.studenthub.activities;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenthub.R;
import com.example.studenthub.models.Task;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Task> tasks;

    public TaskAdapter(Context context, ArrayList<Task> tasks) {
        this.context = context;
        this.tasks = tasks;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.title.setText(task.getTitle());
        holder.subject.setText(task.getSubjectName());
        holder.date.setText(context.getString(
                R.string.task_due_date) + ": " + task.getDueDate());

        String priority;
        int priorityColor;

        switch (task.getPriority()) {
            case Task.PRIORITY_HIGH:
                priority = context.getString(R.string.priority_high);
                priorityColor = Color.RED;
                break;
            case Task.PRIORITY_LOW:
                priority = context.getString(R.string.priority_low);
                priorityColor = Color.rgb(0, 128, 0);
                break;
            default:
                priority = context.getString(R.string.priority_medium);
                priorityColor = Color.rgb(220, 140, 0);
                break;
        }

        holder.priority.setText(
                context.getString(R.string.task_priority) + ": " + priority);
        holder.priority.setTextColor(priorityColor);

        String status;
        switch (task.getStatus()) {
            case Task.STATUS_IN_PROGRESS:
                status = context.getString(R.string.status_progress);
                break;
            case Task.STATUS_DONE:
                status = context.getString(R.string.status_done);
                break;
            default:
                status = context.getString(R.string.status_todo);
                break;
        }

        holder.status.setText(
                context.getString(R.string.task_status) + ": " + status);

        if (Task.STATUS_DONE.equals(task.getStatus())) {
            holder.title.setTextColor(Color.GRAY);
            holder.title.setAlpha(0.65f);
        } else {
            holder.title.setTextColor(
                    context.getResources().getColor(R.color.navy, null));
            holder.title.setAlpha(1f);
        }

        holder.itemView.setOnClickListener(v ->
                TaskDetailsActivity.open(context, task.getId()));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subject, date, priority, status;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTaskTitle);
            subject = itemView.findViewById(R.id.tvTaskSubject);
            date = itemView.findViewById(R.id.tvTaskDate);
            priority = itemView.findViewById(R.id.tvTaskPriority);
            status = itemView.findViewById(R.id.tvTaskStatus);
        }
    }
}
