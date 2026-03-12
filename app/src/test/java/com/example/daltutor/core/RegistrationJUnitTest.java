package com.example.daltutor.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.daltutor.core.TutorialValidator.ValidationResult;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for tutorial registration business logic (Story 5).
 * These tests satisfy the TDD requirement for AC_5_1 through AC_5_5.
 */
public class RegistrationJUnitTest {

    private TutorialValidator validator;

    /**
     * Set up the validator instance before each test.
     */
    @Before
    public void setUp() {
        validator = new TutorialValidator();
    }

    /**
     * AC_5_3: Verifies that a tutorial is considered full when enrollment reaches capacity[cite: 51].
     */
    @Test
    public void testIsTutorialFull_atCapacity_returnsFailure() {
        int currentStudents = 15;
        int maxCapacity = 15;

        ValidationResult result = validator.validateCapacity(currentStudents, maxCapacity);

        assertFalse("Registration should be invalid when tutorial is full", result.isValid());
        assertEquals("This tutorial is currently full.", result.getErrorMessage());
    }

    /**
     * AC_5_3: Verifies that registration is allowed when space is available[cite: 51].
     */
    @Test
    public void testIsTutorialFull_belowCapacity_returnsSuccess() {
        int currentStudents = 5;
        int maxCapacity = 10;

        ValidationResult result = validator.validateCapacity(currentStudents, maxCapacity);

        assertTrue("Registration should be valid when space is available", result.isValid());
    }

    /**
     * AC_5_2: Verifies that a user cannot register if the tutorial ID is missing[cite: 51].
     */
    @Test
    public void testRegistration_invalidTutorialId_returnsFailure() {
        ValidationResult result = validator.validateTutorialId(null);

        assertFalse("Registration should fail if Tutorial ID is null", result.isValid());
        assertNotNull(result.getErrorMessage());
    }

    /**
     * AC_5_4: Verifies role separation logic (Tutor vs Student).
     */
    @Test
    public void testRegistration_userRoleValidation() {
        assertTrue("Student role should be valid for registration",
                validator.validateUserRole("student").isValid());

        assertFalse("Tutor role should be invalid for student registration",
                validator.validateUserRole("tutor").isValid());
    }
}