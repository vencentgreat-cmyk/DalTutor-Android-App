package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.core.CredentialValidator;
import com.example.daltutor.data.FirebaseCRUD;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailField;
    private Button submitButton;
    private TextView statusText;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emailField = findViewById(R.id.emailField);
        submitButton = findViewById(R.id.submitButton);
        statusText = findViewById(R.id.statusLabel);

        auth = FirebaseAuth.getInstance();

        submitButton.setOnClickListener(view -> submitEmail());
    }

    private void submitEmail() {
        String email = emailField.getText().toString();

        if (!CredentialValidator.isValidEmail(email)) {
            statusText.setText(getString(R.string.INVALID_EMAIL_FORMAT));
            return;
        }

        Task<Void> task = auth.sendPasswordResetEmail(email);

        task.addOnFailureListener(e -> {
            statusText.setText(getString(R.string.email_not_registered));
        });

        task.addOnSuccessListener(x -> {
            emailField.setText("");
            statusText.setText(getString(R.string.password_reset_sent));
        });
    }
}