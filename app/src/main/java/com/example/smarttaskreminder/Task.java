package com.example.smarttaskreminder;

public class Task {
    private int id;
    private String title;
    private String date;
    private String time;
    private String color;
    private boolean done;
    private boolean hidden;
    private String repeatType; // "none", "daily", "weekly", "monthly"

    public Task(int id, String title, String date, String time,
                String color, boolean done, boolean hidden) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.color = color;
        this.done = done;
        this.hidden = hidden;
        this.repeatType = "none";
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getColor() { return color; }
    public boolean isDone() { return done; }
    public boolean isHidden() { return hidden; }
    public String getRepeatType() { return repeatType != null ? repeatType : "none"; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDate(String date) { this.date = date; }
    public void setTime(String time) { this.time = time; }
    public void setColor(String color) { this.color = color; }
    public void setDone(boolean done) { this.done = done; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
    public void setRepeatType(String repeatType) { this.repeatType = repeatType; }

    public String getRepeatLabel() {
        if (repeatType == null) return "";
        switch (repeatType) {
            case "daily":   return "🔁 Daily";
            case "weekly":  return "🔁 Weekly";
            case "monthly": return "🔁 Monthly";
            default:        return "";
        }
    }
}