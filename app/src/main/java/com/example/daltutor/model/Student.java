package com.example.daltutor.model;

import java.io.Serializable;

/**
 * Represents a student with notification preferences and account details.
 */
public class Student implements Serializable {

    private String name;
    private String email;
    private String Id;
    private double rating;
    private int numRating;
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    public Student() {}

    public Student(String name, String email, String Id, double rating, int numRatings) {
        this.name = name;
        this.email = email;
        this.Id = Id;
        this.rating = rating;
        this.numRating = numRatings;
    }

    public void rateUser(double newRating) {
        newRating = limitRating(newRating);

        if (numRating == 0) {
            // First rating
            this.rating = newRating;
        } else {
            // Running average: ((oldAvg * oldCount) + newRating) / newCount
            this.rating = ((this.rating * numRating) + newRating) / (numRating + 1);
        }
        numRating++;
    }

    public double limitRating(double rating) {
        if (rating < 0.0) return 0.0;
        if (rating > 10.0) return 10.0;
        return rating;
    }

    // Getters
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getId()        { return Id; }
    public double getRating()    { return rating; }
    public int getNumRating()   { return numRating; }
    public String getPreferredSkillLevel() { return preferredSkillLevel; }
    public String getPreferredSubject() { return preferredSubject; }
    public boolean isNotificationsEnabled() { return notificationsEnabled; }

    // Setters
    public void setName(String name)       { this.name = name; }
    public void setEmail(String email)     { this.email = email; }
    public void setId(String Id)           { this.Id = Id; }
    public void setRating(double rating)   { this.rating = rating; }
    public void setNumRating(int n)       { this.numRating = n; }

    public void setPreferredSkillLevel(String preferredSkillLevel) { this.preferredSkillLevel = preferredSkillLevel; }

    public void setPreferredSubject(String preferredSubject) { this.preferredSubject = preferredSubject; }
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled = enabled; }

}