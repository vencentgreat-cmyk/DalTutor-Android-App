package com.example.daltutor.data;

import java.io.Serializable;

public class Student implements Serializable {

    private String name;
    private String email;
    private String Id;
    private double rating;
    private int numRatings;

    public Student(String name, String email, String Id) {
        this.name = name;
        this.email = email;
        this.Id = Id;
        this.rating = 0.0;
        this.numRatings = 0;
    }
    public void rateUser(double newRating) {
        newRating = limitRating(newRating);

        if (numRatings == 0) {
            // First rating
            this.rating = newRating;
        } else {
            // Running average: ((oldAvg * oldCount) + newRating) / newCount
            this.rating = ((this.rating * numRatings) + newRating) / (numRatings + 1);
        }
        numRatings++;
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
    public int getNumRatings()   { return numRatings; }

    // Setters
    public void setName(String name)       { this.name = name; }
    public void setEmail(String email)     { this.email = email; }
    public void setId(String Id)           { this.Id = Id; }
    public void setRating(double rating)   { this.rating = rating; }
    public void setNumRatings(int n)       { this.numRatings = n; }

    @Override
    public String toString() { return name; }
}