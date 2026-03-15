package com.example.daltutor.model;

/**
 * Represents a tutoring session with a name, date, time, and location.
 */
public class Session {

    private final String name;
    private final String date;
    private final String time;
    private final String location;
    private final int registeredCount;
    private final int maxCapacity;

    /**
     * @param name     the session name or title
     * @param date     the date of the session
     * @param time     the time of the session
     * @param location the location where the session takes place
     */
    public Session(String name, String date, String time, String location) {
        this.name = name;
        this.date = date;
        this.time = time;
        this.location = location;
    }

    /**
     * @return a formatted string with the name, date, time, and location on separate lines
     */
    @Override
    public String toString() {
        String capacityStr = maxCapacity > 0
                ? registeredCount + "/" + maxCapacity
                : registeredCount + " registered";
        return name + "\n" + date + " " + time + "\n" + location + "\n" + capacityStr;
    }

    /**
     * @return the session name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the session date
     */
    public String getDate() {
        return date;
    }

    /**
     * @return the session time
     */
    public String getTime() {
        return time;
    }

    /**
     * @return the session location
     */
    public String getLocation() {
        return location;
    }
}