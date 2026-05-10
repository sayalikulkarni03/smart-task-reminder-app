package com.example.smarttaskreminder;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    RecyclerView recyclerView;
    FloatingActionButton fabAddTask;
    TabLayout tabLayout;
    TaskAdapter adapter;
    List<Task> taskList;
    DatabaseHelper dbHelper;

    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAddTask = findViewById(R.id.fabAddTask);
        tabLayout = findViewById(R.id.tabLayout);

        dbHelper = new DatabaseHelper(this);

        adapter = new TaskAdapter(this, null, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        requestNotificationPermission();
        requestExactAlarmPermission();

        loadAllTasks();

        fabAddTask.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class)));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: loadAllTasks(); break;
                    case 1:
                        startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
                        break;
                    case 2:
                        startActivity(new Intent(MainActivity.this, CalendarActivity.class));
                        break;
                    case 3:
                        startActivity(new Intent(MainActivity.this, StatisticsActivity.class));
                        break;
                    case 4:
                        startActivity(new Intent(MainActivity.this, HiddenTasksActivity.class));
                        break;
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) loadAllTasks();
            }
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    private void requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                Toast.makeText(this, "Please allow exact alarms for reminders!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications enabled!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        tabLayout.selectTab(tabLayout.getTabAt(0));
        loadAllTasks();
    }

    private void loadAllTasks() {
        taskList = dbHelper.getAllVisibleTasks();
        adapter = new TaskAdapter(this, taskList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onEdit(Task task) {
        Intent intent = new Intent(this, UpdateTaskActivity.class);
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
        loadAllTasks();
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDoneChanged(Task task, boolean isDone) {
        dbHelper.setTaskDone(task.getId(), isDone);
        Toast.makeText(this, isDone ? "Task marked done!" : "Task unmarked", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onHide(Task task) {
        dbHelper.setTaskHidden(task.getId(), true);
        loadAllTasks();
        Toast.makeText(this, "Task hidden", Toast.LENGTH_SHORT).show();
    }
}
