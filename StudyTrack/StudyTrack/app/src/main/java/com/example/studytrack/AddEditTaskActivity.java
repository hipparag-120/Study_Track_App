package com.example.studytrack;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studytrack.data.TaskDatabaseHelper;
import com.example.studytrack.model.Task;
import com.example.studytrack.util.DateUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

/** Add a new task or edit an existing task. */
public class AddEditTaskActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_ID = "extra_task_id";

    private TaskDatabaseHelper databaseHelper;
    private TextInputEditText titleEditText;
    private TextInputEditText subjectEditText;
    private TextInputEditText notesEditText;
    private Button dueDateButton;
    private Spinner prioritySpinner;
    private SwitchMaterial completedSwitch;
    private MaterialButton saveTaskButton;
    private MaterialButton deleteTaskButton;
    private Task taskBeingEdited;
    private String selectedDueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        databaseHelper = new TaskDatabaseHelper(this);
        selectedDueDate = DateUtils.todayForStorage();
        configureToolbar();
        bindViews();
        loadTaskIfEditing();
        configureInteractions();
    }

    private void configureToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.editTaskToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(
                    getIntent().hasExtra(EXTRA_TASK_ID) ? R.string.edit_task : R.string.add_task
            );
        }
    }

    private void bindViews() {
        titleEditText = findViewById(R.id.titleEditText);
        subjectEditText = findViewById(R.id.subjectEditText);
        notesEditText = findViewById(R.id.notesEditText);
        dueDateButton = findViewById(R.id.dueDateButton);
        prioritySpinner = findViewById(R.id.prioritySpinner);
        completedSwitch = findViewById(R.id.completedSwitch);
        saveTaskButton = findViewById(R.id.saveTaskButton);
        deleteTaskButton = findViewById(R.id.deleteTaskButton);
        updateDueDateLabel();
    }

    private void loadTaskIfEditing() {
        int taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        if (taskId == -1) {
            prioritySpinner.setSelection(1); // Medium is a practical default for new tasks.
            return;
        }

        taskBeingEdited = databaseHelper.getTask(taskId);
        if (taskBeingEdited == null) {
            Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleEditText.setText(taskBeingEdited.getTitle());
        subjectEditText.setText(taskBeingEdited.getSubject());
        notesEditText.setText(taskBeingEdited.getNotes());
        selectedDueDate = taskBeingEdited.getDueDate();
        completedSwitch.setChecked(taskBeingEdited.isCompleted());
        prioritySpinner.setSelection(priorityIndex(taskBeingEdited.getPriority()));
        saveTaskButton.setText(R.string.update_task);
        deleteTaskButton.setVisibility(View.VISIBLE);
        updateDueDateLabel();
    }

    private void configureInteractions() {
        dueDateButton.setOnClickListener(view -> showDatePicker());
        saveTaskButton.setOnClickListener(view -> saveTask());
        deleteTaskButton.setOnClickListener(view -> confirmDelete());
    }

    private void showDatePicker() {
        Calendar currentDate = DateUtils.calendarFromStorageDate(selectedDueDate);
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDueDate = DateUtils.toStorageDate(year, month, dayOfMonth);
                    updateDueDateLabel();
                },
                currentDate.get(Calendar.YEAR),
                currentDate.get(Calendar.MONTH),
                currentDate.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void updateDueDateLabel() {
        dueDateButton.setText(DateUtils.toDisplayDate(selectedDueDate));
    }

    private void saveTask() {
        String title = textFrom(titleEditText);
        if (TextUtils.isEmpty(title)) {
            titleEditText.setError(getString(R.string.title_required));
            titleEditText.requestFocus();
            return;
        }

        String subject = textFrom(subjectEditText);
        if (TextUtils.isEmpty(subject)) {
            subject = getString(R.string.general_subject);
        }

        String priority = String.valueOf(prioritySpinner.getSelectedItem());
        String notes = textFrom(notesEditText);
        boolean isCompleted = completedSwitch.isChecked();

        if (taskBeingEdited == null) {
            Task newTask = new Task(
                    0,
                    title,
                    subject,
                    selectedDueDate,
                    priority,
                    notes,
                    isCompleted,
                    System.currentTimeMillis()
            );
            databaseHelper.insertTask(newTask);
            Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
        } else {
            taskBeingEdited.setTitle(title);
            taskBeingEdited.setSubject(subject);
            taskBeingEdited.setDueDate(selectedDueDate);
            taskBeingEdited.setPriority(priority);
            taskBeingEdited.setNotes(notes);
            taskBeingEdited.setCompleted(isCompleted);
            databaseHelper.updateTask(taskBeingEdited);
            Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confirmDelete() {
        if (taskBeingEdited == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_task_question)
                .setMessage(R.string.delete_task_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    databaseHelper.deleteTask(taskBeingEdited.getId());
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    private int priorityIndex(@NonNull String priority) {
        String[] priorities = getResources().getStringArray(R.array.priority_options);
        for (int index = 0; index < priorities.length; index++) {
            if (priorities[index].equals(priority)) {
                return index;
            }
        }
        return 1;
    }

    @NonNull
    private String textFrom(@NonNull TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
