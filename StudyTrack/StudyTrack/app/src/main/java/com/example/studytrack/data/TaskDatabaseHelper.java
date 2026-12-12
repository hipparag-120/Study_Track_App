package com.example.studytrack.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.studytrack.model.Task;
import com.example.studytrack.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite data layer for StudyTrack. Keeping persistence here makes the activity
 * classes focus only on rendering and user interactions.
 */
public class TaskDatabaseHelper extends SQLiteOpenHelper {
    public static final String FILTER_ALL = "all";
    public static final String FILTER_PENDING = "pending";
    public static final String FILTER_COMPLETED = "completed";

    public static final String SORT_DUE_DATE = "due_date";
    public static final String SORT_PRIORITY = "priority";
    public static final String SORT_RECENT = "recent";

    private static final String DATABASE_NAME = "studytrack.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_SUBJECT = "subject";
    private static final String COLUMN_DUE_DATE = "due_date";
    private static final String COLUMN_PRIORITY = "priority";
    private static final String COLUMN_NOTES = "notes";
    private static final String COLUMN_COMPLETED = "is_completed";
    private static final String COLUMN_CREATED_AT = "created_at";

    public TaskDatabaseHelper(@NonNull Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT NOT NULL, "
                + COLUMN_SUBJECT + " TEXT, "
                + COLUMN_DUE_DATE + " TEXT NOT NULL, "
                + COLUMN_PRIORITY + " TEXT NOT NULL, "
                + COLUMN_NOTES + " TEXT, "
                + COLUMN_COMPLETED + " INTEGER NOT NULL DEFAULT 0, "
                + COLUMN_CREATED_AT + " INTEGER NOT NULL"
                + ")";
        database.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        // There are no migrations yet. Add versioned migrations here in future releases.
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(database);
    }

    public long insertTask(@NonNull Task task) {
        if (task.getCreatedAt() == 0) {
            task.setCreatedAt(System.currentTimeMillis());
        }
        long id = getWritableDatabase().insert(TABLE_TASKS, null, toContentValues(task));
        if (id != -1) {
            task.setId((int) id);
        }
        return id;
    }

    public boolean updateTask(@NonNull Task task) {
        int rows = getWritableDatabase().update(
                TABLE_TASKS,
                toContentValues(task),
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(task.getId())}
        );
        return rows > 0;
    }

    public boolean deleteTask(int taskId) {
        return getWritableDatabase().delete(
                TABLE_TASKS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    public boolean setTaskCompleted(int taskId, boolean completed) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLETED, completed ? 1 : 0);
        return getWritableDatabase().update(
                TABLE_TASKS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)}
        ) > 0;
    }

    @Nullable
    public Task getTask(int taskId) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_TASKS,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst() ? taskFromCursor(cursor) : null;
        }
    }

    @NonNull
    public List<Task> getTasks(@NonNull String filter, @NonNull String sort) {
        String selection = null;
        if (FILTER_PENDING.equals(filter)) {
            selection = COLUMN_COMPLETED + " = 0";
        } else if (FILTER_COMPLETED.equals(filter)) {
            selection = COLUMN_COMPLETED + " = 1";
        }

        List<Task> tasks = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_TASKS,
                null,
                selection,
                null,
                null,
                null,
                createSortOrder(sort)
        )) {
            while (cursor.moveToNext()) {
                tasks.add(taskFromCursor(cursor));
            }
        }
        return tasks;
    }

    @NonNull
    public TaskStatistics getStatistics() {
        SQLiteDatabase database = getReadableDatabase();
        int total = countRows(database, null, null);
        int completed = countRows(database, COLUMN_COMPLETED + " = 1", null);
        int pending = countRows(database, COLUMN_COMPLETED + " = 0", null);
        int overdue = countRows(
                database,
                COLUMN_COMPLETED + " = 0 AND " + COLUMN_DUE_DATE + " < ?",
                new String[]{DateUtils.todayForStorage()}
        );
        return new TaskStatistics(total, pending, completed, overdue);
    }

    private int countRows(SQLiteDatabase database, @Nullable String selection,
                          @Nullable String[] selectionArgs) {
        try (Cursor cursor = database.query(
                TABLE_TASKS,
                new String[]{"COUNT(*)"},
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    @NonNull
    private ContentValues toContentValues(@NonNull Task task) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, task.getTitle());
        values.put(COLUMN_SUBJECT, task.getSubject());
        values.put(COLUMN_DUE_DATE, task.getDueDate());
        values.put(COLUMN_PRIORITY, task.getPriority());
        values.put(COLUMN_NOTES, task.getNotes());
        values.put(COLUMN_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(COLUMN_CREATED_AT, task.getCreatedAt());
        return values;
    }

    @NonNull
    private Task taskFromCursor(@NonNull Cursor cursor) {
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
        );
    }

    @NonNull
    private String createSortOrder(@NonNull String sort) {
        if (SORT_PRIORITY.equals(sort)) {
            return "CASE " + COLUMN_PRIORITY
                    + " WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END ASC, "
                    + COLUMN_DUE_DATE + " ASC";
        }
        if (SORT_RECENT.equals(sort)) {
            return COLUMN_CREATED_AT + " DESC";
        }
        return "CASE WHEN " + COLUMN_COMPLETED + " = 1 THEN 1 ELSE 0 END ASC, "
                + COLUMN_DUE_DATE + " ASC";
    }

    /** A compact value object used by the dashboard. */
    public static class TaskStatistics {
        private final int total;
        private final int pending;
        private final int completed;
        private final int overdue;

        public TaskStatistics(int total, int pending, int completed, int overdue) {
            this.total = total;
            this.pending = pending;
            this.completed = completed;
            this.overdue = overdue;
        }

        public int getTotal() {
            return total;
        }

        public int getPending() {
            return pending;
        }

        public int getCompleted() {
            return completed;
        }

        public int getOverdue() {
            return overdue;
        }
    }
}
