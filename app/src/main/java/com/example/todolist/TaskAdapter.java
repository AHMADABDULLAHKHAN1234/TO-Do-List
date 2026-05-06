package com.example.todolist;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private ArrayList<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onDeleteClick(int position);
        void onStatusChange(int position, boolean isCompleted);
    }

    public TaskAdapter(ArrayList<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.taskText.setText(task.getTitle());

        // Set priority indicator color
        int priorityColor;
        switch (task.getPriority()) {
            case 1: priorityColor = Color.parseColor("#FFC107"); break; // Medium - Yellow
            case 2: priorityColor = Color.parseColor("#F44336"); break; // High - Red
            default: priorityColor = Color.parseColor("#4CAF50"); break; // Low - Green
        }
        if (holder.priorityIndicator != null) {
            holder.priorityIndicator.setBackgroundColor(priorityColor);
        }

        // Clear listener before setting checked state to avoid triggering it
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCompleted());
        updateTaskStyle(holder.taskText, task.isCompleted());

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION) {
                Task currentTask = taskList.get(currentPos);
                currentTask.setCompleted(isChecked);
                updateTaskStyle(holder.taskText, isChecked);
                if (listener != null) {
                    listener.onStatusChange(currentPos, isChecked);
                }
            }
        });

        holder.deleteBtn.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION && listener != null) {
                listener.onDeleteClick(currentPos);
            }
        });
    }

    private void updateTaskStyle(TextView textView, boolean isCompleted) {
        if (isCompleted) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setAlpha(0.5f);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            textView.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskText;
        CheckBox checkBox;
        ImageButton deleteBtn;
        View priorityIndicator;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskText = itemView.findViewById(R.id.taskText);
            checkBox = itemView.findViewById(R.id.checkBox);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }
    }
}
