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
     * The Firebase push-key that uniquely identifies this tutorial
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
     * The price to attend this tutorial in dollars. 0.0 means free.
     */
    private double priceCAD;

    /**
     * Required no-argument constructor for Firebase deserialisation.
     * Do not use directly in application code - prefer the Builder.
     */
    public Tutorial() { }

    /**
     * Constructs a Tutorial from a Builder instance.
     *
     * @param builder the Builder containing all field values
     */
    private Tutorial(Builder builder) {
        this.id               = builder.id;
        this.classSubjectCode = builder.classSubjectCode;
        this.classNumericCode = builder.classNumericCode;
        this.title            = builder.title;
        this.description      = builder.description;
        this.dateTime         = builder.dateTime;
        this.createdBy        = builder.createdBy;
        this.locationName     = builder.locationName;
        this.latitude         = builder.latitude;
        this.longitude        = builder.longitude;
        this.registeredUsers  = builder.registeredUsers;
        this.maxCapacity      = builder.maxCapacity;
        this.priceCAD = builder.priceCAD;
    }

    /**
     * Builder for constructing Tutorial instances in application code.
     * registeredUsers defaults to null if not set, matching Firebase behaviour
     * when no students have registered yet. price defaults to 0.0 (free).
     */
    public static class Builder {

        private String id;
        private String classSubjectCode;
        private String classNumericCode;
        private String title;
        private String description;
        private String dateTime;
        private String createdBy;
        private String locationName;
        private double latitude;
        private double longitude;
        private List<String> registeredUsers;
        private int    maxCapacity;
        private double priceCAD;

        /**
         * Sets the Firebase push-key for this tutorial. Should be called
         * immediately after Firebase deserialisation to inject the node key,
         * which is not stored inside the node body.
         *
         * @param id the Firebase push-key
         * @return this Builder
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the alphabetic course prefix.
         *
         * @param classSubjectCode the subject code, e.g. "CSCI"
         * @return this Builder
         */
        public Builder classSubjectCode(String classSubjectCode) {
            this.classSubjectCode = classSubjectCode;
            return this;
        }

        /**
         * Sets the numeric course suffix.
         *
         * @param classNumericCode the numeric code, e.g. "2110"
         * @return this Builder
         */
        public Builder classNumericCode(String classNumericCode) {
            this.classNumericCode = classNumericCode;
            return this;
        }

        /**
         * Sets the short display name of this tutorial session.
         *
         * @param title the tutorial title
         * @return this Builder
         */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Sets the detailed description of this tutorial session.
         *
         * @param description the tutorial description
         * @return this Builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets the scheduled start time.
         *
         * @param dateTime an ISO-8601 string with timezone offset,
         *                 e.g. "2026-03-15T14:00:00-07:00"
         * @return this Builder
         */
        public Builder dateTime(String dateTime) {
            this.dateTime = dateTime;
            return this;
        }

        /**
         * Sets the Firebase UID of the tutor who created this tutorial.
         *
         * @param createdBy the creator's UID
         * @return this Builder
         */
        public Builder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        /**
         * Sets the human-readable name of the tutorial venue.
         *
         * @param locationName the location name, e.g. "Goldberg"
         * @return this Builder
         */
        public Builder locationName(String locationName) {
            this.locationName = locationName;
            return this;
        }

        /**
         * Sets the latitude of the tutorial venue in decimal degrees.
         *
         * @param latitude the latitude
         * @return this Builder
         */
        public Builder latitude(double latitude) {
            this.latitude = latitude;
            return this;
        }

        /**
         * Sets the longitude of the tutorial venue in decimal degrees.
         *
         * @param longitude the longitude
         * @return this Builder
         */
        public Builder longitude(double longitude) {
            this.longitude = longitude;
            return this;
        }

        /**
         * Sets the list of Firebase UIDs of students registered for this tutorial.
         *
         * @param registeredUsers list of UIDs; may be null
         * @return this Builder
         */
        public Builder registeredUsers(List<String> registeredUsers) {
            this.registeredUsers = registeredUsers;
            return this;
        }

        /**
         * Sets the max capacity of students who can register for this tutorial.
         *
         * @param maxCapacity the max capacity
         * @return this Builder
         */
        public Builder maxCapacity(int maxCapacity) {
            this.maxCapacity = maxCapacity;
            return this;
        }

        /**
         * Sets the price to attend this tutorial in dollars. Use 0.0 for free.
         *
         * @param price the price; must be >= 0
         * @return this Builder
         */
        public Builder price(double price) {
            this.priceCAD = price;
            return this;
        }

        /**
         * Constructs and returns the Tutorial with the values set on this Builder.
         *
         * @return a new Tutorial instance
         */
        public Tutorial build() {
            return new Tutorial(this);
        }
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
     * Returns the max capacity.
     *
     * @return the max capacity
     */
    public int getMaxCapacity() { return maxCapacity; }

    /**
     * Returns the price to attend this tutorial in dollars. 0.0 means free.
     *
     * @return the price
     */
    public double getPriceCAD() { return priceCAD; }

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
     * Sets the max capacity of students who can register for this tutorial.
     *
     * @param capacity the max capacity
     */
    public void setCapacity(int capacity) { this.maxCapacity = capacity; }

    /**
     * Sets the price to attend this tutorial in dollars. Use 0.0 for free.
     *
     * @param priceCAD the price; must be >= 0
     */
    public void setPriceCAD(double priceCAD) { this.priceCAD = priceCAD; }

}