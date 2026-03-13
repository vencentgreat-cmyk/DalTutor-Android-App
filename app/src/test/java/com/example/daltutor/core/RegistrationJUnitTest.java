package com.example.daltutor.core;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import org.junit.Test;

/**
 * Unit tests for tutorial registration business logic.
 * This satisfies the requirement for unit-level testing (JUnit) before
 * implementation code is written.
 */
public class RegistrationJUnitTest {

    /**
     * Verifies that a tutorial is considered full when current enrollment
     * meets or exceeds capacity (AC3).
     */
    @Test
    public void testIsTutorialFull() {
        // AC3: If current students >= capacity, it should be full
        int currentStudents = 10;
        int capacity = 10;

        assertTrue("Tutorial should be full when current equals capacity",
                TutorialValidator.isFull(currentStudents, capacity));
    }

    /**
     * Verifies that a tutorial is not full when enrollment is below capacity.
     * This ensures the logic doesn't prematurely block registrations.
     */
    @Test
    public void testIsTutorialNotFull() {
        int currentStudents = 5;
        int capacity = 10;

        assertFalse("Tutorial should not be full when below capacity",
                TutorialValidator.isFull(currentStudents, capacity));
    }
}