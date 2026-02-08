package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailField;
    private Button submitButton;
    private TextView statusText;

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

        submitButton.setOnClickListener(view -> submitEmail());
    }

    private void submitEmail() {
        String email = emailField.getText().toString();

        emailField.setText("");

        Toast.makeText(this, email, Toast.LENGTH_LONG).show();
    }
}