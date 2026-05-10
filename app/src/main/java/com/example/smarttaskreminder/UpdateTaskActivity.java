package com.example.smarttaskreminder;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class UpdateTaskActivity extends AppCompatActivity {

    EditText etTitle;
    Button btnSelectDate, btnSelectTime, btnUpdate;
    Button btnColorPurple, btnColorRed, btnColorGreen, btnColorBlue, btnColorOrange;
    TextView tvDate, tvTime;
    View colorPreview;

    String selectedDate = "", selectedTime = "", selectedColor = "#6200EE";
    int taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_task);

        etTitle = findViewById(R.id.etTitle);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnUpdate = findViewById(R.id.btnUpdate);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        colorPreview = findViewById(R.id.colorPreview);
        btnColorPurple = findViewById(R.id.btnColorPurple);
        btnColorRed = findViewById(R.id.btnColorRed);
        btnColorGreen = findViewById(R.id.btnColorGreen);
        btnColorBlue = findViewById(R.id.btnColorBlue);
        btnColorOrange = findViewById(R.id.btnColorOrange);

        taskId = getIntent().getIntExtra("task_id", -1);
        String title = getIntent().getStringExtra("task_title");
        selectedDate = getIntent().getStringExtra("task_date");
        selectedTime = getIntent().getStringExtra("task_time");
        selectedColor = getIntent().getStringExtra("task_color");
        if (selectedColor == null) selectedColor = "#6200EE";

        etTitle.setText(title);
        tvDate.setText(selectedDate);
        tvTime.setText(selectedTime);
        colorPreview.setBackgroundColor(Color.parseColor(selectedColor));

        btnSelectDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = day + "/" + (month + 1) + "/" + year;
                tvDate.setText(selectedDate);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSelectTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime = String.format("%02d:%02d", hour, minute);
                tvTime.setText(selectedTime);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        btnColorPurple.setOnClickListener(v -> setColor("#6200EE"));
        btnColorRed.setOnClickListener(v -> setColor("#F44336"));
        btnColorGreen.setOnClickListener(v -> setColor("#4CAF50"));
        btnColorBlue.setOnClickListener(v -> setColor("#2196F3"));
        btnColorOrange.setOnClickListener(v -> setColor("#FF9800"));

        btnUpdate.setOnClickListener(v -> {
            String newTitle = etTitle.getText().toString().trim();
            if (newTitle.isEmpty()) {
                Toast.makeText(this, "Please enter task title", Toast.LENGTH_SHORT).show();
            } else if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            } else if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show();
            } else {
                DatabaseHelper db = new DatabaseHelper(this);
                boolean updated = db.updateTask(taskId, newTitle, selectedDate, selectedTime, selectedColor);
                if (updated) {
                    Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error updating task", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setColor(String color) {
        selectedColor = color;
        colorPreview.setBackgroundColor(Color.parseColor(color));
    }
}
