package com.example.daltutor.core;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class TutorialSession {
    private String id;
    private String title;
    private String createdBy;
    private String dateTime;
    private String locationName;
    private String description;
    private String tutorName;

    public TutorialSession() {
    }

    public TutorialSession(String id, String title, String createdBy, String dateTime, String locationName, String description) {
        this.id = id;
        this.title = title;
        this.createdBy = createdBy;
        this.dateTime = dateTime;
        this.locationName = locationName;
        this.description = description;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCreatedBy() { return createdBy; }
    public String getDateTime() { return dateTime; }
    public String getLocationName() { return locationName; }
    public String getDescription() { return description; }

    public String getTutorName() { return tutorName; }
    public void setTutorName(String tutorName) { this.tutorName = tutorName; }
}