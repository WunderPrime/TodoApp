package com.emsi.mobile.todoapp.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.emsi.mobile.todoapp.R;

/** Activity d'authentification (reprise du TP3). */
public class MainActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "user_prefs";
    public static final String KEY_USERNAME = "username";

    private EditText editUsername;
    private EditText editPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        Button buttonLogin = findViewById(R.id.buttonLogin);

        // Pré-remplir avec le dernier utilisateur connecté
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        editUsername.setText(prefs.getString(KEY_USERNAME, ""));

        buttonLogin.setOnClickListener(v -> login());
    }

    private void login() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString();

        if (TextUtils.isEmpty(username)) {
            editUsername.setError(getString(R.string.error_username));
            return;
        }
        if (password.length() < 4) {
            editPassword.setError(getString(R.string.error_password));
            return;
        }

        // Mémoriser le nom de l'utilisateur connecté
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_USERNAME, username)
                .apply();

        startActivity(new Intent(this, ToDoActivity.class));
        finish();
    }
}