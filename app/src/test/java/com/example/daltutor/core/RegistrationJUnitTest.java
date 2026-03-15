package com.example.daltutor.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.daltutor.core.TutorialValidator.ValidationResult;
import org.junit.Before;
import org.junit.Ignore; // Added import
import org.junit.Test;

/**
 * Unit tests for tutorial registration business logic (Story 5).
 */
public class RegistrationJUnitTest {

    private TutorialValidator validator;

    @Before
    public void setUp() {
        validator = new TutorialValidator();
    }

    // @Ignore("Red Phase: Implementation pending")
    @Test
    public void testIsTutorialFull_atCapacity_returnsFailure() {
        int currentStudents = 15;
        int maxCapacity = 15;
        ValidationResult result = validator.validateCapacity(currentStudents, maxCapacity);
        assertFalse(result.isValid());
    }

    // @Ignore("Red Phase: Implementation pending")
    @Test
    public void testIsTutorialFull_belowCapacity_returnsSuccess() {
        int currentStudents = 5;
        int maxCapacity = 10;
        ValidationResult result = validator.validateCapacity(currentStudents, maxCapacity);
        assertTrue(result.isValid());
    }

    // @Ignore("Red Phase: Implementation pending")
    @Test
    public void testRegistration_invalidTutorialId_returnsFailure() {
        ValidationResult result = validator.validateTutorialId(null);
        assertFalse(result.isValid());
    }

    // @Ignore("Red Phase: Implementation pending")
    @Test
    public void testRegistration_userRoleValidation() {
        assertTrue(validator.validateUserRole("student").isValid());
        assertFalse(validator.validateUserRole("tutor").isValid());
    }
}