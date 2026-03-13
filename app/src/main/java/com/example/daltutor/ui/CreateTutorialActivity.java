package com.example.daltutor.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.core.TutorialValidator;
import com.example.daltutor.core.TutorialValidator.ValidationResult;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.model.Tutorial;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

/**
 * Activity that allows a tutor to create a new tutorial session.
 * Validates all input fields before writing the session to Firebase.
 */
public class CreateTutorialActivity extends AppCompatActivity {

    private TextInputLayout tilTitle;
    private TextInputLayout tilSubject;
    private TextInputLayout tilNumber;
    private TextInputLayout tilDescription;
    private TextInputLayout tilLocation;
    private TextInputLayout tilDatetime;
    private TextInputEditText  etTitle;
    private TextInputEditText etSubject;
    private TextInputEditText etNumber;
    private TextInputEditText etDescription;
    private TextInputEditText etLocation;
    private TextInputEditText etDatetime;
    private TextInputLayout   tilCapacity;
    private TextInputEditText etCapacity;
    private MaterialButton     btnCreate;

    private TutorialValidator          validator;
    private FirebaseTutorialRepository repository;

    /** Holds the picker-selected date/time as an ISO-8601 string. */
    private String selectedDateTime = "";

    /**
     * Inflates the layout, binds views, and sets up the submit button listener.
     *
     * @param savedInstanceState saved state bundle from a previous instance, if any
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_tutorial);

        bindViews();
        validator  = new TutorialValidator();
        repository = new FirebaseTutorialRepository();

        // Open date → time picker chain when the datetime field is tapped
        etDatetime.setFocusable(false);
        etDatetime.setOnClickListener(v -> openDatePicker());
        tilDatetime.setEndIconOnClickListener(v -> openDatePicker());

        btnCreate.setOnClickListener(v -> onSubmit());
    }

    /**
     * Binds all layout views to their corresponding field variables.
     */
    private void bindViews() {
        tilTitle       = findViewById(R.id.til_tutorial_title);
        tilSubject     = findViewById(R.id.til_class_subject);
        tilNumber      = findViewById(R.id.til_class_number);
        tilDescription = findViewById(R.id.til_tutorial_description);
        tilLocation    = findViewById(R.id.til_tutorial_location);
        tilDatetime    = findViewById(R.id.til_tutorial_datetime);

        etTitle        = findViewById(R.id.et_tutorial_title);
        etSubject      = findViewById(R.id.et_class_subject);
        etNumber       = findViewById(R.id.et_class_number);
        etDescription  = findViewById(R.id.et_tutorial_description);
        etLocation     = findViewById(R.id.et_tutorial_location);
        etDatetime     = findViewById(R.id.et_tutorial_datetime);

        tilCapacity = findViewById(R.id.til_tutorial_capacity);
        etCapacity  = findViewById(R.id.et_tutorial_capacity);

        btnCreate      = findViewById(R.id.btn_create_tutorial);
    }

    /**
     * Opens a DatePickerDialog. On confirmation, chains into openTimePicker().
     */
    private void openDatePicker() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                openTimePicker(year, month, day),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    /**
     * Opens a TimePickerDialog. On confirmation, builds the ISO-8601 string
     * and updates the datetime field display.
     *
     * @param year  selected year
     * @param month selected month (0-based from DatePicker)
     * @param day   selected day
     */
    private void openTimePicker(int year, int month, int day) {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            // Build an OffsetDateTime using the device's current UTC offset
            ZoneOffset offset = OffsetDateTime.now().getOffset();
            OffsetDateTime picked = OffsetDateTime.of(
                    year, month + 1, day, hour, minute, 0, 0, offset);

            selectedDateTime = picked.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            // Show a friendly label to the user, store ISO string internally
            String display = String.format("%04d-%02d-%02d %02d:%02d",
                    year, month + 1, day, hour, minute);
            etDatetime.setText(display);

        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
    }

    /**
     * Reads all input fields, runs validation for each AC, and on success
     * builds a {@link Tutorial} and saves it to Firebase.
     * Displays an inline error on any failing field, or a toast on success or Firebase error.
     */
    private void onSubmit() {
        clearErrors();

        String title       = text(etTitle);
        String subject     = text(etSubject);
        String number      = text(etNumber);
        String description = text(etDescription);
        String location    = text(etLocation);
        String capacityStr = text(etCapacity);

        boolean hasError = false;

        ValidationResult r1 = validator.validateTitle(title);
        if (!r1.isValid()) { tilTitle.setError(r1.getErrorMessage()); etTitle.setError(r1.getErrorMessage()); hasError = true; }

        ValidationResult r2 = validator.validateClass(subject, number);
        if (!r2.isValid()) {
            String msg = r2.getErrorMessage();
            if (msg.contains("letters")) { tilSubject.setError(msg); etSubject.setError(msg); }
            else                         { tilNumber.setError(msg);  etNumber.setError(msg); }
            hasError = true;
        }

        ValidationResult r3 = validator.validateDescription(description);
        if (!r3.isValid()) { tilDescription.setError(r3.getErrorMessage()); etDescription.setError(r3.getErrorMessage()); hasError = true; }

        ValidationResult r4 = validator.validateLocation(location);
        if (!r4.isValid()) { tilLocation.setError(r4.getErrorMessage()); etLocation.setError(r4.getErrorMessage()); hasError = true; }

        // Validate against the ISO string, not the display string
        ValidationResult r5 = validator.validateDateTime(selectedDateTime);
        if (!r5.isValid()) { tilDatetime.setError(r5.getErrorMessage()); etDatetime.setError(r5.getErrorMessage()); hasError = true; }

        int capacityValue = 0;
        if (capacityStr.isEmpty()) {
            tilCapacity.setError("Capacity must not be empty");
            hasError = true;
        } else {
            try {
                capacityValue = Integer.parseInt(capacityStr);

                ValidationResult r6 = validator.validateCapacity(capacityValue);
                if (!r6.isValid()) {
                    tilCapacity.setError(r6.getErrorMessage());
                    hasError = true;
                }
            } catch (NumberFormatException e) {
                tilCapacity.setError("Please enter a valid number");
                hasError = true;
            }
        }

        if (hasError) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String uid = currentUser != null ? currentUser.getUid() : "";

        Tutorial tutorial = new Tutorial(
                null, subject, number, title, description, selectedDateTime,
                uid, location, 0.0, 0.0, null, capacityValue);

        repository.saveTutorial(tutorial, (error, ref) -> {
            if (error == null) {
                Toast.makeText(this, "Tutorial created successfully!", Toast.LENGTH_SHORT).show();

//              // Move user back to Tutor Dashboard
                Intent intent = new Intent(CreateTutorialActivity.this, TutorDashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    /**
     * Test-only hook to inject a datetime value without going through the picker UI.
     * Should not be called from production code.
     *
     * @param iso an ISO-8601 datetime string
     */
    public void setSelectedDateTimeForTesting(String iso) {
        selectedDateTime = iso;
    }

    /**
     * Clears any existing error messages from all input fields.
     */
    private void clearErrors() {
        tilTitle.setError(null);       etTitle.setError(null);
        tilSubject.setError(null);     etSubject.setError(null);
        tilNumber.setError(null);      etNumber.setError(null);
        tilDescription.setError(null); etDescription.setError(null);
        tilLocation.setError(null);    etLocation.setError(null);
        tilDatetime.setError(null);    etDatetime.setError(null);
        tilCapacity.setError(null);    etCapacity.setError(null);
    }

    /**
     * Returns the trimmed text content of the given {@link TextInputEditText}, or an empty string if null.
     *
     * @param et the input field to read
     * @return the trimmed text value
     */
    private static String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}