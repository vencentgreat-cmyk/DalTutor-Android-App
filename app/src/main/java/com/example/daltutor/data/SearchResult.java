package com.example.daltutor.data;

import java.io.Serializable;

/**
 * A data class which is used to display markers on the map
 */
public class SearchResult implements Serializable
{
    public String sessionId;
    public String sessionName;
    public String locationName;
    public String description;
    public double latitude;
    public double longitude;

    public SearchResult(String id, String name, String locationName, String description, double lat, double lon){
        sessionId = id;
        sessionName = name;
        this.locationName = locationName;
        this.description = description;
        latitude = lat;
        longitude = lon;
    }
}
