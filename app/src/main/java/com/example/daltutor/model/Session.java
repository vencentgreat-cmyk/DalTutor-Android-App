package com.example.daltutor.model;

public class Session {

    /**
     * Class provides session information
     * Used to provide a date, time and location for the tutor and student
     */

    private final String name;
    private final String date;
    private final String time;
    private final String location;

    public Session(String name, String date, String time, String location){
        this.name = name;
        this.date = date;
        this.time = time;
        this.location = location;
    }

    @Override
    public String toString() {
        return name + "\n" + date + "\n" + time + "\n" + location;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }
}
