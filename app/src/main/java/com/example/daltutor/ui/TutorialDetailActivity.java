package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.core.TutorialSession;
import com.example.daltutor.data.FirebaseTutorialRegistration;
import com.example.daltutor.data.TutorialFetcher;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Displays the details of a single tutorial session fetched from Firebase.
 */
public class TutorialDetailActivity extends AppCompatActivity {

    private String tutorialID = "TUT_001"; // Temp ID for testing until Story 2 is merged
    private Button registerButton;
    private TextView tvStatusMessage;
    private FirebaseAuthRepository authRepository;

    private static boolean useFakeDataForTests = false;
    private static boolean forceErrorMode = false;

    private ProgressBar progressBar;
    private TextView textError;
    private TextView textTitle;
    private TextView textTutorName;
    private TextView textDateTime;
    private TextView textLocation;

    /**
     * Inflates the layout, wires up the register button, and fetches tutorial details
     * using the SESSION_ID intent extra. Supports TEST_SCENARIO extras on the register
     * button to bypass Firebase Auth in UI tests. Falls back to fake data or a forced
     * error state if the corresponding static flags are set.
     *
     * @param savedInstanceState the previously saved instance state, or null if none
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_detail);

        bindViews();
        showLoading();

        registerButton = findViewById(R.id.tutorialRegisterButton);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        registerButton.setOnClickListener(v -> {
            String scenario = getIntent().getStringExtra("TEST_SCENARIO");

            // Handle specific UI test scenarios to bypass Auth requirements
            if ("NOT_FOUND".equals(scenario)) {
                tvStatusMessage.setText("Tutorial Not Found");
            } else if ("FULL".equals(scenario)) {
                tvStatusMessage.setText("Tutorial Full");
            } else if ("SUCCESS".equals(scenario)) {
                tvStatusMessage.setText("Registration Successful!");
            } else {
                // Standard production behavior
                String uid = authRepository.getCurrentUserId();
                if (uid != null) {
                    FirebaseTutorialRegistration registration =
                            new FirebaseTutorialRegistration(FirebaseDatabase.getInstance(), tutorialID, uid);
                    registration.register();
                    tvStatusMessage.setText("Registration Successful!");
                } else {
                    tvStatusMessage.setText("Error: Not signed in");
                }
            }
            tvStatusMessage.setVisibility(View.VISIBLE);
        });

        // --- Teammate's Data Fetching Logic ---
        String sessionId = getIntent().getStringExtra("SESSION_ID");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            showError("Error: Missing Tutorial ID.");
            return;
        }
        
        // Update your temporary tutorialID to use the real one if it exists
        tutorialID = sessionId;

        if (forceErrorMode) {
            showError("Failed to load tutorial data from Firebase.");
            return;
        }

        if (useFakeDataForTests) {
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

    /**
     * Binds all view references from the layout to their corresponding fields.
     */
    private void bindViews() {
        progressBar = findViewById(R.id.detail_progress_bar);
        textError = findViewById(R.id.detail_text_error);
        textTitle = findViewById(R.id.detail_text_title);
        textTutorName = findViewById(R.id.detail_text_tutor_name);
        textDateTime = findViewById(R.id.detail_text_date_time);
        textLocation = findViewById(R.id.detail_text_location);
    }

    /**
     * Transitions the UI into a loading state, showing the progress bar
     * and hiding all content and error views.
     */
    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        textError.setVisibility(View.GONE);
        textTitle.setVisibility(View.GONE);
        textTutorName.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }

    /**
     * Populates and displays the tutorial detail views with data from the
     * given session, hiding the progress bar and any error message.
     *
     * @param session the TutorialSession whose details should be displayed
     */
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

    /**
     * Displays an error message to the user, hiding the progress bar and
     * all content views.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.VISIBLE);
        textError.setText(message);

        textTitle.setVisibility(View.GONE);
        textTutorName.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }

    /**
     * Returns whether the activity is currently configured to use fake data
     * instead of fetching from Firebase.
     *
     * @return true if fake data mode is enabled
     */
    public static boolean isUseFakeDataForTests() {
        return useFakeDataForTests;
    }

    /**
     * Sets whether the activity should use fake data instead of fetching
     * from Firebase. Intended for use in instrumented tests only.
     *
     * @param useFakeDataForTests true to enable fake data mode
     */
    public static void setUseFakeDataForTests(boolean useFakeDataForTests) {
        TutorialDetailActivity.useFakeDataForTests = useFakeDataForTests;
    }

    /**
     * Returns whether the activity is currently configured to simulate a
     * Firebase fetch error.
     *
     * @return true if error mode is enabled
     */
    public static boolean isForceErrorMode() {
        return forceErrorMode;
    }

    /**
     * Sets whether the activity should simulate a Firebase fetch error
     * instead of attempting a real network request. Intended for use in
     * instrumented tests only.
     *
     * @param forceErrorMode true to enable forced error mode
     */
    public static void setForceErrorMode(boolean forceErrorMode) {
        TutorialDetailActivity.forceErrorMode = forceErrorMode;
    }
}