package com.emsi.mobile.todoapp.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.emsi.mobile.todoapp.R;
import com.emsi.mobile.todoapp.model.TodoTask;

import java.util.ArrayList;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    /** Callbacks vers l'Activity, qui s'occupe de la base de données. */
    public interface OnTaskActionListener {
        void onTaskChecked(TodoTask task, boolean isDone);
        void onTaskDelete(TodoTask task);
    }

    private final List<TodoTask> tasks = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TodoAdapter(OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TodoTask> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        TodoTask task = tasks.get(position);

        holder.textDescription.setText(task.getDescription());
        applyDoneStyle(holder.textDescription, task.isDone());

        // On retire l'ancien listener avant setChecked (les vues sont recyclées)
        holder.checkDone.setOnCheckedChangeListener(null);
        holder.checkDone.setChecked(task.isDone());
        holder.checkDone.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onTaskChecked(task, isChecked));

        holder.buttonDelete.setOnClickListener(v -> listener.onTaskDelete(task));
    }

    /** Tâche terminée = texte barré et grisé. */
    private void applyDoneStyle(TextView textView, boolean done) {
        if (done) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setAlpha(0.5f);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setAlpha(1f);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TodoViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkDone;
        final TextView textDescription;
        final ImageButton buttonDelete;

        TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            checkDone = itemView.findViewById(R.id.checkDone);
            textDescription = itemView.findViewById(R.id.textDescription);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}