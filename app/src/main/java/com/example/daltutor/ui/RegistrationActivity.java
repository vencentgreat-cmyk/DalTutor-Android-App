package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.core.CredentialValidator;
import com.example.daltutor.auth.AuthRepository.AuthCallback;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.core.RoleManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

/**
 * Handles new user registration. Validates email, password, and role selection
 * before creating a Firebase account, then routes the user to the appropriate dashboard.
 */
public class RegistrationActivity extends AppCompatActivity {
    private EditText emailField;
    private EditText passwordField;
    private CheckBox checkBoxTutor;
    private CheckBox checkBoxStudent;
    private Button registerButton;
    private FirebaseAuthRepository authRepository;
    private TextView roleErrorTextView;

    /**
     * Initialises the Firebase auth repository, binds views, and wires up the register button.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        emailField = findViewById(R.id.editTextEmail);
        passwordField = findViewById(R.id.editTextPassword);
        checkBoxTutor = findViewById(R.id.checkBoxTutor);
        checkBoxStudent = findViewById(R.id.checkBoxStudent);
        registerButton = findViewById(R.id.buttonRegister);
        roleErrorTextView = findViewById(R.id.textViewRoleError);

        registerButton.setOnClickListener(v -> onRegisterClick());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Validates all registration fields and, if valid, creates a new Firebase user.
     * Inline field errors are shown for invalid email, weak password, or missing role selection.
     * On success, navigates to the appropriate dashboard via navigateToDashboard.
     */
    public void onRegisterClick() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        boolean isTutor = checkBoxTutor.isChecked();
        boolean isStudent = checkBoxStudent.isChecked();

        emailField.setError(null);
        passwordField.setError(null);

        boolean hasErrors = false;

        if (!CredentialValidator.isValidEmail(email)) {
            emailField.setError(getString(R.string.INVALID_EMAIL_FORMAT));
            hasErrors = true;
        }

        if (!CredentialValidator.isValidPassword(password)) {
            passwordField.setError(getString(R.string.INVALID_PASSWORD_STRENGTH));
            hasErrors = true;
        }

        if (!isTutor && !isStudent) {
            roleErrorTextView.setText(getString(R.string.INVALID_ROLE_SELECTION));
            roleErrorTextView.setVisibility(View.VISIBLE);
            hasErrors = true;
        } else {
            roleErrorTextView.setVisibility(View.GONE);
        }

        if (hasErrors) {
            return;
        }

        registerButton.setEnabled(false);

        authRepository.createUser(email, password, isTutor, isStudent, new AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                Toast.makeText(RegistrationActivity.this,
                        getString(R.string.REGISTRATION_SUCCESSFUL), Toast.LENGTH_SHORT).show();
                navigateToDashboard();
                registerButton.setEnabled(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (errorMessage.equals(getString(R.string.EMAIL_ALREADY_IN_USE)) ||
                        errorMessage.equals(getString(R.string.INVALID_EMAIL_FORMAT)) ||
                        errorMessage.equals(getString(R.string.INVALID_EMAIL_EMPTY))) {
                    emailField.setError(errorMessage);
                    emailField.requestFocus();
                } else if (errorMessage.equals(getString(R.string.INVALID_PASSWORD_STRENGTH)) ||
                        errorMessage.equals(getString(R.string.INVALID_PASSWORD_EMPTY))) {
                    passwordField.setError(errorMessage);
                    passwordField.requestFocus();
                } else if (errorMessage.contains("tutor") || errorMessage.contains("student")) {
                    roleErrorTextView.setText(errorMessage);
                    roleErrorTextView.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(RegistrationActivity.this,
                            getString(R.string.REGISTRATION_FAILED) + " " + errorMessage,
                            Toast.LENGTH_LONG).show();
                }
                registerButton.setEnabled(true);
            }
        });
    }

    /**
     * Fetches the newly registered user's roles and routes them to DashboardChoiceActivity
     * if they hold both roles, or directly to their single assigned dashboard otherwise.
     */
    private void navigateToDashboard() {
        RoleManager roleManager = new RoleManager();
        roleManager.fetchUserRoles(new RoleManager.RoleCallback() {
            @Override
            public void onRolesFetched(List<String> roles) {
                if (roleManager.hasBothRoles(roles)) {
                    Intent intent = new Intent(RegistrationActivity.this, DashboardChoiceActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Class<?> dashboard = roleManager.getDashboardActivity(roles.get(0));
                    Intent intent = new Intent(RegistrationActivity.this, dashboard);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RegistrationActivity.this, "Error fetching roles: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}