package com.example.daltutor.core;

import com.example.daltutor.model.Tutorial;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Stateless utility class that provides filtering and sorting operations
 * over an in-memory list of {@link Tutorial} objects.
 *
 * @see Tutorial
 */
public class TutorialSearchFilter {

    // ------------------------------------------------------------------ //
    //  AC2 – Filter by course code
    // ------------------------------------------------------------------ //

    /**
     * Filters tutorials by a raw course-code query string, supporting all
     * common user input formats without requiring the user to separate the
     * subject and numeric parts. The query is parsed into a subject part
     * (letters) and a numeric part (digits) before being forwarded to
     * other filterByCourseCode()
     *
     * @param tutorials the full list of tutorials to filter; never mutated
     * @param query     the raw course-code string typed by the user;
     *                  null is treated as an empty query and returns an empty list
     * @return a new list containing only the tutorials that match the parsed
     *         subject and/or numeric code; never null
     */
    public List<Tutorial> filterByCourseCode(List<Tutorial> tutorials, String query) {
        // TODO
        return null;
    }

    /**
     * Filters tutorials whose course code components match the given subject
     * code and/or numeric code. Each argument acts as a wildcard when passed
     * as an empty string:
     *
     *   Subject only  - returns every tutorial for that subject regardless of number.
     *   Numeric only  - returns every tutorial with that number regardless of subject.
     *   Both provided - returns only the exact course, e.g. "CSCI" + "3130".
     *   Both empty    - returns the full list unchanged.
     *
     * Subject code comparison is case-insensitive; numeric code comparison is
     * exact string equality after trimming.
     *
     * @param tutorials   the full list of tutorials to filter; never mutated
     * @param subjectCode the alphabetic course prefix to match, e.g. "CSCI";
     *                    pass "" to match any subject
     * @param numericCode the numeric course suffix to match, e.g. "3130";
     *                    pass "" to match any number
     * @return a new list containing only the matching tutorials; never null
     */
    public List<Tutorial> filterByCourseCode(List<Tutorial> tutorials,
                                             String subjectCode,
                                             String numericCode) {
        // TODO
        return null;
    }

    // ------------------------------------------------------------------ //
    //  AC3 – Filter by subject matter
    // ------------------------------------------------------------------ //

    /**
     * Filters tutorials whose title or description contains the given keyword.
     *
     * Matching is case-insensitive and substring-based, so "linked" will match
     * both a title of "Intro to Linked Lists" and a description containing
     * "linked structures". Leading and trailing whitespace in the keyword is
     * ignored.
     *
     * @param tutorials the full list of tutorials to filter; never mutated
     * @param keyword   the search term to look for in the title and description;
     *                  a blank string returns an empty list
     * @return a new list containing only the tutorials whose title or description
     *         contains the keyword; never null
     */
    public List<Tutorial> filterBySubjectMatter(List<Tutorial> tutorials,
                                                String keyword) {
        // TODO
        return null;
    }

    // ------------------------------------------------------------------ //
    //  AC4 – Sort by date and time
    // ------------------------------------------------------------------ //

    /**
     * Sorts tutorials in ascending chronological order (earliest session first).
     *
     * @param tutorials the list of tutorials to sort; never mutated
     * @return a new list containing the same tutorials ordered from earliest
     *         to latest; never null
     */
    public List<Tutorial> sortByDateTime(List<Tutorial> tutorials) {
        // TODO
        return null;
    }

    // ------------------------------------------------------------------ //
    //  AC5 – Sort by physical distance
    // ------------------------------------------------------------------ //

    /**
     * Sorts tutorials by ascending physical distance from a reference
     * coordinate (nearest first).
     *
     * @param tutorials the list of tutorials to sort; never mutated
     * @param refLat    the reference latitude in decimal degrees
     * @param refLng    the reference longitude in decimal degrees
     * @return a new list containing the same tutorials ordered from nearest
     *         to farthest; never null
     */
    public List<Tutorial> sortByDistance(List<Tutorial> tutorials,
                                         double refLat, double refLng) {
        // TODO
        return null;
    }

    /**
     * Computes the great-circle distance between two coordinates using the
     * Haversine formula.
     *
     * @param lat1 latitude of the first point in decimal degrees
     * @param lng1 longitude of the first point in decimal degrees
     * @param lat2 latitude of the second point in decimal degrees
     * @param lng2 longitude of the second point in decimal degrees
     * @return the distance between the two points in kilometres; always
     *         non-negative; 0.0 when both points are identical
     */
    public double haversineKm(double lat1, double lng1,
                              double lat2, double lng2) {
        // TODO
        return 0.0;
    }
}