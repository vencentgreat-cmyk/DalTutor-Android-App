package com.example.daltutor.core;

import java.time.OffsetDateTime;

public class TutorialValidator {
    // TODO

    public ValidationResult validateTitle(String title) {
        return ValidationResult.success();
    }

    public ValidationResult validateClass(String subjectCode, String numericCode) {
        return ValidationResult.success();
    }

    public ValidationResult validateDescription(String description) {
        return ValidationResult.success();
    }

    public ValidationResult validateLocation(String locationName) {
        return ValidationResult.success();
    }

    public ValidationResult validateDateTime(String dateTimeIso, OffsetDateTime now) {
        return ValidationResult.success();
    }

    public ValidationResult validateDateTime(String dateTimeIso) {
        return ValidationResult.success();
    }

    // simple custom object for ValidationResult
    public static final class ValidationResult {
        private final boolean valid;
        private final String  errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid        = valid;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult success()               { return new ValidationResult(true,  null); }
        public static ValidationResult failure(String message) { return new ValidationResult(false, message); }

        public boolean isValid()         { return valid; }
        public String  getErrorMessage() { return errorMessage; }
    }
}