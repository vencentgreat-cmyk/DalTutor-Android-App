package com.example.daltutor.core;

/**
 * Business object representing a tutorial session.
 */
public class TutorialSession {
    private String id;
    private String title;
    private String tutorName;
    private String dateTime;
    private String locationName;

    /** Required empty constructor for Firebase. */
    public TutorialSession() {
        // empty
    }

    /**
     * Constructs a TutorialSession.
     *
     * @param id session id
     * @param title tutorial title
     * @param tutorName tutor name
     * @param dateTime date/time string
     * @param locationName location name
     */
    public TutorialSession(String id, String title, String tutorName, String dateTime, String locationName) {
        this.id = id;
        this.title = title;
        this.tutorName = tutorName;
        this.dateTime = dateTime;
        this.locationName = locationName;
    }

    public String getId() { return id; }

    public String getTitle() { return title; }

    public String getTutorName() { return tutorName; }

    public String getDateTime() { return dateTime; }

    public String getLocationName() { return locationName; }
}