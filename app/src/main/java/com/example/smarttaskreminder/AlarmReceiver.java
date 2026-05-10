package com.example.smarttaskreminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("task_title");
        String time  = intent.getStringExtra("task_time");

        if (title == null) title = "Task Reminder";
        if (time  == null) time  = "";

        // Service start karo — woh alarm bajayegi aur screen on karegi
        Intent serviceIntent = new Intent(context, AlarmService.class);
        serviceIntent.putExtra("task_title", title);
        serviceIntent.putExtra("task_time",  time);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}