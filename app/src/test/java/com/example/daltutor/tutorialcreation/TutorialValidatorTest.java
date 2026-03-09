package com.example.daltutor.tutorialcreation;

import com.example.daltutor.core.TutorialValidator;
import com.example.daltutor.core.TutorialValidator.ValidationResult;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TutorialValidatorTest {

    private TutorialValidator validator;

    // A fixed now used so date tests are deterministic.
    private static final OffsetDateTime NOW =
            OffsetDateTime.of(2026, 3, 9, 20, 0, 0, 0, ZoneOffset.ofHours(-4));

    private static final OffsetDateTime FUTURE = NOW.plusDays(7);
    private static final OffsetDateTime PAST   = NOW.minusDays(1);

    @Before
    public void setUp() {
        validator = new TutorialValidator();
    }

    @Test
    @Ignore("Implementation pending")
    public void title_valid_returnsSuccess() {
        ValidationResult result = validator.validateTitle("Intro to Linked Lists");
        assertTrue(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void title_null_returnsFailure() {
        ValidationResult result = validator.validateTitle(null);
        assertFalse(result.isValid());
        assertNotNull(result.getErrorMessage());
    }

    @Test
    @Ignore("Implementation pending")
    public void title_empty_returnsFailure() {
        ValidationResult result = validator.validateTitle("");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void title_whitespaceOnly_returnsFailure() {
        ValidationResult result = validator.validateTitle("   ");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_validSubjectAndNumeric_returnsSuccess() {
        ValidationResult result = validator.validateClass("CSCI", "2110");
        assertTrue(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_nullSubject_returnsFailure() {
        ValidationResult result = validator.validateClass(null, "2110");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_emptySubject_returnsFailure() {
        ValidationResult result = validator.validateClass("", "2110");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_nullNumeric_returnsFailure() {
        ValidationResult result = validator.validateClass("CSCI", null);
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_emptyNumeric_returnsFailure() {
        ValidationResult result = validator.validateClass("CSCI", "");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_subjectTooShort_returnsFailure() {
        ValidationResult result = validator.validateClass("CS", "2110");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_subjectTooLong_returnsFailure() {
        ValidationResult result = validator.validateClass("CSCIX", "2110");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_subjectLowercase_returnsFailure() {
        ValidationResult result = validator.validateClass("csci", "2110");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_numericNotFourDigits_returnsFailure() {
        ValidationResult result = validator.validateClass("CSCI", "211");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_numericContainsLetters_returnsFailure() {
        ValidationResult result = validator.validateClass("CSCI", "21AB");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void class_subjectContainsDigits_returnsFailure() {
        ValidationResult result = validator.validateClass("CS1I", "2110");
        assertFalse(result.isValid());
    }


    @Test
    public void description_valid_returnsSuccess() {
        ValidationResult result = validator.validateDescription("A starter walkthrough");
        assertTrue(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void description_whitespaceOnly_returnsFailure() {
        ValidationResult result = validator.validateDescription("   ");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void location_valid_returnsSuccess() {
        ValidationResult result = validator.validateLocation("Goldberg");
        assertTrue(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void location_whitespaceOnly_returnsFailure() {
        ValidationResult result = validator.validateLocation("   ");
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void dateTime_validFutureDate_returnsSuccess() {
        ValidationResult result = validator.validateDateTime(
                FUTURE.toString(), NOW);
        assertTrue(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void dateTime_invalidFormat_returnsFailure() {
        ValidationResult result = validator.validateDateTime("notadate", NOW);
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void dateTime_pastDate_returnsFailure() {
        ValidationResult result = validator.validateDateTime(PAST.toString(), NOW);
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void dateTime_exactlyNow_returnsFailure() {
        // Must be strictly after now, not equal
        ValidationResult result = validator.validateDateTime(NOW.toString(), NOW);
        assertFalse(result.isValid());
    }

    @Test
    @Ignore("Implementation pending")
    public void dateTime_errorMessageIncludesFuture() {
        ValidationResult result = validator.validateDateTime(PAST.toString(), NOW);
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().toLowerCase().contains("future"));
    }
}