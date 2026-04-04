package com.example.daltutor.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.auth.FirebaseAuthRepository;
import com.example.daltutor.core.TutorialSession;
import com.example.daltutor.data.FirebaseTutorialRegistration;
import com.example.daltutor.payment.PayPalManager;
import com.example.daltutor.payment.PaymentCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Displays the details of a single tutorial session.
 * Detail data is passed via intent extras from TutorialSearchActivity,
 * avoiding a redundant Firebase fetch for data already loaded in the list.
 */
public class TutorialDetailActivity extends AppCompatActivity {

    private String tutorialID = "TUT_001";

    private static boolean useFakeDataForTests = false;
    private static boolean forceErrorMode = false;

    private ProgressBar progressBar;
    private TextView textError;
    private TextView textTitle;
    private TextView textCourseCode;
    private TextView textDescription;
    private TextView textDateTime;
    private TextView textLocation;
    private TextView textPrice;
    private TextView tvStatusMessage;

    private FirebaseAuthRepository authRepository;

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a");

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

        Button registerButton  = findViewById(R.id.tutorialRegisterButton);

        authRepository = new FirebaseAuthRepository(
                FirebaseAuth.getInstance(),
                FirebaseDatabase.getInstance(),
                this
        );

        PayPalManager paypal = getPaypal();

        setupRegisterButton(registerButton, paypal);

        String sessionId = getIntent().getStringExtra("SESSION_ID");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            showError("Error: Missing Tutorial ID.");
            return;
        }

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

        showFromIntent();
    }

    private void setupRegisterButton(Button registerButton, PayPalManager paypal) {
        registerButton.setOnClickListener(v -> {
            String scenario = getIntent().getStringExtra("TEST_SCENARIO");
            double price = getIntent().getDoubleExtra("PRICE", 0);

            if ("NOT_FOUND".equals(scenario)) {
                tvStatusMessage.setText(R.string.tutorial_not_found);
            } else if ("FULL".equals(scenario)) {
                tvStatusMessage.setText(R.string.tutorial_full);
            } else if ("SUCCESS".equals(scenario)) {
                tvStatusMessage.setText(R.string.registration_successful);
            } else {
                if (price > 0f) {
                    String uid = authRepository.getCurrentUserId();
                    if (uid == null) {
                        tvStatusMessage.setText(R.string.error_not_signed_in);
                        return;
                    }

                    startPayment(uid, paypal, price);
                } else {
                    registerForTutorial();
                }
            }
            tvStatusMessage.setVisibility(View.VISIBLE);
        });
    }

    @NonNull
    private PayPalManager getPaypal() {
        return new PayPalManager(this, new PaymentCallback() {
            @Override
            public void onSuccess(String paymentId, String state) {
                PaymentSuccessFragment fragment = PaymentSuccessFragment.newInstance(paymentId, state);
                fragment.show(getSupportFragmentManager(), "PaymentSuccessFragment");

                registerForTutorial();
            }

            @Override
            public void onCancel() {
                Toast.makeText(getApplicationContext(), "Transaction canceled", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startPayment(String uid, PayPalManager paypal, double price) {
        new FirebaseTutorialRegistration(
                FirebaseDatabase.getInstance(),
                tutorialID,
                uid,
                result -> {
                    if (result == FirebaseTutorialRegistration.Result.CAN_REGISTER) {
                        paypal.processPayment(BigDecimal.valueOf(price), uid, tutorialID);
                    } else if (result == FirebaseTutorialRegistration.Result.ALREADY_REGISTERED) {
                        tvStatusMessage.setText(R.string.tutorial_user_already_registered);
                    } else if (result == FirebaseTutorialRegistration.Result.TUTORIAL_FULL) {
                        tvStatusMessage.setText(R.string.tutorial_full);
                    } else {
                        tvStatusMessage.setText(R.string.error_registration_failed);
                    }
                }
        ).canRegister();
    }

    private void registerForTutorial() {
        String uid = authRepository.getCurrentUserId();
        if (uid == null) {
            tvStatusMessage.setText(R.string.error_not_signed_in);
            return;
        }

        FirebaseTutorialRegistration registration = new FirebaseTutorialRegistration(
                FirebaseDatabase.getInstance(),
                tutorialID,
                uid,
                result -> {
                    switch (result) {
                        case SUCCESS:
                            tvStatusMessage.setText(R.string.registration_successful);
                            break;
                        case ALREADY_REGISTERED:
                            tvStatusMessage.setText(R.string.tutorial_user_already_registered);
                            break;
                        case TUTORIAL_FULL:
                            tvStatusMessage.setText(R.string.tutorial_full);
                            break;
                        case ERROR:
                            tvStatusMessage.setText(R.string.error_registration_failed);
                            break;
                        default:
                            break;
                    }
                }
        );

        registration.register();
    }

    /**
     * Binds all view references from the layout to their corresponding fields.
     */
    private void bindViews() {
        progressBar     = findViewById(R.id.detail_progress_bar);
        textError       = findViewById(R.id.detail_text_error);
        textCourseCode  = findViewById(R.id.detail_text_course_code);
        textDescription = findViewById(R.id.detail_text_description);
        textDateTime    = findViewById(R.id.detail_text_date_time);
        textLocation    = findViewById(R.id.detail_text_location);
        textTitle       = findViewById(R.id.detail_tutorial_title);
        textPrice       = findViewById(R.id.detail_text_price);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
    }

    /**
     * Populates the detail views from intent extras passed by TutorialSearchActivity.
     */
    private void showFromIntent() {
        String title        = getIntent().getStringExtra("TITLE");
        String courseCode   = getIntent().getStringExtra("COURSE_CODE");
        String description  = getIntent().getStringExtra("DESCRIPTION");
        String rawDateTime  = getIntent().getStringExtra("DATE_TIME");
        String locationName = getIntent().getStringExtra("LOCATION_NAME");
        double price = getIntent().getDoubleExtra("PRICE", 0f);

        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.GONE);

        textTitle.setVisibility(View.VISIBLE);
        textCourseCode.setVisibility(View.VISIBLE);
        textDescription.setVisibility(View.VISIBLE);
        textDateTime.setVisibility(View.VISIBLE);
        textLocation.setVisibility(View.VISIBLE);

        textTitle.setText(title);
        textCourseCode.setText(courseCode);
        textDescription.setText(description);
        textDateTime.setText(parseDateTime(rawDateTime));
        textLocation.setText(locationName);
        textPrice.setText(price <= 0f ? "Free" : "$" + price);
    }

    /**
     * Populates the detail views from a TutorialSession.
     * Used by the fake data test path only.
     *
     * @param session the TutorialSession whose details should be displayed
     */
    private void showSession(TutorialSession session) {
        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.GONE);

        textTitle.setVisibility(View.VISIBLE);
        textCourseCode.setVisibility(View.VISIBLE);
        textDescription.setVisibility(View.VISIBLE);
        textDateTime.setVisibility(View.VISIBLE);
        textLocation.setVisibility(View.VISIBLE);

        textTitle.setText(session.getTitle());
        textCourseCode.setText(session.getTitle());
        textDescription.setText(session.getTutorName());
        textDateTime.setText(parseDateTime(session.getDateTime()));
        textLocation.setText(session.getLocationName());
    }

    /**
     * Transitions the UI into a loading state, showing the progress bar
     * and hiding all content and error views.
     */
    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        textError.setVisibility(View.GONE);
        textCourseCode.setVisibility(View.GONE);
        textDescription.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }

    /**
     * Displays an error message, hiding the progress bar and all content views.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        textError.setVisibility(View.VISIBLE);
        textError.setText(message);

        textCourseCode.setVisibility(View.GONE);
        textDescription.setVisibility(View.GONE);
        textDateTime.setVisibility(View.GONE);
        textLocation.setVisibility(View.GONE);
    }

    private String parseDateTime(String isoString) {
        if (isoString == null || isoString.isEmpty()) return "";
        try {
            return OffsetDateTime.parse(isoString).format(DISPLAY_FORMAT);
        } catch (Exception e) {
            return isoString;
        }
    }

    /**
     * @return true if fake data mode is enabled
     */
    public static boolean isUseFakeDataForTests() { return useFakeDataForTests; }

    /**
     * @param useFakeDataForTests true to enable fake data mode
     */
    public static void setUseFakeDataForTests(boolean useFakeDataForTests) {
        TutorialDetailActivity.useFakeDataForTests = useFakeDataForTests;
    }

    /**
     * @return true if error mode is enabled
     */
    public static boolean isForceErrorMode() { return forceErrorMode; }

    /**
     * @param forceErrorMode true to enable forced error mode
     */
    public static void setForceErrorMode(boolean forceErrorMode) {
        TutorialDetailActivity.forceErrorMode = forceErrorMode;
    }
}