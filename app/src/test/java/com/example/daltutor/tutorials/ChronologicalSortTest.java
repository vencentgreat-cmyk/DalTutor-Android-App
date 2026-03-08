package com.example.daltutor.tutorials;

import static org.junit.Assert.*;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.core.TutorialSearchFilter;

import org.junit.Before;
import org.junit.Test;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Assumptions:
 *  - dateTime is an ISO-8601 string with timezone offset (matching Firebase schema).
 *  - Sorting is ascending (earliest tutorial first); descending can be a separate option.
 *  - Tutorials with the same dateTime keep a stable relative order.
 *  - Timezone offsets are compared correctly (not as raw strings).
 */
public class ChronologicalSortTest {

    private TutorialSearchFilter filter;

    @Before
    public void setUp() {
        filter = new TutorialSearchFilter();
    }

    private Tutorial makeTutorial(String id, String dateTime) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode("CSCI");
        t.setClassNumericCode("2110");
        t.setTitle("Tutorial " + id);
        t.setDescription("Description");
        t.setDateTime(dateTime);
        t.setLatitude(44.637);
        t.setLongitude(-63.587);
        return t;
    }

    // ------------------------------------------------------------------
    // AC4-T1: Unordered list is sorted earliest → latest
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_unorderedList_returnsSortedAscending() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t3", "2026-03-17T09:00:00-07:00"),
                makeTutorial("t1", "2026-03-15T14:00:00-07:00"),
                makeTutorial("t2", "2026-03-16T10:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals("t1", sorted.get(0).getId());  // earliest
        assertEquals("t2", sorted.get(1).getId());
        assertEquals("t3", sorted.get(2).getId());  // latest
    }

    // ------------------------------------------------------------------
    // AC4-T2: Already-sorted list remains in the same order
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_alreadySorted_orderUnchanged() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t1", "2026-03-15T08:00:00-07:00"),
                makeTutorial("t2", "2026-03-15T10:00:00-07:00"),
                makeTutorial("t3", "2026-03-15T12:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals("t1", sorted.get(0).getId());
        assertEquals("t2", sorted.get(1).getId());
        assertEquals("t3", sorted.get(2).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T3: Reverse-sorted list is fully reversed by sort
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_reverseSorted_fullyReordered() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t3", "2026-03-17T09:00:00-07:00"),
                makeTutorial("t2", "2026-03-16T10:00:00-07:00"),
                makeTutorial("t1", "2026-03-15T14:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals("t1", sorted.get(0).getId());
        assertEquals("t3", sorted.get(2).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T4: Tutorials on same date are ordered by time-of-day
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_sameDateDifferentTime_orderedByTime() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("afternoon", "2026-03-15T14:00:00-07:00"),
                makeTutorial("morning",   "2026-03-15T09:00:00-07:00"),
                makeTutorial("evening",   "2026-03-15T18:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals("morning",   sorted.get(0).getId());
        assertEquals("afternoon", sorted.get(1).getId());
        assertEquals("evening",   sorted.get(2).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T5: Different timezone offsets are compared by actual instant
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_differentTimezones_comparesByInstant() {
        // t_utc is 13:00 UTC; t_atlantic is 14:00 ADT (UTC-3) = 17:00 UTC → later
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t_atlantic", "2026-03-15T14:00:00-03:00"), // 17:00 UTC
                makeTutorial("t_utc",      "2026-03-15T13:00:00+00:00")  // 13:00 UTC
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals("t_utc",      sorted.get(0).getId());
        assertEquals("t_atlantic", sorted.get(1).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T6: Single-element list is returned without crash
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_singleElement_returnsSameElement() {
        List<Tutorial> tutorials = Collections.singletonList(
                makeTutorial("only", "2026-03-15T14:00:00-07:00"));

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals(1, sorted.size());
        assertEquals("only", sorted.get(0).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T7: Empty list returns empty list (no exception)
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_emptyList_returnsEmpty() {
        List<Tutorial> sorted = filter.sortByDateTime(Collections.emptyList());

        assertNotNull(sorted);
        assertTrue(sorted.isEmpty());
    }

    // ------------------------------------------------------------------
    // AC4-T8: Sort does not mutate the original list
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_doesNotMutateSource() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t2", "2026-03-16T10:00:00-07:00"),
                makeTutorial("t1", "2026-03-15T14:00:00-07:00")
        );

        filter.sortByDateTime(tutorials);

        // Original list must be unchanged
        assertEquals("t2", tutorials.get(0).getId());
        assertEquals("t1", tutorials.get(1).getId());
    }

    // ------------------------------------------------------------------
    // AC4-T9: Sorted result contains same number of elements as source
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_resultSizeMatchesSource() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t1", "2026-03-17T09:00:00-07:00"),
                makeTutorial("t2", "2026-03-15T14:00:00-07:00"),
                makeTutorial("t3", "2026-03-16T10:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        assertEquals(tutorials.size(), sorted.size());
    }

    // ------------------------------------------------------------------
    // AC4-T10: Resulting dateTime strings are in non-decreasing order
    // ------------------------------------------------------------------
    @Test
    public void sortByDateTime_resultDatesNonDecreasing() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t3", "2026-04-01T08:00:00-07:00"),
                makeTutorial("t1", "2026-03-15T14:00:00-07:00"),
                makeTutorial("t2", "2026-03-20T10:00:00-07:00")
        );

        List<Tutorial> sorted = filter.sortByDateTime(tutorials);

        for (int i = 0; i < sorted.size() - 1; i++) {
            OffsetDateTime current = OffsetDateTime.parse(sorted.get(i).getDateTime());
            OffsetDateTime next    = OffsetDateTime.parse(sorted.get(i + 1).getDateTime());
            assertFalse("Each tutorial should be <= the next",
                    current.isAfter(next));
        }
    }


}