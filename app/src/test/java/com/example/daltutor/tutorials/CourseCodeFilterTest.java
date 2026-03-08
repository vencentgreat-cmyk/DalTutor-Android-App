package com.example.daltutor.tutorials;

import static org.junit.Assert.*;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.core.TutorialSearchFilter;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class CourseCodeFilterTest {

    private TutorialSearchFilter filter;
    private List<Tutorial> allTutorials;

    @Before
    public void setUp() {
        filter = new TutorialSearchFilter();

        allTutorials = Arrays.asList(
                makeTutorial("t1", "CSCI", "2110", "Intro to Linked Lists"),
                makeTutorial("t2", "CSCI", "3120", "Memory Management"),
                makeTutorial("t3", "CSCI", "3120", "Memory Management II"),   // second CSCI 3120 tutor
                makeTutorial("t4", "MATH", "1010", "Calculus I"),
                makeTutorial("t5", "PHYS", "1010", "Intro Physics"),
                makeTutorial("t6", "CSCI", "2110", "Linked Lists Advanced") // second CSCI 2110 tutor
        );
    }

    private Tutorial makeTutorial(String id, String subject, String numeric, String title) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode(subject);
        t.setClassNumericCode(numeric);
        t.setTitle(title);
        t.setDescription("Description for " + title);
        t.setDateTime("2026-03-15T14:00:00-07:00");
        t.setLatitude(44.637);
        t.setLongitude(-63.587);
        return t;
    }

    // AC2: Combined input "CSCI2110" (no space) returns same results as two-argument call ("CSCI", "2110")
    @Test
    public void filterByCourseCode_combinedNoSpace_matchesTwoArgResult() {
        List<Tutorial> combined = filter.filterByCourseCode(allTutorials, "CSCI2110");
        List<Tutorial> twoArg  = filter.filterByCourseCode(allTutorials, "CSCI", "2110");

        assertEquals("Combined and two-arg must return same count", twoArg.size(), combined.size());
        for (Tutorial t : combined) {
            assertEquals("CSCI", t.getClassSubjectCode());
            assertEquals("2110", t.getClassNumericCode());
        }
    }

    // AC2: Combined input "CSCI 3120" (with space) returns same results as two-argument call ("CSCI", "3120")
    @Test
    public void filterByCourseCode_combinedWithSpace_matchesTwoArgResult() {
        List<Tutorial> combined = filter.filterByCourseCode(allTutorials, "CSCI 3120");
        List<Tutorial> twoArg  = filter.filterByCourseCode(allTutorials, "CSCI", "3120");

        assertEquals(twoArg.size(), combined.size());
        assertEquals(2, combined.size()); // t2 and t3
    }

    // AC2: Numeric-only input "2110" returns the same results as two-argument call ("", "2110")
    @Test
    public void filterByCourseCode_numericOnly_matchesTwoArgResult() {
        List<Tutorial> numericOnly = filter.filterByCourseCode(allTutorials, "2110");
        List<Tutorial> twoArg     = filter.filterByCourseCode(allTutorials, "", "2110");

        assertEquals("Numeric-only and two-arg must return same count",
                twoArg.size(), numericOnly.size());
        assertEquals(2, numericOnly.size()); // t1 and t6
        for (Tutorial t : numericOnly) {
            assertEquals("2110", t.getClassNumericCode());
        }
    }

    // AC2: Same numeric code shared across subjects returns all matches when queried by numeric only (e.g. "1010" → MATH + PHYS)
    @Test
    public void filterByCourseCode_numericOnly_matchesAcrossSubjects() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "1010");

        assertEquals("'1010' should match MATH 1010 and PHYS 1010", 2, result.size());
        boolean hasMath = result.stream().anyMatch(t -> t.getClassSubjectCode().equals("MATH"));
        boolean hasPhys = result.stream().anyMatch(t -> t.getClassSubjectCode().equals("PHYS"));
        assertTrue(hasMath);
        assertTrue(hasPhys);
    }

    // AC2: Subject-only input "CSCI" returns all CSCI tutorials
    @Test
    public void filterByCourseCode_subjectOnly_returnsAllForSubject() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "CSCI");

        assertEquals("Should return all 4 CSCI tutorials", 4, result.size());
        for (Tutorial t : result) {
            assertEquals("CSCI", t.getClassSubjectCode());
        }
    }

    // AC2: Combined input is case-insensitive ("csci2110" == "CSCI2110")
    @Test
    public void filterByCourseCode_combinedInput_caseInsensitive() {
        List<Tutorial> lower = filter.filterByCourseCode(allTutorials, "csci2110");
        List<Tutorial> upper = filter.filterByCourseCode(allTutorials, "CSCI2110");
        List<Tutorial> mixed = filter.filterByCourseCode(allTutorials, "CsCi2110");

        assertEquals(upper.size(), lower.size());
        assertEquals(upper.size(), mixed.size());
        assertEquals(2, upper.size());
    }

    // AC2: Combined input with leading/trailing whitespace is trimmed
    @Test
    public void filterByCourseCode_combinedInput_trimsWhitespace() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "  CSCI 2110  ");

        assertEquals(2, result.size());
    }

    // AC2: Unrecognised subject returns empty list
    @Test
    public void filterByCourseCode_unknownSubject_returnsEmpty() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "ENGL");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // AC2: Unrecognised numeric code returns empty list
    @Test
    public void filterByCourseCode_unknownNumeric_returnsEmpty() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "9999");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // AC2: Null query string returns empty list without throwing
    @Test
    public void filterByCourseCode_nullQuery_returnsEmpty() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, (String) null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // Two-argument overload: explicit (subjectCode, numericCode) API

    // AC2: Subject-only (two-arg) returns all tutorials for that subject
    @Test
    public void filterByCourseCode_twoArg_subjectOnly_returnsAllForSubject() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "CSCI", "");

        assertEquals(4, result.size());
        for (Tutorial t : result) assertEquals("CSCI", t.getClassSubjectCode());
    }

    // AC2: Subject + numeric (two-arg) returns exact course tutorials
    @Test
    public void filterByCourseCode_twoArg_subjectAndNumeric_returnsExactCourse() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "CSCI", "3120");

        assertEquals(2, result.size());
        for (Tutorial t : result) {
            assertEquals("CSCI", t.getClassSubjectCode());
            assertEquals("3120", t.getClassNumericCode());
        }
    }

    // AC2: Both arguments empty → returns entire list (no filter applied)
    @Test
    public void filterByCourseCode_twoArg_bothEmpty_returnsAll() {
        List<Tutorial> result = filter.filterByCourseCode(allTutorials, "", "");

        assertEquals(allTutorials.size(), result.size());
    }

    // AC2: Two-arg call does not mutate the source list
    @Test
    public void filterByCourseCode_twoArg_doesNotMutateSource() {
        int originalSize = allTutorials.size();
        filter.filterByCourseCode(allTutorials, "CSCI", "2110");

        assertEquals(originalSize, allTutorials.size());
    }

    // AC2: Single-string overload does not mutate the source list
    @Test
    public void filterByCourseCode_singleArg_doesNotMutateSource() {
        int originalSize = allTutorials.size();
        filter.filterByCourseCode(allTutorials, "CSCI2110");

        assertEquals(originalSize, allTutorials.size());
    }
}