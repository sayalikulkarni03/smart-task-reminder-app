package com.example.smarttaskreminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CalendarActivity extends AppCompatActivity {

    CalendarView calendarView;
    RecyclerView recyclerViewCalendar;
    TextView tvSelectedDate;
    DatabaseHelper dbHelper;
    TaskAdapter adapter;
    List<Task> filteredTasks;
    String currentSelectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        calendarView = findViewById(R.id.calendarView);
        recyclerViewCalendar = findViewById(R.id.recyclerViewCalendar);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);

        dbHelper = new DatabaseHelper(this);

        filteredTasks = new java.util.ArrayList<>();
        adapter = new TaskAdapter(this, filteredTasks, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onEdit(Task task) {
                Intent intent = new Intent(CalendarActivity.this, UpdateTaskActivity.class);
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
                loadTasksForDate(currentSelectedDate);
            }
            @Override
            public void onDoneChanged(Task task, boolean isDone) {
                dbHelper.setTaskDone(task.getId(), isDone);
            }
            @Override
            public void onHide(Task task) {
                dbHelper.setTaskHidden(task.getId(), true);
                loadTasksForDate(currentSelectedDate);
            }
        });

        recyclerViewCalendar.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCalendar.setAdapter(adapter);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            currentSelectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
            tvSelectedDate.setText("Tasks for: " + currentSelectedDate);
            loadTasksForDate(currentSelectedDate);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!currentSelectedDate.isEmpty()) loadTasksForDate(currentSelectedDate);
    }

    private void loadTasksForDate(String date) {
        filteredTasks.clear();
        filteredTasks.addAll(dbHelper.getTasksByDate(date));
        adapter.notifyDataSetChanged();
    }
}
