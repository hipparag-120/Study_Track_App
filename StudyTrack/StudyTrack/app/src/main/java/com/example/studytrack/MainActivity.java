package com.example.studytrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studytrack.adapter.TaskAdapter;
import com.example.studytrack.data.TaskDatabaseHelper;
import com.example.studytrack.model.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/** Main dashboard: summary counters, filters, sorting, and the current task list. */
public class MainActivity extends AppCompatActivity implements TaskAdapter.TaskActionListener {
    private TaskDatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;
    private TextView totalCountText;
    private TextView pendingCountText;
    private TextView completedCountText;
    private TextView overdueCountText;
    private TextView emptyTitleText;
    private TextView emptySubtitleText;
    private View emptyStateLayout;
    private MaterialButton sortButton;

    private String activeFilter = TaskDatabaseHelper.FILTER_ALL;
    private String activeSort = TaskDatabaseHelper.SORT_DUE_DATE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new TaskDatabaseHelper(this);
        bindViews();
        configureTaskList();
        configureFilters();
        configureButtons();
    }

    private void bindViews() {
        totalCountText = findViewById(R.id.totalCountText);
        pendingCountText = findViewById(R.id.pendingCountText);
        completedCountText = findViewById(R.id.completedCountText);
        overdueCountText = findViewById(R.id.overdueCountText);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        emptyTitleText = findViewById(R.id.emptyTitleText);
        emptySubtitleText = findViewById(R.id.emptySubtitleText);
        sortButton = findViewById(R.id.sortButton);
    }

    private void configureTaskList() {
        RecyclerView recyclerView = findViewById(R.id.tasksRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        taskAdapter = new TaskAdapter(this);
        recyclerView.setAdapter(taskAdapter);
    }

    private void configureFilters() {
        MaterialButtonToggleGroup filterGroup = findViewById(R.id.filterToggleGroup);
        filterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            if (checkedId == R.id.filterPendingButton) {
                activeFilter = TaskDatabaseHelper.FILTER_PENDING;
            } else if (checkedId == R.id.filterCompletedButton) {
                activeFilter = TaskDatabaseHelper.FILTER_COMPLETED;
            } else {
                activeFilter = TaskDatabaseHelper.FILTER_ALL;
            }
            loadDashboard();
        });
        // MaterialButton's XML checked state is not guaranteed to initialize a group.
        filterGroup.check(R.id.filterAllButton);
    }

    private void configureButtons() {
        FloatingActionButton addTaskFab = findViewById(R.id.addTaskFab);
        addTaskFab.setOnClickListener(view -> startActivity(
                new Intent(this, AddEditTaskActivity.class)
        ));
        sortButton.setOnClickListener(this::showSortMenu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (taskAdapter != null) {
            loadDashboard();
        }
    }

    private void loadDashboard() {
        TaskDatabaseHelper.TaskStatistics statistics = databaseHelper.getStatistics();
        totalCountText.setText(String.valueOf(statistics.getTotal()));
        pendingCountText.setText(String.valueOf(statistics.getPending()));
        completedCountText.setText(String.valueOf(statistics.getCompleted()));
        overdueCountText.setText(String.valueOf(statistics.getOverdue()));

        List<Task> tasks = databaseHelper.getTasks(activeFilter, activeSort);
        taskAdapter.submitList(tasks);
        updateEmptyState(tasks.isEmpty());
    }

    private void updateEmptyState(boolean isEmpty) {
        emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (!isEmpty) {
            return;
        }
        if (TaskDatabaseHelper.FILTER_ALL.equals(activeFilter)) {
            emptyTitleText.setText(R.string.no_tasks_title);
            emptySubtitleText.setText(R.string.no_tasks_subtitle);
        } else {
            emptyTitleText.setText(R.string.no_tasks_for_filter);
            emptySubtitleText.setText(R.string.no_tasks_for_filter_subtitle);
        }
    }

    private void showSortMenu(@NonNull View anchor) {
        android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(this, anchor);
        Menu menu = popupMenu.getMenu();
        menu.add(0, 1, 0, R.string.sort_by_due_date);
        menu.add(0, 2, 1, R.string.sort_by_priority);
        menu.add(0, 3, 2, R.string.sort_by_recent);
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                activeSort = TaskDatabaseHelper.SORT_DUE_DATE;
                sortButton.setText(R.string.sort_by_due_date);
            } else if (item.getItemId() == 2) {
                activeSort = TaskDatabaseHelper.SORT_PRIORITY;
                sortButton.setText(R.string.sort_by_priority);
            } else {
                activeSort = TaskDatabaseHelper.SORT_RECENT;
                sortButton.setText(R.string.sort_by_recent);
            }
            loadDashboard();
            return true;
        });
        popupMenu.show();
    }

    @Override
    public void onTaskClicked(@NonNull Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onStatusClicked(@NonNull Task task) {
        databaseHelper.setTaskCompleted(task.getId(), !task.isCompleted());
        loadDashboard();
    }

    @Override
    public void onDeleteClicked(@NonNull Task task) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_task_question)
                .setMessage(R.string.delete_task_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    databaseHelper.deleteTask(task.getId());
                    loadDashboard();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}

