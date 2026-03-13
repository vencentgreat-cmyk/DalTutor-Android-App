package com.example.daltutor.model;

import java.util.List;

/**
 * Represents a single tutorial session posted on the Daltutor platform.
 *
 * This class is the in-memory representation of a node under the tutorials
 * collection in the Firebase Realtime Database. Firebase deserialisation
 * requires a public no-argument constructor and matching getter/setter names
 * for every persisted field.
 *
 */
public class Tutorial {

    /**
     * The Firebase push-key that uniquely identifies this tutorial,
     * e.g. "-NxK8mQ2tLpVoR3cHjYw".
     */
    private String id;

    /**
     * The alphabetic part of the course code, e.g. "CSCI".
     * Always stored and compared in upper-case.
     */
    private String classSubjectCode;

    /**
     * The numeric part of the course code, e.g. "2110".
     */
    private String classNumericCode;

    /**
     * A short name for the tutorial session
     */
    private String title;

    /**
     * A longer description of what will be covered in the session, any
     * prerequisites, and what students should bring.
     */
    private String description;

    /**
     * The scheduled start time of the tutorial as an ISO-8601 string with a
     * timezone offset, e.g. "2026-03-15T14:00:00-07:00".
     */
    private String dateTime;

    /**
     * The Firebase UID of the tutor who created this tutorial posting.
     */
    private String createdBy;

    /**
     * A human-readable name for the tutorial venue, e.g. "Goldberg".
     */
    private String locationName;

    /**
     * The latitude of the tutorial venue in decimal degrees.
     */
    private double latitude;

    /**
     * The longitude of the tutorial venue in decimal degrees.
     */
    private double longitude;

    /**
     * An unordered list of Firebase UIDs belonging to students who have
     * registered for this tutorial. May be null when no students have
     * registered yet, as Firebase omits empty arrays on serialisation.
     */
    private List<String> registeredUsers;

    /**
     * A max number for capacity.
     */
    private int maxCapacity;

    /**
     * Required no-argument constructor for Firebase deserialisation.
     * Do not use directly in application code - prefer the full constructor.
     */
    public Tutorial() { }

    /**
     * Constructs a fully-populated Tutorial.
     *
     * @param id               the Firebase push-key for this tutorial
     * @param classSubjectCode the alphabetic course prefix, e.g. "CSCI"
     * @param classNumericCode the numeric course suffix, e.g. "2110"
     * @param title            a short display name for the session
     * @param description      a detailed description of the session content
     * @param dateTime         ISO-8601 start time with timezone offset
     * @param createdBy        Firebase UID of the tutor who posted this tutorial
     * @param locationName     human-readable name of the venue
     * @param latitude         latitude of the venue in decimal degrees
     * @param longitude        longitude of the venue in decimal degrees
     * @param registeredUsers  list of Firebase UIDs of registered students;
     *                         may be null if no students have registered
     * @param maxCapacity      the max number of students who can register for
     *                         the tutorial
     */
    public Tutorial(String id, String classSubjectCode, String classNumericCode,
                    String title, String description, String dateTime,
                    String createdBy, String locationName,
                    double latitude, double longitude,
                    List<String> registeredUsers, int maxCapacity) {
        this.id = id;
        this.classSubjectCode = classSubjectCode;
        this.classNumericCode = classNumericCode;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.createdBy = createdBy;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.registeredUsers = registeredUsers;
        this.maxCapacity = maxCapacity;
    }


    /**
     * Returns the Firebase push-key for this tutorial.
     *
     * @return the unique tutorial ID, or null if not yet persisted
     */
    public String getId() { return id; }

    /**
     * Returns the alphabetic course prefix, e.g. "CSCI".
     *
     * @return the subject code in upper-case
     */
    public String getClassSubjectCode() { return classSubjectCode; }

    /**
     * Returns the numeric course suffix, e.g. "2110".
     *
     * @return the numeric code as a string
     */
    public String getClassNumericCode() { return classNumericCode; }

    /**
     * Returns the short display name of this tutorial session.
     *
     * @return the tutorial title
     */
    public String getTitle() { return title; }

    /**
     * Returns the detailed description of this tutorial session.
     *
     * @return the tutorial description
     */
    public String getDescription() { return description; }

    /**
     * Returns the scheduled start time as an ISO-8601 string with timezone
     * offset, e.g. "2026-03-15T14:00:00-07:00".
     *
     * @return the dateTime string
     */
    public String getDateTime() { return dateTime; }

    /**
     * Returns the Firebase UID of the tutor who created this tutorial.
     *
     * @return the creator's UID
     */
    public String getCreatedBy() { return createdBy; }

    /**
     * Returns the human-readable name of the tutorial venue.
     *
     * @return the location name
     */
    public String getLocationName() { return locationName; }

    /**
     * Returns the latitude of the tutorial venue in decimal degrees.
     *
     * @return the latitude
     */
    public double getLatitude() { return latitude; }

    /**
     * Returns the longitude of the tutorial venue in decimal degrees.
     *
     * @return the longitude
     */
    public double getLongitude() { return longitude; }

    /**
     * Returns the list of Firebase UIDs of students registered for this tutorial.
     *
     * @return a list of UIDs, or null if no students have registered
     */
    public List<String> getRegisteredUsers() { return registeredUsers; }

    /**
     * Returns the max capacity
     *
     * @return the max capacity
     */
    public int getMaxCapacity() { return maxCapacity; }

    /**
     * Sets the Firebase push-key for this tutorial. Should be called
     * immediately after Firebase deserialisation to inject the node key,
     * which is not stored inside the node body.
     *
     * @param id the Firebase push-key
     */
    public void setId(String id) { this.id = id; }

    /**
     * Sets the alphabetic course prefix.
     *
     * @param classSubjectCode the subject code, e.g. "CSCI"
     */
    public void setClassSubjectCode(String classSubjectCode) { this.classSubjectCode = classSubjectCode; }

    /**
     * Sets the numeric course suffix.
     *
     * @param classNumericCode the numeric code, e.g. "2110"
     */
    public void setClassNumericCode(String classNumericCode) { this.classNumericCode = classNumericCode; }

    /**
     * Sets the short display name of this tutorial session.
     *
     * @param title the tutorial title
     */
    public void setTitle(String title) { this.title = title; }

    /**
     * Sets the detailed description of this tutorial session.
     *
     * @param description the tutorial description
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Sets the scheduled start time.
     *
     * @param dateTime an ISO-8601 string with timezone offset,
     *                 e.g. "2026-03-15T14:00:00-07:00"
     */
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    /**
     * Sets the Firebase UID of the tutor who created this tutorial.
     *
     * @param createdBy the creator's UID
     */
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    /**
     * Sets the human-readable name of the tutorial venue.
     *
     * @param locationName the location name, e.g. "Goldberg"
     */
    public void setLocationName(String locationName) { this.locationName = locationName; }

    /**
     * Sets the latitude of the tutorial venue in decimal degrees.
     *
     * @param latitude the latitude
     */
    public void setLatitude(double latitude) { this.latitude = latitude; }

    /**
     * Sets the longitude of the tutorial venue in decimal degrees.
     *
     * @param longitude the longitude
     */
    public void setLongitude(double longitude) { this.longitude = longitude; }

    /**
     * Sets the list of Firebase UIDs of students registered for this tutorial.
     *
     * @param registeredUsers list of UIDs; may be null
     */
    public void setRegisteredUsers(List<String> registeredUsers) { this.registeredUsers = registeredUsers; }

    /**
     * Sets the max capacity of students who can register for this tutorial
     *
     * @param capacity the max capacity
     */
    public void setCapacity(int capacity) { this.maxCapacity = capacity; }

}