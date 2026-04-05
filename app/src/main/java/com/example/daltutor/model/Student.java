package com.example.daltutor.model;

import java.io.Serializable;

/**
 * Represents a student with notification preferences and account details.
 */
public class Student implements Serializable {

    private String name;
    private String email;
    private String id;
    private double rating;
    private int numRating;
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    public Student() {}

    /**
     * @param name       the student's display name
     * @param email      the student's email address
     * @param id         the student's Firebase UID
     * @param rating     the student's initial average rating
     * @param numRatings the number of ratings already recorded
     */
    public Student(String name, String email, String id, double rating, int numRatings) {
        this.name = name;
        this.email = email;
        this.id = id;
        this.rating = rating;
        this.numRating = numRatings;
    }

    /**
     * Incorporates a new rating into the running average and increments the rating count.
     * The new rating is clamped to [0.0, 10.0] before being applied.
     *
     * @param newRating the rating to add
     */
    public void rateUser(double newRating) {
        newRating = limitRating(newRating);

        if (numRating == 0) {
            this.rating = newRating;
        } else {
            this.rating = ((this.rating * numRating) + newRating) / (numRating + 1);
        }
        numRating++;
    }

    /**
     * Clamps a rating value to the valid range [0.0, 10.0].
     *
     * @param rating the raw rating value
     * @return the clamped rating
     */
    public double limitRating(double rating) {
        if (rating < 0.0) return 0.0;
        if (rating > 10.0) return 10.0;
        return rating;
    }

    // Getters
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getId()        { return id; }
    public double getRating()    { return rating; }
    public int getNumRating()   { return numRating; }
    public String getPreferredSkillLevel() { return preferredSkillLevel; }
    public String getPreferredSubject() { return preferredSubject; }
    public boolean isNotificationsEnabled() { return notificationsEnabled; }

    // Setters
    public void setName(String name)       { this.name = name; }
    public void setEmail(String email)     { this.email = email; }
    public void setId(String id)           { this.id = id; }
    public void setRating(double rating)   { this.rating = rating; }
    public void setNumRating(int n)       { this.numRating = n; }
    public void setPreferredSkillLevel(String preferredSkillLevel) { this.preferredSkillLevel = preferredSkillLevel; }
    public void setPreferredSubject(String preferredSubject) { this.preferredSubject = preferredSubject; }
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled = enabled; }
}