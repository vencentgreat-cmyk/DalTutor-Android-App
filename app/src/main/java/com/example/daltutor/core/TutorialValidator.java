package com.example.daltutor.core;
    
import java.time.OffsetDateTime;

/**
 * Business logic for tutorial registration.
 */
public class TutorialValidator {
    /**
     * Checks if a tutorial has reached its capacity.
     * @param current The number of students currently registered.
     * @param capacity The maximum allowed students.
     * @return true if the tutorial is full, false otherwise.
     */
    public static boolean isFull(int current, int capacity) {
        // Must be >= to satisfy the test case where 10/10 is full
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
        return null;
    }

    public ValidationResult validateTutorialId(Object o) {
        return null;
    }

    public ValidationResult validateUserRole(String student) {
        return null;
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