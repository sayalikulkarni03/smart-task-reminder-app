package com.example.smarttaskreminder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.concurrent.Executor;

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

        // Security: verify identity before showing hidden tasks
        verifyIdentityBeforeAccess();
    }

    private void verifyIdentityBeforeAccess() {
        BiometricManager bm = BiometricManager.from(this);
        if (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                == BiometricManager.BIOMETRIC_SUCCESS) {
            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt prompt = new BiometricPrompt(this, executor,
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            loadHiddenTasks();
                        }
                        @Override
                        public void onAuthenticationFailed() {
                            Toast.makeText(HiddenTasksActivity.this,
                                    "Authentication failed!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            // Fingerprint cancel/error -> fallback to password
                            askPasswordToAccess();
                        }
                    });
            BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Hidden Tasks - Verify Identity")
                    .setSubtitle("Use fingerprint or enter password")
                    .setNegativeButtonText("Use Password")
                    .build();
            prompt.authenticate(info);
        } else {
            // No fingerprint available, use password
            askPasswordToAccess();
        }
    }

    private void askPasswordToAccess() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("Enter your password");

        new MaterialAlertDialogBuilder(this)
                .setTitle("🔒 Hidden Tasks")
                .setMessage("Enter password to access hidden tasks:")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton("Unlock", (dialog, which) -> {
                    String entered = input.getText().toString().trim();
                    SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                    String saved = prefs.getString("password", "");
                    if (entered.equals(saved)) {
                        loadHiddenTasks();
                    } else {
                        Toast.makeText(this, "Wrong password! Access denied.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> finish())
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Only reload if already authenticated (adapter not null)
        if (recyclerView.getAdapter() != null) {
            loadHiddenTasks();
        }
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
                dbHelper.setTaskHidden(task.getId(), false);
                loadHiddenTasks();
                Toast.makeText(HiddenTasksActivity.this, "Task restored!", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
}