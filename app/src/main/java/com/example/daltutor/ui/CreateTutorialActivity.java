package com.example.daltutor.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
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
import java.util.concurrent.ExecutorService;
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
    private TextInputLayout   tilPrice;
    private TextInputEditText etTitle;
    private TextInputEditText etSubject;
    private TextInputEditText etNumber;
    private TextInputEditText etDescription;
    private TextInputEditText etBuilding;
    private TextInputEditText etRoom;
    private TextInputEditText etDatetime;
    private TextInputEditText etCapacity;
    private TextInputEditText etPrice;
    private MaterialButton    btnCreate;

    private TutorialValidator          validator;
    private FirebaseTutorialRepository repository;
    private ExecutorService            executor;

    /** Holds the picker-selected date/time as an ISO-8601 string. */
    private String selectedDateTime = "";

    /**
     * Bundles the validated form values needed to build and save a Tutorial.
     */
    private static class TutorialFormData {
        final String title;
        final String subject;
        final String number;
        final String description;
        final String building;
        final String locationName;
        final String uid;
        final int    capacity;
        final double price;

        private TutorialFormData(Builder builder) {
            this.title        = builder.title;
            this.subject      = builder.subject;
            this.number       = builder.number;
            this.description  = builder.description;
            this.building     = builder.building;
            this.locationName = builder.locationName;
            this.uid          = builder.uid;
            this.capacity     = builder.capacity;
            this.price        = builder.price;
        }

        static class Builder {
            private String title;
            private String subject;
            private String number;
            private String description;
            private String building;
            private String locationName;
            private String uid;
            private int    capacity;
            private double price;

            Builder title(String val)        { title        = val; return this; }
            Builder subject(String val)      { subject      = val; return this; }
            Builder number(String val)       { number       = val; return this; }
            Builder description(String val)  { description  = val; return this; }
            Builder building(String val)     { building     = val; return this; }
            Builder locationName(String val) { locationName = val; return this; }
            Builder uid(String val)          { uid          = val; return this; }
            Builder capacity(int val)        { capacity     = val; return this; }
            Builder price(double val)        { price        = val; return this; }

            TutorialFormData build() { return new TutorialFormData(this); }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_tutorial);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(CreateTutorialActivity.this, TutorDashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        bindViews();
        validator  = new TutorialValidator();
        repository = new FirebaseTutorialRepository();
        executor   = Executors.newSingleThreadExecutor();

        etDatetime.setFocusable(false);
        etDatetime.setOnClickListener(v -> openDatePicker());
        tilDatetime.setEndIconOnClickListener(v -> openDatePicker());

        btnCreate.setOnClickListener(v -> onSubmit());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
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
        tilPrice       = findViewById(R.id.til_tutorial_price);

        etTitle        = findViewById(R.id.et_tutorial_title);
        etSubject      = findViewById(R.id.et_class_subject);
        etNumber       = findViewById(R.id.et_class_number);
        etDescription  = findViewById(R.id.et_tutorial_description);
        etBuilding     = findViewById(R.id.et_tutorial_building);
        etRoom         = findViewById(R.id.et_tutorial_room);
        etDatetime     = findViewById(R.id.et_tutorial_datetime);
        etCapacity     = findViewById(R.id.et_tutorial_capacity);
        etPrice        = findViewById(R.id.et_tutorial_price);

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
        new TimePickerDialog(this, (view, hour, minute) ->
                onTimePicked(year, month, day, hour, minute),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
    }

    /**
     * Stores the picked date/time as an ISO-8601 string and updates the display field.
     *
     * @param year   the selected year
     * @param month  the selected month (0-based, as provided by the picker)
     * @param day    the selected day of the month
     * @param hour   the selected hour (24-hour)
     * @param minute the selected minute
     */
    private void onTimePicked(int year, int month, int day, int hour, int minute) {
        ZoneOffset offset = OffsetDateTime.now().getOffset();
        OffsetDateTime picked = OffsetDateTime.of(
                year, month + 1, day, hour, minute, 0, 0, offset);

        selectedDateTime = picked.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        String display = String.format("%04d-%02d-%02d %02d:%02d",
                year, month + 1, day, hour, minute);
        etDatetime.setText(display);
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
        String priceStr    = text(etPrice);

        int[]    capacityHolder = { 0 };
        double[] priceHolder    = { 0.0 };

        boolean hasError = validateFields(title, subject, number, description, building);
        if (parseCapacity(capacityStr, capacityHolder)) hasError = true;
        if (parsePrice(priceStr, priceHolder))          hasError = true;

        if (hasError) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String uid = currentUser != null ? currentUser.getUid() : "";

        String locationName = room.isEmpty() ? building : building + ", " + room;

        TutorialFormData formData = new TutorialFormData.Builder()
                .title(title)
                .subject(subject)
                .number(number)
                .description(description)
                .building(building)
                .locationName(locationName)
                .uid(uid)
                .capacity(capacityHolder[0])
                .price(priceHolder[0])
                .build();

        executor.execute(() -> buildAndSaveTutorial(formData));
    }

    /**
     * Runs validators for the core text fields and sets inline errors on failure.
     *
     * @param title       the tutorial title
     * @param subject     the class subject code
     * @param number      the class numeric code
     * @param description the tutorial description
     * @param building    the building name
     * @return true if any field failed validation, false if all fields are valid
     */
    private boolean validateFields(String title, String subject, String number,
                                   String description, String building) {
        boolean hasError = false;

        ValidationResult r1 = validator.validateTitle(title);
        if (!r1.isValid()) { tilTitle.setError(r1.getErrorMessage()); etTitle.setError(r1.getErrorMessage()); hasError = true; }

        ValidationResult r2 = validator.validateClass(subject, number);
        if (!r2.isValid()) { applyClassError(r2.getErrorMessage()); hasError = true; }

        ValidationResult r3 = validator.validateDescription(description);
        if (!r3.isValid()) { tilDescription.setError(r3.getErrorMessage()); etDescription.setError(r3.getErrorMessage()); hasError = true; }

        ValidationResult r4 = validator.validateBuilding(building);
        if (!r4.isValid()) { tilBuilding.setError(r4.getErrorMessage()); etBuilding.setError(r4.getErrorMessage()); hasError = true; }

        ValidationResult r5 = validator.validateDateTime(selectedDateTime);
        if (!r5.isValid()) { tilDatetime.setError(r5.getErrorMessage()); etDatetime.setError(r5.getErrorMessage()); hasError = true; }

        return hasError;
    }

    /**
     * Routes a class validation error to the subject or number field based on
     * the error message content.
     *
     * @param msg the error message returned by the class validator
     */
    private void applyClassError(String msg) {
        if (msg.contains("letters")) { tilSubject.setError(msg); etSubject.setError(msg); }
        else                         { tilNumber.setError(msg);  etNumber.setError(msg); }
    }

    /**
     * Parses and validates the raw capacity string, writing the result into
     * the first element of capacityHolder on success.
     *
     * @param capacityStr    the raw string from the capacity input field
     * @param capacityHolder single-element array used to return the parsed capacity value
     * @return true if validation or parsing failed, false if the value is valid
     */
    private boolean parseCapacity(String capacityStr, int[] capacityHolder) {
        if (capacityStr.isEmpty()) {
            tilCapacity.setError("Capacity must not be empty"); etCapacity.setError("Capacity must not be empty");
            return true;
        }
        try {
            double parsedCapacity = Double.parseDouble(capacityStr);
            capacityHolder[0] = (int) parsedCapacity;
            ValidationResult r = validator.validateCapacity(parsedCapacity);
            if (!r.isValid()) { tilCapacity.setError(r.getErrorMessage()); etCapacity.setError(r.getErrorMessage()); return true; }
        } catch (NumberFormatException e) {
            tilCapacity.setError("Please enter a valid number"); etCapacity.setError("Please enter a valid number");
            return true;
        }
        return false;
    }

    /**
     * Parses and validates the raw price string, writing the result into the
     * first element of priceHolder on success. Empty or zero are both treated as free.
     *
     * @param priceStr    the raw string from the price input field
     * @param priceHolder single-element array used to return the parsed price value
     * @return true if validation or parsing failed, false if the value is valid
     */
    private boolean parsePrice(String priceStr, double[] priceHolder) {
        if (priceStr.isEmpty()) {
            priceHolder[0] = 0.0;
            return false;
        }
        try {
            double parsedPrice = Double.parseDouble(priceStr);
            ValidationResult r = validator.validatePrice(parsedPrice);
            if (!r.isValid()) { tilPrice.setError(r.getErrorMessage()); etPrice.setError(r.getErrorMessage()); return true; }
            priceHolder[0] = parsedPrice;
        } catch (NumberFormatException e) {
            tilPrice.setError("Please enter a valid price"); etPrice.setError("Please enter a valid price");
            return true;
        }
        return false;
    }

    /**
     * Geocodes the building name, builds the Tutorial object, and persists it via
     * the repository. Intended to run on the class-level executor thread.
     *
     * @param formData the validated form values needed to construct the tutorial
     */
    private void buildAndSaveTutorial(TutorialFormData formData) {
        LatLng coords = GeocodingHelper.geocode(getApplicationContext(), formData.building);
        double lat = coords != null ? coords.latitude  : 0.0;
        double lng = coords != null ? coords.longitude : 0.0;

        if (coords == null) {
            runOnUiThread(() -> Toast.makeText(this,
                    "Could not find \"" + formData.building + "\" on the map. The tutorial will be saved without a map pin.",
                    Toast.LENGTH_LONG).show());
        }

        Tutorial tutorial = new Tutorial.Builder()
                .classSubjectCode(formData.subject)
                .classNumericCode(formData.number)
                .title(formData.title)
                .description(formData.description)
                .dateTime(selectedDateTime)
                .createdBy(formData.uid)
                .locationName(formData.locationName)
                .latitude(lat)
                .longitude(lng)
                .maxCapacity(formData.capacity)
                .price(formData.price)
                .build();

        repository.saveTutorial(tutorial,
                (error, ref) -> runOnUiThread(() -> handleSaveResult(error)));
    }

    /**
     * Handles the Firebase save callback on the UI thread, showing a success toast
     * and navigating to the tutor dashboard, or displaying the error message on failure.
     *
     * @param error the database error if the save failed, or null on success
     */
    private void handleSaveResult(com.google.firebase.database.DatabaseError error) {
        if (error == null) {
            Toast.makeText(this, "Tutorial created successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(CreateTutorialActivity.this, TutorDashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
        }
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
        tilPrice.setError(null);
    }

    private static String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}