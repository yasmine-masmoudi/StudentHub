
package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.SessionManager;

import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private Button btnRegister;

    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();
        initializeDependencies();
        setupListeners();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
    }

    private void initializeDependencies() {
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> register());

        TextView tvLogin = findViewById(R.id.tvGoLogin);
        tvLogin.setOnClickListener(v -> finish());
    }

    private void register() {
        String name = etName.getText().toString().trim();

        String email = etEmail.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        clearErrors();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name_required));
            etName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.error_email_required));
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_password_required));
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError(getString(R.string.error_password_length));
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError(
                    getString(R.string.error_password_mismatch));
            etConfirmPassword.requestFocus();
            return;
        }

        btnRegister.setEnabled(false);

        try {
            long userId = db.registerUser(name, email, password);

            if (userId == -1) {
                etEmail.setError(getString(R.string.error_email_exists));
                etEmail.requestFocus();
                return;
            }

            session.saveUser((int) userId);

            Toast.makeText(this, R.string.success_register,
                    Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, HomeActivity.class));
            finish();

        } finally {
            btnRegister.setEnabled(true);
        }
    }

    private void clearErrors() {
        etName.setError(null);
        etEmail.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
    }
}
