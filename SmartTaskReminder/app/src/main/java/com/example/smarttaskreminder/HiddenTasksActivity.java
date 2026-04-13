package com.example.smarttaskreminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HiddenTasksActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DatabaseHelper dbHelper;
    List<Task> hiddenTasks;
    TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hidden_tasks);

        recyclerView = findViewById(R.id.recyclerViewHidden);
        dbHelper = new DatabaseHelper(this);

        loadHiddenTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHiddenTasks();
    }

    private void loadHiddenTasks() {
        hiddenTasks = dbHelper.getHiddenTasks();
        adapter = new TaskAdapter(this, hiddenTasks, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onEdit(Task task) {
                Intent intent = new Intent(HiddenTasksActivity.this, UpdateTaskActivity.class);
                intent.putExtra("task_id", task.getId());
                intent.putExtra("task_title", task.getTitle());
                intent.putExtra("task_date", task.getDate());
                intent.putExtra("task_time", task.getTime());
                intent.putExtra("task_color", task.getColor());
                startActivity(intent);
            }
            @Override
            public void onDelete(Task task) {
                dbHelper.deleteTask(task.getId());
                loadHiddenTasks();
            }
            @Override
            public void onDoneChanged(Task task, boolean isDone) {
                dbHelper.setTaskDone(task.getId(), isDone);
            }
            @Override
            public void onHide(Task task) {
                // Unhide
                dbHelper.setTaskHidden(task.getId(), false);
                loadHiddenTasks();
                Toast.makeText(HiddenTasksActivity.this, "Task restored!", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
}
