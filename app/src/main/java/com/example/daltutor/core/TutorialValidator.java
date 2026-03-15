package com.example.daltutor.core;

import java.time.OffsetDateTime;

public class TutorialValidator {
    /**
     * Checks if a tutorial has reached its capacity.
     * @param current The number of students currently registered.
     * @param capacity The maximum allowed students.
     * @return true if the tutorial is full, false otherwise.
     */
    public static boolean isFull(int current, int capacity) {
        return current >= capacity;
    }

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

    public static final class ValidationResult {
        private final boolean valid;
        private final String  errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid        = valid;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult failure(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}