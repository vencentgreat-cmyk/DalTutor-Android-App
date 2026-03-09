package com.example.daltutor.core;

import com.example.daltutor.model.Tutorial;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class TutorialSearchFilter {

    public List<Tutorial> filterByCourseCode(List<Tutorial> tutorials, String query) {
        if (query == null) return new ArrayList<>();
        String subject = query.replaceAll("[^a-zA-Z]", "");
        String numeric = query.replaceAll("[^0-9]", "");
        return filterByCourseCode(tutorials, subject, numeric);
    }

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

    public List<Tutorial> sortByDateTime(List<Tutorial> tutorials) {
        List<Tutorial> sorted = new ArrayList<>(tutorials);
        sorted.sort((t1, t2) -> {
            OffsetDateTime d1 = OffsetDateTime.parse(t1.getDateTime());
            OffsetDateTime d2 = OffsetDateTime.parse(t2.getDateTime());
            return d1.compareTo(d2);
        });
        return sorted;
    }

    public List<Tutorial> sortByDistance(List<Tutorial> tutorials, double refLat, double refLng) {
        List<Tutorial> sorted = new ArrayList<>(tutorials);
        sorted.sort((t1, t2) -> {
            double dist1 = haversineKm(t1.getLatitude(), t1.getLongitude(), refLat, refLng);
            double dist2 = haversineKm(t2.getLatitude(), t2.getLongitude(), refLat, refLng);
            return Double.compare(dist1, dist2);
        });
        return sorted;
    }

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