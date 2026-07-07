package com.abisinan.todo;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.abisinan.todo.R;
import com.abisinan.todo.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onDeleteClick(Task task);
        void onCheckChanged(Task task, boolean isChecked);
        void onItemClick(Task task); // এডিটের জন্য
    }

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task currentTask = taskList.get(position);
        holder.tvTitle.setText(currentTask.getTitle());

        // আগে থেকে অন করা থাকলে চেকবক্স ট্রু করা এবং স্ট্রাইক থ্রু দেওয়া
        holder.checkBox.setOnCheckedChangeListener(null); // রিসাইকেলার ভিউর বাগ এড়াতে
        holder.checkBox.setChecked(currentTask.isCompleted());

        if (currentTask.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // চেকবক্স ক্লিকের লজিক
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onCheckChanged(currentTask, isChecked);
        });

        // ডিলিট বাটনের লজিক
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(currentTask));

        // আইটেম ক্লিকের লজিক (এডিট করার জন্য)
        holder.itemView.setOnClickListener(v -> listener.onItemClick(currentTask));
    }

    @Override
    public int getItemCount() { return taskList.size(); }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        CheckBox checkBox;
        ImageView btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            checkBox = itemView.findViewById(R.id.checkboxTask);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}