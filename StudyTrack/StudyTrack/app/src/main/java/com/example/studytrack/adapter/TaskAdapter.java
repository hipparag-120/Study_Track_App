package com.example.studytrack.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studytrack.R;
import com.example.studytrack.model.Task;
import com.example.studytrack.util.DateUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** Renders the task cards and forwards card actions back to MainActivity. */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private static final int ACTION_EDIT = 1;
    private static final int ACTION_DELETE = 2;

    private final List<Task> tasks = new ArrayList<>();
    private final TaskActionListener listener;

    public TaskAdapter(@NonNull TaskActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<Task> updatedTasks) {
        tasks.clear();
        tasks.addAll(updatedTasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public interface TaskActionListener {
        void onTaskClicked(@NonNull Task task);

        void onStatusClicked(@NonNull Task task);

        void onDeleteClicked(@NonNull Task task);
    }

    final class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView subjectText;
        private final TextView priorityText;
        private final TextView dueDateText;
        private final MaterialButton statusButton;
        private final ImageButton moreButton;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.taskTitleText);
            subjectText = itemView.findViewById(R.id.subjectText);
            priorityText = itemView.findViewById(R.id.priorityText);
            dueDateText = itemView.findViewById(R.id.dueDateText);
            statusButton = itemView.findViewById(R.id.statusButton);
            moreButton = itemView.findViewById(R.id.moreButton);
        }

        void bind(@NonNull Task task) {
            Context context = itemView.getContext();
            titleText.setText(task.getTitle());
            subjectText.setText(isBlank(task.getSubject())
                    ? context.getString(R.string.general_subject)
                    : task.getSubject());

            boolean isCompleted = task.isCompleted();
            if (isCompleted) {
                priorityText.setText(R.string.completed);
                priorityText.setTextColor(ContextCompat.getColor(context, R.color.completed_text));
                priorityText.setBackgroundResource(R.drawable.bg_completed);
                dueDateText.setText(R.string.completed);
                dueDateText.setTextColor(ContextCompat.getColor(context, R.color.completed_text));
                statusButton.setText(R.string.reopen_task);
                statusButton.setTextColor(ContextCompat.getColor(context, R.color.completed_text));
                titleText.setPaintFlags(titleText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                itemView.setAlpha(0.72f);
            } else {
                setPriorityAppearance(context, task.getPriority());
                setDueDateAppearance(context, task.getDueDate());
                statusButton.setText(R.string.mark_done);
                statusButton.setTextColor(ContextCompat.getColor(context, R.color.primary));
                titleText.setPaintFlags(titleText.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                itemView.setAlpha(1f);
            }

            itemView.setOnClickListener(view -> listener.onTaskClicked(task));
            statusButton.setOnClickListener(view -> listener.onStatusClicked(task));
            moreButton.setOnClickListener(view -> showActionMenu(task));
        }

        private void setPriorityAppearance(@NonNull Context context, @NonNull String priority) {
            priorityText.setText(priority);
            if (context.getString(R.string.priority_high).equals(priority)) {
                priorityText.setTextColor(ContextCompat.getColor(context, R.color.priority_high));
                priorityText.setBackgroundResource(R.drawable.bg_priority_high);
            } else if (context.getString(R.string.priority_medium).equals(priority)) {
                priorityText.setTextColor(ContextCompat.getColor(context, R.color.priority_medium));
                priorityText.setBackgroundResource(R.drawable.bg_priority_medium);
            } else {
                priorityText.setTextColor(ContextCompat.getColor(context, R.color.priority_low));
                priorityText.setBackgroundResource(R.drawable.bg_priority_low);
            }
        }

        private void setDueDateAppearance(@NonNull Context context, @NonNull String dueDate) {
            String displayedDate = DateUtils.toDisplayDate(dueDate);
            if (DateUtils.isOverdue(dueDate)) {
                dueDateText.setText(context.getString(R.string.overdue_label, displayedDate));
                dueDateText.setTextColor(ContextCompat.getColor(context, R.color.danger));
            } else if (DateUtils.isToday(dueDate)) {
                dueDateText.setText(R.string.due_today);
                dueDateText.setTextColor(ContextCompat.getColor(context, R.color.warning));
            } else {
                dueDateText.setText(context.getString(R.string.due_prefix, displayedDate));
                dueDateText.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            }
        }

        private void showActionMenu(@NonNull Task task) {
            PopupMenu popupMenu = new PopupMenu(itemView.getContext(), moreButton);
            popupMenu.getMenu().add(0, ACTION_EDIT, 0, R.string.edit);
            popupMenu.getMenu().add(0, ACTION_DELETE, 1, R.string.delete);
            popupMenu.setOnMenuItemClickListener(menuItem -> handleMenuItem(menuItem, task));
            popupMenu.show();
        }

        private boolean handleMenuItem(@NonNull MenuItem menuItem, @NonNull Task task) {
            if (menuItem.getItemId() == ACTION_EDIT) {
                listener.onTaskClicked(task);
                return true;
            }
            if (menuItem.getItemId() == ACTION_DELETE) {
                listener.onDeleteClicked(task);
                return true;
            }
            return false;
        }

        private boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }
    }
}

