package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.daltutor.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {
    private EditText loginEmail;
    private EditText loginPassword;
    private Button loginButton;
    private Button forgotPasswordButton;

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

        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser loggedInUser = auth.getCurrentUser();
        if (loggedInUser != null) {
            loginSuccessful(loggedInUser);
        }

        loginButton.setOnClickListener(v -> {
            String email = loginEmail.getText().toString().trim();
            String password = loginPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.LOGIN_EMPTY_EMAIL_PASSWORD,
                        Toast.LENGTH_SHORT).show();
            } else {
                auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        // Temporary message
                        Toast.makeText(this, "Authentication Success",
                                Toast.LENGTH_SHORT).show();
                        loginSuccessful(user);
                    } else {
                        Toast.makeText(this, R.string.LOGIN_AUTHENTICATION_FAILED,
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        forgotPasswordButton.setOnClickListener(v -> {
            Intent forgotPasswordPage = new Intent(this, ForgotPasswordActivity.class);
            startActivity(forgotPasswordPage);
        });

    }

    protected void loginSuccessful(FirebaseUser user) {
        //
        // Redirect the user to the tutor or student page here
        //
    }

}