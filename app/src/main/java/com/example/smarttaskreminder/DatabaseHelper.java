package com.example.smarttaskreminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tasks.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_TASKS = "tasks";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DATE = "date";
    public static final String COL_TIME = "time";
    public static final String COL_COLOR = "color";
    public static final String COL_DONE = "done";
    public static final String COL_HIDDEN = "hidden";
    public static final String COL_REPEAT = "repeat_type"; // none, daily, weekly, monthly

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_TIME + " TEXT, "
                + COL_COLOR + " TEXT DEFAULT '#6200EE', "
                + COL_DONE + " INTEGER DEFAULT 0, "
                + COL_HIDDEN + " INTEGER DEFAULT 0, "
                + COL_REPEAT + " TEXT DEFAULT 'none')";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN " + COL_REPEAT + " TEXT DEFAULT 'none'");
        }
    }

    public boolean addTask(String title, String date, String time, String color, String repeatType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_COLOR, color);
        values.put(COL_DONE, 0);
        values.put(COL_HIDDEN, 0);
        values.put(COL_REPEAT, repeatType);
        long result = db.insert(TABLE_TASKS, null, values);
        return result != -1;
    }

    // Backward compatible addTask without repeat
    public boolean addTask(String title, String date, String time, String color) {
        return addTask(title, date, time, color, "none");
    }

    private Task taskFromCursor(Cursor cursor) {
        Task task = new Task(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4),
                cursor.getInt(5) == 1,
                cursor.getInt(6) == 1
        );
        task.setRepeatType(cursor.getString(7));
        return task;
    }

    public List<Task> getAllVisibleTasks() {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " WHERE " + COL_HIDDEN + "=0", null);
        if (cursor.moveToFirst()) {
            do { taskList.add(taskFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        return taskList;
    }

    public List<Task> getHiddenTasks() {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " WHERE " + COL_HIDDEN + "=1", null);
        if (cursor.moveToFirst()) {
            do { taskList.add(taskFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        return taskList;
    }

    public List<Task> getTasksByDate(String date) {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " WHERE " + COL_DATE + "=? AND " + COL_HIDDEN + "=0",
                new String[]{date});
        if (cursor.moveToFirst()) {
            do { taskList.add(taskFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        return taskList;
    }

    public boolean updateTask(int id, String title, String date, String time, String color) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_COLOR, color);
        int result = db.update(TABLE_TASKS, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        return result > 0;
    }

    public void setTaskDone(int id, boolean done) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DONE, done ? 1 : 0);
        db.update(TABLE_TASKS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void setTaskHidden(int id, boolean hidden) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIDDEN, hidden ? 1 : 0);
        db.update(TABLE_TASKS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public boolean deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TASKS, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        return result > 0;
    }

    public int getTotalTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COL_HIDDEN + "=0", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getDoneTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS +
                " WHERE " + COL_DONE + "=1 AND " + COL_HIDDEN + "=0", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getPendingTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS +
                " WHERE " + COL_DONE + "=0 AND " + COL_HIDDEN + "=0", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getHiddenTaskCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS +
                " WHERE " + COL_HIDDEN + "=1", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public List<String[]> getAllTasks() {
        List<String[]> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS + " WHERE " + COL_HIDDEN + "=0", null);
        if (cursor.moveToFirst()) {
            do {
                taskList.add(new String[]{
                        cursor.getString(0), cursor.getString(1),
                        cursor.getString(2), cursor.getString(3)});
            } while (cursor.moveToNext());
        }
        cursor.close();
        return taskList;
    }
}