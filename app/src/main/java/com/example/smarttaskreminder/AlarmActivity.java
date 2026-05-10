package com.example.smarttaskreminder;

import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AlarmActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Lock screen pe bhi dikhao aur screen on karo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON  |
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        setContentView(R.layout.activity_alarm);

        String title = getIntent().getStringExtra("task_title");
        String time  = getIntent().getStringExtra("task_time");
        if (title == null) title = "Task Reminder";
        if (time  == null) time  = "";

        TextView tvTitle = findViewById(R.id.tvAlarmTitle);
        TextView tvTime  = findViewById(R.id.tvAlarmTime);
        Button   btnStop = findViewById(R.id.btnStopAlarm);

        tvTitle.setText(title);
        tvTime.setText("⏰ " + time);

        // Stop button — AlarmService band karo
        btnStop.setOnClickListener(v -> {
            AlarmService.stopAlarm(this);
            finish();
        });
    }

    @Override
    public void onBackPressed() {

    }
}