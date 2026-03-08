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
 *  - Tutorials carry latitude/longitude from the Firebase locationCoordinates node.
 *  - The user's current location (refLat, refLng) is supplied by the caller
 *    (obtained from Android LocationManager / Fused Location Provider in production).
 *  - Distance is computed using the Haversine formula; expected values below are
 *    verified against known geodesic calculators (±0.5 km tolerance).
 *  - Sorting is ascending: nearest tutorial first.
 */
public class ProximitySortTest {

    private TutorialSearchFilter filter;

    // Reference point: Dalhousie University (Halifax, NS) ~44.6366° N, 63.5917° W
    private static final double REF_LAT = 44.6366;
    private static final double REF_LNG = -63.5917;

    @Before
    public void setUp() {
        filter = new TutorialSearchFilter();
    }

    private Tutorial makeTutorial(String id, double lat, double lng) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode("CSCI");
        t.setClassNumericCode("2110");
        t.setTitle("Tutorial " + id);
        t.setDescription("Description");
        t.setDateTime("2026-03-15T14:00:00-07:00");
        t.setLatitude(lat);
        t.setLongitude(lng);
        return t;
    }

    // AC5: Unordered tutorials are sorted nearest → farthest
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_unorderedList_returnsSortedAscending() {
        // t_close  ~0.1 km from ref, t_mid ~2 km, t_far ~200 km
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t_far",   46.250, -63.130),  // PEI
                makeTutorial("t_close", 44.637, -63.587),  // ~0 km
                makeTutorial("t_mid",   44.652, -63.617)   // ~2 km
        );

        List<Tutorial> sorted = filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        assertEquals("t_close", sorted.get(0).getId());
        assertEquals("t_mid",   sorted.get(1).getId());
        assertEquals("t_far",   sorted.get(2).getId());
    }

    // AC5: Tutorial at reference location has near-zero distance
    @Test
    @Ignore("Implementation pending")
    public void haversineKm_samePoint_isZero() {
        double distance = filter.haversineKm(REF_LAT, REF_LNG, REF_LAT, REF_LNG);

        assertEquals("Distance to self must be 0", 0.0, distance, 0.001);
    }

    // AC5: Known geodesic distance is computed within tolerance
    @Test
    @Ignore("Implementation pending")
    public void haversineKm_knownDistance_withinTolerance() {
        // Halifax (44.6488, -63.5752) to Dartmouth (44.6658, -63.5668) ≈ 1.97 km
        double distance = filter.haversineKm(44.6488, -63.5752, 44.6658, -63.5668);

        assertEquals("Halifax→Dartmouth should be ~2 km", 1.97, distance, 0.5);
    }

    // AC5: Distance is symmetric (A→B == B→A)
    @Test
    @Ignore("Implementation pending")
    public void haversineKm_isSymmetric() {
        double ab = filter.haversineKm(44.637, -63.587, 46.250, -63.130);
        double ba = filter.haversineKm(46.250, -63.130, 44.637, -63.587);

        assertEquals("Distance should be symmetric", ab, ba, 0.001);
    }

    // AC5: Single-element list is returned without crash
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_singleElement_returnsIt() {
        List<Tutorial> tutorials = Collections.singletonList(
                makeTutorial("only", 44.637, -63.587));

        List<Tutorial> sorted = filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        assertEquals(1, sorted.size());
        assertEquals("only", sorted.get(0).getId());
    }

    // AC5: Empty list returns empty result (no exception)
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_emptyList_returnsEmpty() {
        List<Tutorial> sorted = filter.sortByDistance(
                Collections.emptyList(), REF_LAT, REF_LNG);

        assertNotNull(sorted);
        assertTrue(sorted.isEmpty());
    }

    // AC5: Sort does not mutate the original list
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_doesNotMutateSource() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t_far",   46.250, -63.130),
                makeTutorial("t_close", 44.637, -63.587)
        );

        filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        assertEquals("t_far",   tutorials.get(0).getId());
        assertEquals("t_close", tutorials.get(1).getId());
    }

    // AC5: Distances in sorted result are non-decreasing
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_resultDistancesNonDecreasing() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t1", 46.250, -63.130),
                makeTutorial("t2", 44.637, -63.587),
                makeTutorial("t3", 44.652, -63.617)
        );

        List<Tutorial> sorted = filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        for (int i = 0; i < sorted.size() - 1; i++) {
            double d1 = filter.haversineKm(REF_LAT, REF_LNG,
                    sorted.get(i).getLatitude(), sorted.get(i).getLongitude());
            double d2 = filter.haversineKm(REF_LAT, REF_LNG,
                    sorted.get(i + 1).getLatitude(), sorted.get(i + 1).getLongitude());
            assertTrue("Each tutorial must be no farther than the next", d1 <= d2 + 0.001);
        }
    }

    // AC5: Result size equals source size
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_resultSizeMatchesSource() {
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t1", 44.637, -63.587),
                makeTutorial("t2", 46.250, -63.130),
                makeTutorial("t3", 44.652, -63.617)
        );

        List<Tutorial> sorted = filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        assertEquals(tutorials.size(), sorted.size());
    }

    // AC5: Tutorial with null-island coordinates (0,0) sorts correctly
    @Test
    @Ignore("Implementation pending")
    public void sortByDistance_zeroCoordinates_sortedAsVeryFar() {
        // (0, 0) is off the coast of Africa – very far from Halifax
        List<Tutorial> tutorials = Arrays.asList(
                makeTutorial("t_null_island", 0.0, 0.0),
                makeTutorial("t_local",       44.637, -63.587)
        );

        List<Tutorial> sorted = filter.sortByDistance(tutorials, REF_LAT, REF_LNG);

        assertEquals("t_local",      sorted.get(0).getId());
        assertEquals("t_null_island", sorted.get(1).getId());
    }

}