package com.example.studenthub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etName = findViewById(R.id.etFullName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirm = findViewById(R.id.etConfirmPassword);

        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvGoLogin);

        DatabaseHelper db = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);

        btnRegister.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (name.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_fields,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirm)) {
                Toast.makeText(this, R.string.error_password_mismatch,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, R.string.error_invalid_email,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            long userId = db.registerUser(name, email, password);

            if (userId == -1) {
                Toast.makeText(this, R.string.error_email_exists,
                        Toast.LENGTH_SHORT).show();
            } else {
                session.saveUser((int) userId);

                Toast.makeText(this, R.string.success_register,
                        Toast.LENGTH_SHORT).show();

                startActivity(new Intent(this, HomeActivity.class));
                finish();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}