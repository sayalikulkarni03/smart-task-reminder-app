package com.example.smarttaskreminder;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> taskList;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEdit(Task task);
        void onDelete(Task task);
        void onDoneChanged(Task task, boolean isDone);
        void onHide(Task task);
    }

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDateTime.setText(task.getDate() + "  " + task.getTime());

        // Set card background color
        int bgColor;
        try {
            bgColor = Color.parseColor(task.getColor());
        } catch (Exception e) {
            bgColor = Color.parseColor("#6200EE");
        }
        holder.cardView.setCardBackgroundColor(bgColor);

        // Auto-decide text color based on background brightness
        int textColor = isColorDark(bgColor) ? Color.WHITE : Color.parseColor("#212121");
        int subtextColor = isColorDark(bgColor) ? Color.parseColor("#DDDDDD") : Color.parseColor("#555555");
        int checkboxTint = isColorDark(bgColor) ? Color.WHITE : Color.parseColor("#222222");

        holder.checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(checkboxTint));

        // Checkbox done state
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isDone());

        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(subtextColor);
            holder.tvDateTime.setTextColor(subtextColor);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setTextColor(textColor);
            holder.tvDateTime.setTextColor(subtextColor);
        }

        // ✅ REPEAT LABEL — yahan add kiya
        String repeatLabel = task.getRepeatLabel();
        if (!repeatLabel.isEmpty()) {
            holder.tvRepeat.setText(repeatLabel);
            holder.tvRepeat.setVisibility(View.VISIBLE);
            holder.tvRepeat.setTextColor(isColorDark(bgColor)
                    ? Color.parseColor("#03DAC5")
                    : Color.parseColor("#018786"));
        } else {
            holder.tvRepeat.setVisibility(View.GONE);
        }

        holder.checkBox.setOnCheckedChangeListener((btn, isChecked) -> {
            task.setDone(isChecked);
            listener.onDoneChanged(task, isChecked);
            notifyItemChanged(position);
        });

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
        holder.btnHide.setOnClickListener(v -> listener.onHide(task));
    }

    private boolean isColorDark(int color) {
        double darkness = 1 - (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvDateTime, tvRepeat;
        CheckBox checkBox;
        Button btnEdit, btnDelete, btnHide;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvRepeat = itemView.findViewById(R.id.tvRepeat);
            checkBox = itemView.findViewById(R.id.checkBox);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnHide = itemView.findViewById(R.id.btnHide);
        }
    }
}