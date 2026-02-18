package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;

public class DashboardChoiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_choice);

        Button tutorDashboardButton = findViewById(R.id.tutorDashboardButton);
        Button studentDashboardButton = findViewById(R.id.studentDashboardButton);

        tutorDashboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardChoiceActivity.this, TutorDashboardActivity.class);
            startActivity(intent);
        });

        studentDashboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardChoiceActivity.this, StudentDashboardActivity.class);
            startActivity(intent);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // blocks back button
            }
        });
    }
}