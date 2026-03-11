package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.daltutor.R;

/**
 * TutorialDetailActivity
 *
 * This Activity is responsible for displaying the detailed information
 * of a specific tutorial session. It handles the UI logic.
 */
public class TutorialDetailActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView textError;
    private TextView textTitle;
    private TextView textTutorName;
    private TextView textDateTime;
    private TextView textLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_detail);

        initializeViews();

        showLoadingState();

        loadMockDataForTest();
    }

    private void initializeViews() {
        progressBar = findViewById(R.id.detail_progress_bar);
        textError = findViewById(R.id.detail_text_error);
        textTitle = findViewById(R.id.detail_text_title);
        textTutorName = findViewById(R.id.detail_text_tutor_name);
        textDateTime = findViewById(R.id.detail_text_date_time);
        textLocation = findViewById(R.id.detail_text_location);
    }

    private void showLoadingState() {
        progressBar.setVisibility(View.VISIBLE);
        textError.setVisibility(View.GONE);
    }

    private void loadMockDataForTest() {

        progressBar.setVisibility(View.GONE);

        textTitle.setText("Intro to Linked Lists");
        textTutorName.setText("Tutor: Jane Doe");
        textDateTime.setText("2026-03-15T14:00:00-07:00");
        textLocation.setText("Goldberg");
    }
}