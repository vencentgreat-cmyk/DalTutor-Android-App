package com.example.daltutor.data;

import java.io.Serializable;

public class SearchResult implements Serializable
{
    public String sessionId;
    public String sessionName;
    public double latitude;
    public double longitude;

    public SearchResult(String id, String name, double lat, double lon){
        sessionId = id;
        sessionName = name;
        latitude = lat;
        longitude = lon;
    }
}
