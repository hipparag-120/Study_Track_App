# StudyTrack — Student Task Planner

StudyTrack is an offline Android mobile app for planning study tasks. It is a compact Java micro-project designed for an Android/Java lab demonstration: students can add, edit, complete, filter, sort, and delete tasks, while the dashboard shows live totals and overdue work.

## Features

- Create tasks with title, subject, due date, priority, notes, and completion status
- Edit or delete an existing task
- Mark a task complete or reopen it directly from the list
- Filter tasks by all, pending, and completed
- Sort by due date, priority, or recently added
- Dashboard counters for total, pending, completed, and overdue tasks
- Offline SQLite storage, so data remains after restarting the app
- Clear empty states and validation for a demo-friendly experience

## Technology

- Java 17
- Android SDK 35 (minimum SDK 24 / Android 7.0)
- AndroidX, Material Components, RecyclerView
- SQLite via `SQLiteOpenHelper`

## Open and run

1. Install a current version of Android Studio with the Android 35 SDK and an Android 7.0+ emulator or device.
2. Select **Open** in Android Studio and choose this `StudyTrack` folder.
3. Let Gradle sync and download the declared dependencies.
4. Choose an emulator or connected device and select **Run**.

If you use a local Gradle installation rather than Android Studio, use Gradle 8.7 or a compatible version:

```text
gradle assembleDebug
```

The debug APK will be generated under `app/build/outputs/apk/debug/`.

## Suggested demo flow

1. Add “Complete Java Lab Record” with **High** priority and tomorrow's due date.
2. Add “Revise OOP concepts” with **Medium** priority.
3. Add a task with a past due date to demonstrate the overdue counter.
4. Switch between Pending and Completed filters.
5. Sort the list by Priority.
6. Mark a task done, edit another task, then delete one.
7. Close and reopen the app to show that SQLite retains the data.

## Project structure

```text
app/src/main/java/com/example/studytrack/
├── MainActivity.java                 Dashboard and task-list interactions
├── AddEditTaskActivity.java          Add/edit/delete task screen
├── adapter/TaskAdapter.java          RecyclerView task cards
├── data/TaskDatabaseHelper.java      SQLite CRUD and dashboard queries
├── model/Task.java                   Task data model
└── util/DateUtils.java               Date formatting and overdue checks
```

## Database schema

```sql
tasks (
  id           INTEGER PRIMARY KEY AUTOINCREMENT,
  title        TEXT NOT NULL,
  subject      TEXT,
  due_date     TEXT NOT NULL,
  priority     TEXT NOT NULL,
  notes        TEXT,
  is_completed INTEGER NOT NULL DEFAULT 0,
  created_at   INTEGER NOT NULL
)
```

## Test checklist

- Saving a task with no title shows a validation message.
- New task appears in the chosen sort order.
- Filter buttons display only their matching tasks.
- Marking complete updates both its card and dashboard counts.
- An unfinished past-due task increments **Overdue**.
- Edits and deletes remain after restarting the app.
