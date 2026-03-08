package com.example.daltutor.tutorials;

import static org.junit.Assert.*;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.core.TutorialSearchFilter;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Assumptions:
 *  - "Subject matter" means a free-text keyword matched against both the
 *    tutorial's title and description fields (partial, case-insensitive).
 *  - A tutorial matches if EITHER field contains the keyword.
 *  - Leading/trailing whitespace in the query is trimmed.
 */
public class SubjectMatterFilterTest {

    private TutorialSearchFilter filter;
    private List<Tutorial> allTutorials;

    @Before
    public void setUp() {
        filter = new TutorialSearchFilter();

        allTutorials = Arrays.asList(
                makeTutorial("t1", "Intro to Linked Lists",
                        "Walkthrough of linked list concepts including insertion and deletion."),
                makeTutorial("t2", "Binary Search Trees",
                        "Covers BST insertion, search, and traversal algorithms."),
                makeTutorial("t3", "Calculus I",
                        "Derivatives and integrals for first-year students."),
                makeTutorial("t4", "Graph Algorithms",
                        "BFS, DFS, and shortest-path algorithms on linked structures."),
                makeTutorial("t5", "Sorting Algorithms",
                        "Bubble, merge, and quicksort with complexity analysis.")
        );
    }

    private Tutorial makeTutorial(String id, String title, String description) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode("CSCI");
        t.setClassNumericCode("1000");
        t.setTitle(title);
        t.setDescription(description);
        t.setDateTime("2026-03-15T14:00:00-07:00");
        t.setLatitude(44.637);
        t.setLongitude(-63.587);
        return t;
    }

    // AC3: Keyword in title returns matching tutorials
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_keywordInTitle_returnsMatch() {
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "Calculus");

        assertEquals(1, result.size());
        assertEquals("Calculus I", result.get(0).getTitle());
    }

    // AC3: Keyword in description returns matching tutorials
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_keywordInDescription_returnsMatch() {
        // "shortest-path" appears only in t4's description
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "shortest-path");

        assertEquals(1, result.size());
        assertEquals("Graph Algorithms", result.get(0).getTitle());
    }

    // AC3: Keyword matching is case-insensitive
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_caseInsensitive() {
        List<Tutorial> upper  = filter.filterBySubjectMatter(allTutorials, "LINKED");
        List<Tutorial> lower  = filter.filterBySubjectMatter(allTutorials, "linked");
        List<Tutorial> mixed  = filter.filterBySubjectMatter(allTutorials, "LiNkEd");

        assertEquals(upper.size(), lower.size());
        assertEquals(upper.size(), mixed.size());
        // "linked" appears in t1 title and t4 description
        assertEquals(2, upper.size());
    }

    // AC3: Partial keyword match (substring) returns results
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_partialKeyword_returnsResults() {
        // "sort" is a substring of "Sorting" and "quicksort"
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "sort");

        assertTrue("Partial match should find at least one tutorial", result.size() >= 1);
        boolean found = result.stream().anyMatch(t -> t.getTitle().equals("Sorting Algorithms"));
        assertTrue(found);
    }

    // AC3: No match returns empty list (not null)
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_noMatch_returnsEmptyList() {
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "Quantum Physics");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // AC3: Whitespace-only keyword returns no results
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_whitespaceKeyword_returnsEmpty() {
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "   ");

        // Trimmed to "" → no meaningful match
        assertTrue(result.isEmpty());
    }

    // AC3: Multiple tutorials match when keyword spans several results
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_multipleMatches_allReturned() {
        // "algorithm" appears in t2 (description), t4 (title), t5 (title+description)
        List<Tutorial> result = filter.filterBySubjectMatter(allTutorials, "algorithm");

        assertTrue("Expected at least 2 matches for 'algorithm'", result.size() >= 2);
    }

    // AC3: Empty source list returns empty result without crash
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_emptySourceList_returnsEmpty() {
        List<Tutorial> result = filter.filterBySubjectMatter(Collections.emptyList(), "linked");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // AC3: Filter does not mutate the original list
    @Test
    @Ignore("Implementation pending")
    public void filterBySubjectMatter_doesNotMutateSource() {
        int original = allTutorials.size();
        filter.filterBySubjectMatter(allTutorials, "Calculus");

        assertEquals(original, allTutorials.size());
    }
}