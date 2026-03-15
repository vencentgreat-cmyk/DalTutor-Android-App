package com.example.daltutor.model;

public class Session {

    private final String name;
    private final String date;
    private final String time;
    private final String location;
    private final int registeredCount;
    private final int maxCapacity;

    public Session(String name, String date, String time, String location,
                   int registeredCount, int maxCapacity) {
        this.name            = name;
        this.date            = date;
        this.time            = time;
        this.location        = location;
        this.registeredCount = registeredCount;
        this.maxCapacity     = maxCapacity;
    }

    @Override
    public String toString() {
        String capacityStr = maxCapacity > 0
                ? registeredCount + "/" + maxCapacity
                : registeredCount + " registered";
        return name + "\n" + date + " " + time + "\n" + location + "\n" + capacityStr;
    }

    public String getName()       { return name; }
    public String getDate()       { return date; }
    public String getTime()       { return time; }
    public String getLocation()   { return location; }
    public int getRegisteredCount() { return registeredCount; }
    public int getMaxCapacity()   { return maxCapacity; }
}