package com.example.daltutor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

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
    }
}