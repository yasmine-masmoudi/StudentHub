
package com.example.studenthub.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteConstraintException;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studenthub.R;
import com.example.studenthub.database.DatabaseHelper;
import com.example.studenthub.utils.AppPreferences;
import com.example.studenthub.utils.BottomNavHelper;
import com.example.studenthub.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private EditText etName, etEmail;
    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;

    private TextView tvName, tvEmail;
    private View details, editForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        if (session.getUserId() == -1) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_profile);
        BottomNavHelper.setup(this, R.id.navProfile);

        db = new DatabaseHelper(this);

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);

        etName = findViewById(R.id.etProfileName);
        etEmail = findViewById(R.id.etProfileEmail);

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        details = findViewById(R.id.profileDetails);
        editForm = findViewById(R.id.profileEditForm);

        loadProfile();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            etName.setText(tvName.getText());
            etEmail.setText(tvEmail.getText());

            clearPasswordFields();

            details.setVisibility(View.GONE);
            editForm.setVisibility(View.VISIBLE);
        });

        findViewById(R.id.btnCancelEdit).setOnClickListener(v -> {
            clearPasswordFields();
            editForm.setVisibility(View.GONE);
            details.setVisibility(View.VISIBLE);
        });

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());

        RadioGroup rgLanguage = findViewById(R.id.rgLanguage);
        RadioGroup rgTheme = findViewById(R.id.rgTheme);

        rgLanguage.check("en".equals(AppPreferences.getLanguage(this))
                ? R.id.rbEnglish : R.id.rbFrench);

        rgTheme.check("dark".equals(AppPreferences.getTheme(this))
                ? R.id.rbDark : R.id.rbLight);

        rgLanguage.setOnCheckedChangeListener((group, id) -> {
            if (id == R.id.rbFrench) {
                AppPreferences.setLanguage(this, "fr");
            } else if (id == R.id.rbEnglish) {
                AppPreferences.setLanguage(this, "en");
            }
        });

        rgTheme.setOnCheckedChangeListener((group, id) -> {
            if (id == R.id.rbLight) {
                AppPreferences.setTheme(this, "light");
            } else if (id == R.id.rbDark) {
                AppPreferences.setTheme(this, "dark");
            }
        });

        findViewById(R.id.btnProfileLogout)
                .setOnClickListener(v -> confirmLogout());
    }

    private void loadProfile() {
        String[] info = db.getUserInfo(session.getUserId());

        if (info == null) {
            redirectToLogin();
            return;
        }

        tvName.setText(info[0]);
        tvEmail.setText(info[1]);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();

        String currentPassword = etCurrentPassword.getText().toString();
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name_required));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            return;
        }

        // Vérifier si l'utilisateur souhaite modifier son mot de passe
        boolean passwordChangeRequested =
                !currentPassword.isEmpty()
                        || !newPassword.isEmpty()
                        || !confirmPassword.isEmpty();

        if (passwordChangeRequested) {

            if (currentPassword.isEmpty()
                    || newPassword.isEmpty()
                    || confirmPassword.isEmpty()) {
                Toast.makeText(this,
                        "Remplissez les trois champs du mot de passe",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!db.verifyPassword(session.getUserId(), currentPassword)) {
                etCurrentPassword.setError("Mot de passe actuel incorrect");
                return;
            }

            if (newPassword.length() < 8) {
                etNewPassword.setError("8 caractères minimum");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                etConfirmPassword.setError("Les mots de passe ne correspondent pas");
                return;
            }
        }

        try {
            int result = db.updateUser(session.getUserId(), name, email);

            if (result <= 0) {
                Toast.makeText(this, R.string.profile_save_failed,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Modifier le mot de passe seulement si demandé
            if (passwordChangeRequested) {
                int passwordResult =
                        db.updatePassword(session.getUserId(), newPassword);

                if (passwordResult <= 0) {
                    Toast.makeText(this,
                            "Profil modifié, mais échec du changement de mot de passe",
                            Toast.LENGTH_LONG).show();
                    loadProfile();
                    return;
                }
            }

            loadProfile();
            clearPasswordFields();

            editForm.setVisibility(View.GONE);
            details.setVisibility(View.VISIBLE);

            Toast.makeText(this,
                    "Profil modifié avec succès",
                    Toast.LENGTH_SHORT).show();

        } catch (SQLiteConstraintException e) {
            etEmail.setError(getString(R.string.error_email_exists));
        }
    }

    private void clearPasswordFields() {
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmer la déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Déconnexion", (dialog, which) ->
                        redirectToLogin())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void redirectToLogin() {
        session.logout();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
