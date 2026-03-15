package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;

/**
 * Presents the user with a choice between the tutor and student dashboards.
 * Back navigation is disabled to prevent returning to the login flow.
 */
public class DashboardChoiceActivity extends AppCompatActivity {

    /**
     * Sets up the tutor and student dashboard buttons and disables back navigation.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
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