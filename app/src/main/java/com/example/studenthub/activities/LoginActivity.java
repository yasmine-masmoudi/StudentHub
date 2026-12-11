package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.SessionManager;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail;
    private EditText etPassword;
    private ImageButton btnToggle;
    private Button btnLogin;

    private DatabaseHelper db;
    private SessionManager session;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        initializeDependencies();
        setupListeners();
    }

    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnToggle = findViewById(R.id.btnTogglePassword);

    }

    private void initializeDependencies() {
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
    }

    private void setupListeners() {

        btnLogin.setOnClickListener(v -> login());

        TextView tvRegister = findViewById(R.id.tvGoRegister);
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        btnToggle.setOnClickListener(v -> {

            if (etPassword.getInputType()
                    == (android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {

                etPassword.setInputType(
                        android.text.InputType.TYPE_CLASS_TEXT
                                | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);

                btnToggle.setAlpha(0.55f);

            } else {

                etPassword.setInputType(
                        android.text.InputType.TYPE_CLASS_TEXT
                                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

                btnToggle.setAlpha(1f);
            }

            etPassword.setSelection(etPassword.getText().length());
        });
    }

    private void login() {
        String email = etEmail.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String password = etPassword.getText().toString();

        etEmail.setError(null);
        etPassword.setError(null);

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.error_email_required));
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_password_required));
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);

        try {
            int userId = db.authenticateUser(email, password);

            if (userId != -1) {
                session.saveUser(userId);

                startActivity(new Intent(this, HomeActivity.class));
                finish();
            } else {
                etPassword.setError(
                        getString(R.string.error_invalid_credentials));
                etPassword.requestFocus();
            }

        } finally {
            btnLogin.setEnabled(true);
        }
    }

}
