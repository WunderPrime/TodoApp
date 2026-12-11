package com.emsi.mobile.todoapp.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.emsi.mobile.todoapp.R;
import com.emsi.mobile.todoapp.adapter.TodoAdapter;
import com.emsi.mobile.todoapp.database.ToDoDatabaseHelper;
import com.emsi.mobile.todoapp.model.TodoTask;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class ToDoActivity extends AppCompatActivity implements TodoAdapter.OnTaskActionListener {

    private ToDoDatabaseHelper dbHelper;
    private TodoAdapter adapter;

    private EditText editTask;
    private TextView textEmpty;
    private RadioGroup radioFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // SharedPreferences : nom de l'utilisateur dans la barre supérieure
        TextView textViewUser = findViewById(R.id.textViewUser);
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);
        String username = prefs.getString(MainActivity.KEY_USERNAME, "Utilisateur");
        textViewUser.setText("Bienvenue, " + username + " !");

        dbHelper = ToDoDatabaseHelper.getInstance(this);

        editTask = findViewById(R.id.editTask);
        Button buttonAdd = findViewById(R.id.buttonAdd);
        textEmpty = findViewById(R.id.textEmpty);
        radioFilter = findViewById(R.id.radioFilter);

        RecyclerView recyclerView = findViewById(R.id.recyclerTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TodoAdapter(this);
        recyclerView.setAdapter(adapter);

        buttonAdd.setOnClickListener(v -> addTask());
        radioFilter.setOnCheckedChangeListener((group, checkedId) -> refreshList());

        refreshList();
    }

    private void addTask() {
        String description = editTask.getText().toString().trim();
        if (TextUtils.isEmpty(description)) {
            editTask.setError(getString(R.string.error_task));
            return;
        }
        long id = dbHelper.insertTask(description);
        if (id == -1) {
            Toast.makeText(this, R.string.error_insert, Toast.LENGTH_SHORT).show();
            return;
        }
        editTask.setText("");
        refreshList();
    }

    /** Recharge les tâches depuis la base et applique le filtre (bonus). */
    private void refreshList() {
        List<TodoTask> all = dbHelper.getAllTasks();
        List<TodoTask> filtered = new ArrayList<>();
        int checkedId = radioFilter.getCheckedRadioButtonId();

        for (TodoTask task : all) {
            if (checkedId == R.id.radioDone && !task.isDone()) continue;
            if (checkedId == R.id.radioPending && task.isDone()) continue;
            filtered.add(task);
        }

        adapter.setTasks(filtered);
        textEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ----- Callbacks de l'adapter -----

    @Override
    public void onTaskChecked(TodoTask task, boolean isDone) {
        dbHelper.updateTaskStatus(task.getId(), isDone);
        // post() : on ne modifie pas le RecyclerView pendant qu'il traite le clic
        editTask.post(this::refreshList);
    }

    @Override
    public void onTaskDelete(TodoTask task) {
        // Bonus : confirmation avant suppression
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, task.getDescription()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    refreshList();
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // ----- Menu : déconnexion -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_todo, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}