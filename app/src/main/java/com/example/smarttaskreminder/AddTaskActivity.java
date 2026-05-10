package com.example.smarttaskreminder;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    EditText etTitle;
    Button btnSelectDate, btnSelectTime, btnSave;
    Button btnColorPurple, btnColorRed, btnColorGreen, btnColorBlue, btnColorOrange;
    TextView tvDate, tvTime;
    View colorPreview;
    RadioGroup radioGroupRepeat;

    String selectedDate = "", selectedTime = "", selectedColor = "#6200EE";
    int selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTitle        = findViewById(R.id.etTitle);
        btnSelectDate  = findViewById(R.id.btnSelectDate);
        btnSelectTime  = findViewById(R.id.btnSelectTime);
        btnSave        = findViewById(R.id.btnSave);
        tvDate         = findViewById(R.id.tvDate);
        tvTime         = findViewById(R.id.tvTime);
        colorPreview   = findViewById(R.id.colorPreview);
        btnColorPurple = findViewById(R.id.btnColorPurple);
        btnColorRed    = findViewById(R.id.btnColorRed);
        btnColorGreen  = findViewById(R.id.btnColorGreen);
        btnColorBlue   = findViewById(R.id.btnColorBlue);
        btnColorOrange = findViewById(R.id.btnColorOrange);
        radioGroupRepeat = findViewById(R.id.radioGroupRepeat);

        Calendar cal = Calendar.getInstance();
        selectedYear   = cal.get(Calendar.YEAR);
        selectedMonth  = cal.get(Calendar.MONTH);
        selectedDay    = cal.get(Calendar.DAY_OF_MONTH);
        selectedHour   = cal.get(Calendar.HOUR_OF_DAY);
        selectedMinute = cal.get(Calendar.MINUTE);

        btnSelectDate.setOnClickListener(v ->
                new DatePickerDialog(this, (view, year, month, day) -> {
                    selectedYear = year; selectedMonth = month; selectedDay = day;
                    selectedDate = day + "/" + (month + 1) + "/" + year;
                    tvDate.setText(selectedDate);
                }, selectedYear, selectedMonth, selectedDay).show());

        btnSelectTime.setOnClickListener(v ->
                new TimePickerDialog(this, (view, hour, minute) -> {
                    selectedHour = hour; selectedMinute = minute;
                    selectedTime = String.format("%02d:%02d", hour, minute);
                    tvTime.setText(selectedTime);
                }, selectedHour, selectedMinute, true).show());

        btnColorPurple.setOnClickListener(v -> setColor("#6200EE"));
        btnColorRed.setOnClickListener(v -> setColor("#F44336"));
        btnColorGreen.setOnClickListener(v -> setColor("#4CAF50"));
        btnColorBlue.setOnClickListener(v -> setColor("#2196F3"));
        btnColorOrange.setOnClickListener(v -> setColor("#FF9800"));

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter task title", Toast.LENGTH_SHORT).show();
            } else if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            } else if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show();
            } else {
                String repeatType = getSelectedRepeat();
                DatabaseHelper db = new DatabaseHelper(this);
                boolean saved = db.addTask(title, selectedDate, selectedTime,
                        selectedColor, repeatType);
                if (saved) {
                    scheduleAlarm(title, selectedTime, repeatType);
                    Toast.makeText(this, "Task saved! " + getRepeatToast(repeatType),
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error saving task", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private String getSelectedRepeat() {
        int id = radioGroupRepeat.getCheckedRadioButtonId();
        if (id == R.id.radioDaily)   return "daily";
        if (id == R.id.radioWeekly)  return "weekly";
        if (id == R.id.radioMonthly) return "monthly";
        return "none";
    }

    private String getRepeatToast(String repeatType) {
        switch (repeatType) {
            case "daily":   return "🔁 Repeats Daily";
            case "weekly":  return "🔁 Repeats Weekly";
            case "monthly": return "🔁 Repeats Monthly";
            default:        return "";
        }
    }

    private void setColor(String color) {
        selectedColor = color;
        colorPreview.setBackgroundColor(Color.parseColor(color));
    }

    private void scheduleAlarm(String title, String time, String repeatType) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute, 0);

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("task_title", title);
        intent.putExtra("task_time", time);
        intent.putExtra("repeat_type", repeatType);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, (int) System.currentTimeMillis(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "Please allow exact alarms in settings!",
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        switch (repeatType) {
            case "daily":
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent);
                break;
            case "weekly":
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY * 7,
                        pendingIntent);
                break;
            case "monthly":
                // Monthly ke liye exact alarm — har month manually reschedule hoga AlarmReceiver se
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent);
                break;
            default:
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent);
        }
    }
}