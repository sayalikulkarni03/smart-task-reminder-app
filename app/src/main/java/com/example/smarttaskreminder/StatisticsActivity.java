package com.example.smarttaskreminder;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StatisticsActivity extends AppCompatActivity {

    TextView tvTotal, tvDone, tvPending, tvHidden;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        tvTotal = findViewById(R.id.tvTotal);
        tvDone = findViewById(R.id.tvDone);
        tvPending = findViewById(R.id.tvPending);
        tvHidden = findViewById(R.id.tvHidden);

        dbHelper = new DatabaseHelper(this);
        loadStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        int total = dbHelper.getTotalTasks();
        int done = dbHelper.getDoneTasks();
        int pending = dbHelper.getPendingTasks();
        int hidden = dbHelper.getHiddenTaskCount();

        tvTotal.setText(String.valueOf(total));
        tvDone.setText(String.valueOf(done));
        tvPending.setText(String.valueOf(pending));
        tvHidden.setText(String.valueOf(hidden));
    }
}
