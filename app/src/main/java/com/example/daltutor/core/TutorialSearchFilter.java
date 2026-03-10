package com.example.daltutor.core;

import com.example.daltutor.model.Tutorial;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Handles filtering and sorting for tutorial search results.
 * This class contains the business logic for User Story 1 (AC1-5).
 */
public class TutorialSearchFilter {

    /**
     * Filters a list of tutorials using a raw query string.
     * @param tutorials the list to filter.
     * @param query the search query containing subject or numeric parts.
     * @return a list containing only matching tutorials.
     */
    public List<Tutorial> filterByCourseCode(List<Tutorial> tutorials, String query) {
        if (query == null) return new ArrayList<>();
        String subject = query.replaceAll("[^a-zA-Z]", "");
        String numeric = query.replaceAll("[^0-9]", "");
        return filterByCourseCode(tutorials, subject, numeric);
    }

    /**
     * Filters by subject and numeric codes with wildcard support (AC2).
     * @param tutorials the list to filter.
     * @param subjectCode course prefix like CSCI.
     * @param numericCode course number like 3130.
     * @return filtered tutorial list.
     */
    public List<Tutorial> filterByCourseCode(List<Tutorial> tutorials, String subjectCode, String numericCode) {
        List<Tutorial> result = new ArrayList<>();
        String sCode = subjectCode == null ? "" : subjectCode.trim().toUpperCase();
        String nCode = numericCode == null ? "" : numericCode.trim();

        if (sCode.isEmpty() && nCode.isEmpty()) return new ArrayList<>(tutorials);

        for (Tutorial t : tutorials) {
            boolean matchesSubject = sCode.isEmpty() || (t.getClassSubjectCode() != null && t.getClassSubjectCode().toUpperCase().equals(sCode));
            boolean matchesNumeric = nCode.isEmpty() || (t.getClassNumericCode() != null && t.getClassNumericCode().equals(nCode));
            if (matchesSubject && matchesNumeric) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Filters tutorials by keywords found in title or description (AC3).
     * @param tutorials the list to filter.
     * @param keyword the term to search for.
     * @return list of tutorials containing the keyword.
     */
    public List<Tutorial> filterBySubjectMatter(List<Tutorial> tutorials, String keyword) {
        List<Tutorial> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return result;
        String lowerKeyword = keyword.trim().toLowerCase();
        for (Tutorial t : tutorials) {
            boolean inTitle = t.getTitle() != null && t.getTitle().toLowerCase().contains(lowerKeyword);
            boolean inDesc = t.getDescription() != null && t.getDescription().toLowerCase().contains(lowerKeyword);
            if (inTitle || inDesc) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Sorts tutorials chronologically (AC4).
     * @param tutorials the list to sort.
     * @return tutorials ordered by date and time.
     */
    public List<Tutorial> sortByDateTime(List<Tutorial> tutorials) {
        List<Tutorial> sorted = new ArrayList<>(tutorials);
        sorted.sort((t1, t2) -> {
            OffsetDateTime d1 = OffsetDateTime.parse(t1.getDateTime());
            OffsetDateTime d2 = OffsetDateTime.parse(t2.getDateTime());
            return d1.compareTo(d2);
        });
        return sorted;
    }

    /**
     * Sorts tutorials by distance from a reference point (AC5).
     * @param tutorials the list to sort.
     * @param refLat reference latitude.
     * @param refLng reference longitude.
     * @return tutorials ordered from nearest to farthest.
     */
    public List<Tutorial> sortByDistance(List<Tutorial> tutorials, double refLat, double refLng) {
        List<Tutorial> sorted = new ArrayList<>(tutorials);
        sorted.sort((t1, t2) -> {
            double dist1 = haversineKm(t1.getLatitude(), t1.getLongitude(), refLat, refLng);
            double dist2 = haversineKm(t2.getLatitude(), t2.getLongitude(), refLat, refLng);
            return Double.compare(dist1, dist2);
        });
        return sorted;
    }

    /**
     * Computes distance between coordinates using the haversine formula.
     * @param lat1 latitude of first point.
     * @param lng1 longitude of first point.
     * @param lat2 latitude of second point.
     * @param lng2 longitude of second point.
     * @return distance in kilometers.
     */
    public double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return r * c;
    }
}