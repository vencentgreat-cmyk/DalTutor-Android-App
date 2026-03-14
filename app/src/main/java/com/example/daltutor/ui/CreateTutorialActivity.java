package com.example.daltutor.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.core.GeocodingHelper;
import com.example.daltutor.core.TutorialValidator;
import com.example.daltutor.core.TutorialValidator.ValidationResult;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.model.Tutorial;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.concurrent.Executors;

/**
 * Activity that allows a tutor to create a new tutorial session.
 * Validates all input fields before writing the session to Firebase.
 */
public class CreateTutorialActivity extends AppCompatActivity {

    private TextInputLayout   tilTitle;
    private TextInputLayout   tilSubject;
    private TextInputLayout   tilNumber;
    private TextInputLayout   tilDescription;
    private TextInputLayout   tilBuilding;
    private TextInputLayout   tilRoom;
    private TextInputLayout   tilDatetime;
    private TextInputLayout   tilCapacity;
    private TextInputEditText etTitle;
    private TextInputEditText etSubject;
    private TextInputEditText etNumber;
    private TextInputEditText etDescription;
    private TextInputEditText etBuilding;
    private TextInputEditText etRoom;
    private TextInputEditText etDatetime;
    private TextInputEditText etCapacity;
    private MaterialButton    btnCreate;

    private TutorialValidator          validator;
    private FirebaseTutorialRepository repository;

    /** Holds the picker-selected date/time as an ISO-8601 string. */
    private String selectedDateTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_tutorial);

        bindViews();
        validator  = new TutorialValidator();
        repository = new FirebaseTutorialRepository();

        etDatetime.setFocusable(false);
        etDatetime.setOnClickListener(v -> openDatePicker());
        tilDatetime.setEndIconOnClickListener(v -> openDatePicker());

        btnCreate.setOnClickListener(v -> onSubmit());
    }

    private void bindViews() {
        tilTitle       = findViewById(R.id.til_tutorial_title);
        tilSubject     = findViewById(R.id.til_class_subject);
        tilNumber      = findViewById(R.id.til_class_number);
        tilDescription = findViewById(R.id.til_tutorial_description);
        tilBuilding    = findViewById(R.id.til_tutorial_building);
        tilRoom        = findViewById(R.id.til_tutorial_room);
        tilDatetime    = findViewById(R.id.til_tutorial_datetime);
        tilCapacity    = findViewById(R.id.til_tutorial_capacity);

        etTitle        = findViewById(R.id.et_tutorial_title);
        etSubject      = findViewById(R.id.et_class_subject);
        etNumber       = findViewById(R.id.et_class_number);
        etDescription  = findViewById(R.id.et_tutorial_description);
        etBuilding     = findViewById(R.id.et_tutorial_building);
        etRoom         = findViewById(R.id.et_tutorial_room);
        etDatetime     = findViewById(R.id.et_tutorial_datetime);
        etCapacity     = findViewById(R.id.et_tutorial_capacity);

        btnCreate      = findViewById(R.id.btn_create_tutorial);
    }

    private void openDatePicker() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                openTimePicker(year, month, day),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void openTimePicker(int year, int month, int day) {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            ZoneOffset offset = OffsetDateTime.now().getOffset();
            OffsetDateTime picked = OffsetDateTime.of(
                    year, month + 1, day, hour, minute, 0, 0, offset);

            selectedDateTime = picked.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            String display = String.format("%04d-%02d-%02d %02d:%02d",
                    year, month + 1, day, hour, minute);
            etDatetime.setText(display);

        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
    }

    private void onSubmit() {
        clearErrors();

        String title       = text(etTitle);
        String subject     = text(etSubject);
        String number      = text(etNumber);
        String description = text(etDescription);
        String building    = text(etBuilding);
        String room        = text(etRoom);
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

        ValidationResult r4 = validator.validateBuilding(building);
        if (!r4.isValid()) { tilBuilding.setError(r4.getErrorMessage()); etBuilding.setError(r4.getErrorMessage()); hasError = true; }

        ValidationResult r5 = validator.validateDateTime(selectedDateTime);
        if (!r5.isValid()) { tilDatetime.setError(r5.getErrorMessage()); etDatetime.setError(r5.getErrorMessage()); hasError = true; }

        int capacityValue = 0;
        if (capacityStr.isEmpty()) {
            tilCapacity.setError("Capacity must not be empty"); etCapacity.setError("Capacity must not be empty");
            hasError = true;
        } else {
            try {
                double parsedCapacity = Double.parseDouble(capacityStr);
                capacityValue = (int) parsedCapacity;
                ValidationResult r6 = validator.validateCapacity(parsedCapacity);
                if (!r6.isValid()) { tilCapacity.setError(r6.getErrorMessage()); etCapacity.setError(r6.getErrorMessage()); hasError = true; }

            } catch (NumberFormatException e) {
                tilCapacity.setError("Please enter a valid number"); etCapacity.setError("Please enter a valid number");
                hasError = true;
            }
        }

        if (hasError) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String uid = currentUser != null ? currentUser.getUid() : "";

        // combine building + room into the stored location name
        String locationName = room.isEmpty() ? building : building + ", " + room;

        // geocode the building name on a background thread, then save
        int finalCapacityValue = capacityValue;
        Executors.newSingleThreadExecutor().execute(() -> {
            LatLng coords = GeocodingHelper.geocode(getApplicationContext(), building);
            double lat = coords != null ? coords.latitude  : 0.0;
            double lng = coords != null ? coords.longitude : 0.0;

            if (coords == null) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Could not find \"" + building + "\" on the map. The tutorial will be saved without a map pin.",
                        Toast.LENGTH_LONG).show());
            }

            Tutorial tutorial = new Tutorial.Builder()
                    .classSubjectCode(subject)
                    .classNumericCode(number)
                    .title(title)
                    .description(description)
                    .dateTime(selectedDateTime)
                    .createdBy(uid)
                    .locationName(locationName)
                    .latitude(lat)
                    .longitude(lng)
                    .maxCapacity(finalCapacityValue)
                    .build();

            repository.saveTutorial(tutorial, (error, ref) -> runOnUiThread(() -> {
                if (error == null) {
                    Toast.makeText(this, "Tutorial created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CreateTutorialActivity.this, TutorDashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
            }));
        });
    }

    /** Test-only hook to inject a datetime value without going through the picker UI. */
    public void setSelectedDateTimeForTesting(String iso) {
        selectedDateTime = iso;
    }

    private void clearErrors() {
        tilTitle.setError(null);
        tilSubject.setError(null);
        tilNumber.setError(null);
        tilDescription.setError(null);
        tilBuilding.setError(null);
        tilRoom.setError(null);
        tilDatetime.setError(null);
        tilCapacity.setError(null);
    }

    private static String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}