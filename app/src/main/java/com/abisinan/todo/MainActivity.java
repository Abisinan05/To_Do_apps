package com.abisinan.todo;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_title);
        }

        db = AppDatabase.getInstance(this);
        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadTasks();

        // নতুন টাস্ক যোগ করার বাটন (isCompleted ডিফল্ট false)
        fabAdd.setOnClickListener(v -> showAddTaskDialog());
    }

    private void loadTasks() {
        List<Task> taskList = db.taskDao().getAllTasks();
        TaskAdapter adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onDeleteClick(Task task) {
                db.taskDao().delete(task);
                loadTasks();
            }

            @Override
            public void onCheckChanged(Task task, boolean isChecked) {
                // চেকবক্সের স্টেট ডাটাবেজে আপডেট করা
                task.setCompleted(isChecked);
                db.taskDao().update(task);
                loadTasks(); // স্ট্রাইক থ্রু ইফেক্ট দেখানোর জন্য রিফ্রেশ
            }

            @Override
            public void onItemClick(Task task) {
                // টাস্কের উপর ক্লিক করলে এডিট ডায়ালগ আসবে
                showUpdateTaskDialog(task);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.add_new_task);
        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton(R.string.add, (dialog, which) -> {
            String taskTitle = input.getText().toString().trim();
            if (!taskTitle.isEmpty()) {
                db.taskDao().insert(new Task(taskTitle, false)); // false = নতুন টাস্ক ইনকমপ্লিট
                loadTasks();
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    // টাস্ক আপডেট করার জন্য নতুন ডায়ালগ মেথড
    private void showUpdateTaskDialog(Task task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.update_task);

        final EditText input = new EditText(this);
        input.setText(task.getTitle()); // আগের টেক্সটটি ইনপুট বক্সে সেট করা
        input.setSelection(input.getText().length()); // কার্সর শেষে নেওয়া
        builder.setView(input);

        builder.setPositiveButton(R.string.update, (dialog, which) -> {
            String updatedTitle = input.getText().toString().trim();
            if (!updatedTitle.isEmpty()) {
                task.setTitle(updatedTitle); // নতুন নাম সেট করা
                db.taskDao().update(task);   // ডাটাবেজ আপডেট
                loadTasks();                 // লিস্ট রিফ্রেশ
                Toast.makeText(MainActivity.this, R.string.task_updated, Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }
}