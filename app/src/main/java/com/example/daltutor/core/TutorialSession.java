package com.example.daltutor.core;

import com.google.firebase.database.IgnoreExtraProperties;

/**
 * Represents a tutorial session in the DAL Tutor system.
 * Designed for Firebase Realtime Database deserialization.
 */
@IgnoreExtraProperties
public class TutorialSession {
    private String id;
    private String title;
    private String createdBy;
    private String dateTime;
    private String locationName;
    private String description;
    private String tutorName;

    /**
     * No-argument constructor required for Firebase deserialization.
     */
    public TutorialSession() {
    }

    /**
     * Creates a new TutorialSession with the given details.
     *
     * @param id unique identifier for the session
     * @param title display title of the session
     * @param createdBy UID of the user who created the session
     * @param dateTime date and time of the session
     * @param locationName name of the location where the session takes place
     * @param description additional details about the session
     */
    public TutorialSession(String id, String title, String createdBy, String dateTime, String locationName, String description) {
        this.id = id;
        this.title = title;
        this.createdBy = createdBy;
        this.dateTime = dateTime;
        this.locationName = locationName;
        this.description = description;
    }

    /**
     * @return the unique identifier of this session
     */
    public String getId() { return id; }

    /**
     * @return the title of this session
     */
    public String getTitle() { return title; }

    /**
     * @return the UID of the user who created this session
     */
    public String getCreatedBy() { return createdBy; }

    /**
     * @return the date and time of this session
     */
    public String getDateTime() { return dateTime; }

    /**
     * @return the name of the location for this session
     */
    public String getLocationName() { return locationName; }

    /**
     * @return the description of this session
     */
    public String getDescription() { return description; }

    /**
     * @return the name of the tutor assigned to this session
     */
    public String getTutorName() { return tutorName; }

    /**
     * @param tutorName the name of the tutor to assign to this session
     */
    public void setTutorName(String tutorName) { this.tutorName = tutorName; }
}