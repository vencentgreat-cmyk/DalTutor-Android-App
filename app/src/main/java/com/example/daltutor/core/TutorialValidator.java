package com.example.daltutor.core;

import java.time.OffsetDateTime;
import java.util.regex.Pattern;

/**
 * Validates fields for creating a tutorial session.
 */
public class TutorialValidator {

    private static final Pattern SUBJECT_CODE_PATTERN = Pattern.compile("^[A-Z]{4}$");
    private static final Pattern NUMERIC_CODE_PATTERN  = Pattern.compile("^\\d{4}$");

    /**
     * Returns true if the tutorial is at or over capacity.
     *
     * @param current  current number of registered students
     * @param capacity maximum number of allowed students
     * @return true if full, false otherwise
     */
    public static boolean isFull(int current, int capacity) {
        return current >= capacity;
    }

    /**
     * Validates that the title is not empty.
     *
     * @param title the tutorial title
     * @return a passing result, or a failure if the title is blank
     */
    public ValidationResult validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return ValidationResult.failure("Title must not be empty.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates that the class subject and numeric codes follow the correct format (e.g. CSCI 2110).
     *
     * @param subjectCode the 4-letter subject prefix, e.g. "CSCI"
     * @param numericCode the 4-digit course number, e.g. "2110"
     * @return a passing result, or a failure describing which part of the format is wrong
     */
    public ValidationResult validateClass(String subjectCode, String numericCode) {
        if (subjectCode == null || subjectCode.trim().isEmpty() ||
                numericCode == null || numericCode.trim().isEmpty()) {
            return ValidationResult.failure("Class field must not be empty.");
        }
        if (!SUBJECT_CODE_PATTERN.matcher(subjectCode.trim()).matches()) {
            return ValidationResult.failure(
                    "Subject code must be exactly 4 uppercase letters (e.g. CSCI).");
        }
        if (!NUMERIC_CODE_PATTERN.matcher(numericCode.trim()).matches()) {
            return ValidationResult.failure(
                    "Numeric code must be exactly 4 digits (e.g. 2110).");
        }
        return ValidationResult.success();
    }

    /**
     * Validates that the description is not empty.
     *
     * @param description the tutorial description
     * @return a passing result, or a failure if the description is blank
     */
    public ValidationResult validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return ValidationResult.failure("Description must not be empty.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates that the location is not empty.
     *
     * @param locationName the name of the tutorial venue
     * @return a passing result, or a failure if the location is blank
     */
    public ValidationResult validateLocation(String locationName) {
        if (locationName == null || locationName.trim().isEmpty()) {
            return ValidationResult.failure("Location must not be empty.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates the building name used for geocoding.
     * Must be non-empty and at least 3 characters so the geocoder has something meaningful to work with.
     *
     * @param building the building name, e.g. "Goldberg Computer Science Building"
     * @return a passing result, or a failure if the building name is blank or too short
     */
    public ValidationResult validateBuilding(String building) {
        if (building == null || building.trim().isEmpty()) {
            return ValidationResult.failure("Building must not be empty.");
        }
        if (building.trim().length() < 3) {
            return ValidationResult.failure("Please enter a more specific building name.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates that the date/time is a valid ISO-8601 string and is in the future relative to {@code now}.
     *
     * @param dateTimeIso the date and time as an ISO-8601 string, e.g. "2026-03-15T14:00:00-07:00"
     * @param now         the current time to compare against
     * @return a passing result, or a failure if the value is empty, unparseable, or not in the future
     */
    public ValidationResult validateDateTime(String dateTimeIso, OffsetDateTime now) {
        if (dateTimeIso == null || dateTimeIso.trim().isEmpty()) {
            return ValidationResult.failure("Date and time must not be empty.");
        }
        OffsetDateTime parsed;
        try {
            parsed = OffsetDateTime.parse(dateTimeIso.trim());
        } catch (Exception e) {
            return ValidationResult.failure("Date and time format is invalid.");
        }
        if (!parsed.isAfter(now)) {
            return ValidationResult.failure("Date and time must be in the future.");
        }
        return ValidationResult.success();
    }

    /**
     * Validates the date/time against the current system time.
     *
     * @param dateTimeIso the date and time as an ISO-8601 string
     * @return a passing result, or a failure if the value is empty, unparseable, or not in the future
     */
    public ValidationResult validateDateTime(String dateTimeIso) {
        return validateDateTime(dateTimeIso, OffsetDateTime.now());
    }

    /**
     * Validates that capacity is a numerical value
     *
     * @param capacity the capacity as a Number
     * @return a passing result, or a failure is the capacity was null or not a whole number
     */
    public ValidationResult validateCapacity(Number capacity) {
        if (capacity == null) {
            return ValidationResult.failure("Capacity must not be null");
        }

        double value = capacity.doubleValue();

        if (value != Math.floor(value) || Double.isInfinite(value)) {
            return ValidationResult.failure("Capacity must be a whole number");
        }

        return ValidationResult.success();
    }

    public ValidationResult validateCapacity(int currentStudents, int maxCapacity) {
        if (currentStudents >= maxCapacity) {
            return ValidationResult.failure("Tutorial is at full capacity.");
        }
        return ValidationResult.success();
    }

    public ValidationResult validateTutorialId(Object tutorialId) {
        if (tutorialId == null) {
            return ValidationResult.failure("Tutorial ID cannot be null.");
        }
        if (tutorialId instanceof String && ((String) tutorialId).trim().isEmpty()) {
            return ValidationResult.failure("Tutorial ID cannot be empty.");
        }
        return ValidationResult.success();
    }

    public ValidationResult validateUserRole(String role) {
        if ("student".equalsIgnoreCase(role)) {
            return ValidationResult.success();
        }
        return ValidationResult.failure("Only students can register for a tutorial.");
    }

    /**
     * Holds the result of a validation check.
     */
    public static final class ValidationResult {
        private final boolean valid;
        private final String  errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid        = valid;
            this.errorMessage = errorMessage;
        }

        /** Returns a passing result. */
        public static ValidationResult success()               { return new ValidationResult(true,  null); }

        /** Returns a failing result with the given error message. */
        public static ValidationResult failure(String message) { return new ValidationResult(false, message); }

        /** Returns true if validation passed. */
        public boolean isValid()         { return valid; }

        /** Returns the error message, or null if validation passed. */
        public String  getErrorMessage() { return errorMessage; }
    }
}