package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.core.TutorialSession;
import com.example.daltutor.data.TutorialFetcher;

public class TutorialDetailActivity extends AppCompatActivity {

    public static boolean USE_FAKE_DATA_FOR_TESTS = false;
    public static boolean FORCE_ERROR_MODE = false;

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

        bindViews();
        showLoading();

        String sessionId = getIntent().getStringExtra("SESSION_ID");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            showError("Error: Missing Tutorial ID.");
            return;
        }

        if (FORCE_ERROR_MODE) {
            showError("Failed to load tutorial data from Firebase.");
            return;
        }

        if (USE_FAKE_DATA_FOR_TESTS) {
            TutorialSession fake = new TutorialSession(
                    sessionId,
                    "Intro to Linked Lists",
                    "Fake_User_ID_123",
                    "2026-03-15T14:00:00-07:00",
                    "Goldberg",
                    "This is a fake description for testing."
            );
            showSession(fake);
            return;
        }

        TutorialFetcher fetcher = new TutorialFetcher();
        fetcher.fetchTutorialDetails(sessionId, new TutorialFetcher.FetchCallback() {
            @Override
            public void onSuccess(TutorialSession session) {
                if (isFinishing() || isDestroyed()) return;
                showSession(session);
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                showError(errorMessage);
            }
        });
    }

    private void bindViews() {
        progressBar = findViewById(R.id.detail_progress_bar);
        textError = findViewById(R.id.detail_text_error);
        textTitle = findViewById(R.id.detail_text_title);
        textTutorName = findViewById(R.id.detail_text_tutor_name);
        textDateTime = findViewById(R.id.detail_text_date_time);
        textLocation = findViewById(R.id.detail_text_location);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        textError.setVisibility(View.GONE);
        textTitle.setVisibility(View.GONE);
        textTutorName.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }

    private void showSession(TutorialSession session) {
        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.GONE);

        textTitle.setVisibility(View.VISIBLE);
        textTutorName.setVisibility(View.VISIBLE);
        textDateTime.setVisibility(View.VISIBLE);
        textLocation.setVisibility(View.VISIBLE);

        textTitle.setText(session.getTitle());
        // Updated to use getCreatedBy() from the new TutorialSession model
        textTutorName.setText("Tutor: " + session.getTutorName());
        textDateTime.setText(session.getDateTime());
        textLocation.setText(session.getLocationName());
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.VISIBLE);
        textError.setText(message);

        textTitle.setVisibility(View.GONE);
        textTutorName.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }
}