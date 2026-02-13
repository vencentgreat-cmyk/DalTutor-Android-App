package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.daltutor.DashboardChoiceActivity;
import com.example.daltutor.R;
import com.example.daltutor.auth.AuthRepository;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.core.RoleManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class LoginActivity extends AppCompatActivity {
    private EditText loginEmail;
    private EditText loginPassword;
    private Button loginButton;
    private Button forgotPasswordButton;
    private FirebaseAuthRepository authRepository;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginButton);
        forgotPasswordButton = findViewById(R.id.forgotPasswordButton);

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );
        if (authRepository.isUserSignedIn()) {
            loginSuccessful(authRepository.getCurrentUserId());
        }

        loginButton.setOnClickListener(v -> {
            String email = loginEmail.getText().toString().trim();
            String password = loginPassword.getText().toString().trim();
            authRepository.signIn(email, password, new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(String userId) {
                    loginSuccessful(userId);
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.LOGIN_AUTHENTICATION_FAILED) + " " + error,
                            Toast.LENGTH_LONG).show();
                    loginPassword.setText("");
                }
            });
        });

        forgotPasswordButton.setOnClickListener(v -> {
            Intent forgotPasswordPage = new Intent(this, ForgotPasswordActivity.class);
            startActivity(forgotPasswordPage);
        });

    }

    protected void loginSuccessful(String userId) {
        RoleManager roleManager = new RoleManager(firebaseAuth);
        roleManager.fetchUserRoles(new RoleManager.RoleCallback() {
            @Override
            public void onRolesFetched(List<String> roles) {
                if (roleManager.hasBothRoles(roles)) {
                    // navigate to the dashboard selector
                    Intent intent = new Intent(LoginActivity.this, DashboardChoiceActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // navigate to the dashboard they have
                    Class<?> dashboard = roleManager.getDashboardActivity(roles.get(0));
                    Intent intent = new Intent(LoginActivity.this, dashboard);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }


}