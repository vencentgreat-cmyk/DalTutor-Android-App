package com.example.daltutor.data;

import java.io.Serializable;

public class Student implements Serializable {

    /**
     * Class provides Student information
     * Used to provide student information to the tutor
     */

    private String name;
    private String email;
    private String Id;
    private double rating;

    public Student(String name, String email, String Id, double rating){
        this.name = name;
        this.email = email;
        this.Id = Id;
        this.rating = limitRating(rating);
    }

    @Override
    public String toString() {
        return name;
    }
    public String getName(){
        return this.name;
    }
    public String getEmail(){
        return this.email;
    }
    public String getId(){
        return this.Id;
    }
    public double getRating() {
        return rating;
    }

    // rating helper methods
    public double limitRating(double rating){
        if(rating < 0.0){
            rating = 0.0;
        } else if(rating > 10.0){
            rating = 10.0;
        }
        return rating;
    }
    public void setRating(double rating) {
        this.rating = limitRating(rating);
    }

}
