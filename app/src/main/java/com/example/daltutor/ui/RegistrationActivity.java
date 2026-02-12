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

import com.example.daltutor.DashboardChoiceActivity;
import com.example.daltutor.R;
import com.example.daltutor.RegistrationValidator;
import com.example.daltutor.auth.AuthRepository.AuthCallback;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.core.RoleManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class RegistrationActivity extends AppCompatActivity {
    private EditText emailField;
    private EditText passwordField;
    private CheckBox checkBoxTutor;
    private CheckBox checkBoxStudent;
    private Button registerButton;
    private FirebaseAuthRepository authRepository;
    private TextView roleErrorTextView;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Initialize Firebase repository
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

        registerButton.setOnClickListener(v -> onRegisterClick(v));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void onRegisterClick(View v) {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        boolean isTutor = checkBoxTutor.isChecked();
        boolean isStudent = checkBoxStudent.isChecked();

        // clear previous errors
        emailField.setError(null);
        passwordField.setError(null);

        // validate all fields and collect errors
        boolean hasErrors = false;

        if (!RegistrationValidator.isValidEmail(email)) {
            emailField.setError(getString(R.string.INVALID_EMAIL_FORMAT));
            hasErrors = true;
        }

        if (!RegistrationValidator.isValidPassword(password)) {
            passwordField.setError(getString(R.string.INVALID_PASSWORD_STRENGTH));
            hasErrors = true;
        }

        // check if at least one role is selected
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

        // create user with Firebase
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
                // displays errors possibly returned by FirebaseAuthRepository
                if (errorMessage.equals(getString(R.string.EMAIL_ALREADY_IN_USE))) {
                    emailField.setError(errorMessage);
                    emailField.requestFocus();
                } else if (errorMessage.equals(getString(R.string.INVALID_EMAIL_FORMAT)) ||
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
                    // catch rest of errors
                    Toast.makeText(RegistrationActivity.this,
                            getString(R.string.REGISTRATION_FAILED) + " " + errorMessage,
                            Toast.LENGTH_LONG).show();
                }

                registerButton.setEnabled(true);
            }
        });
    }

    private void navigateToDashboard() {
        RoleManager roleManager = new RoleManager(firebaseAuth);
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