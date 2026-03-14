package com.example.daltutor.model;

import java.io.Serializable;

/**
 * Represents a single tutor session search result that can be displayed
 * as a marker on the map. Holds the session's identity, human-readable
 * location name, display text, and geographic coordinates.
 */
public class SearchResult implements Serializable {

    /** Unique identifier for this tutor session. */
    private String sessionId;

    /** Display name of the tutor session, shown as the marker title on the map. */
    private String sessionName;

    /** Human-readable name of the session's location. */
    private String locationName;

    /** Short description of the session, shown as the marker snippet on the map. */
    private String description;

    /** Geographic latitude of the session location, used to place the map marker. */
    private double latitude;

    /** Geographic longitude of the session location, used to place the map marker. */
    private double longitude;

    /**
     * Constructs a SearchResult with all required session details.
     *
     * @param id           the unique session identifier
     * @param name         the display name shown as the marker title
     * @param locationName the human-readable name of the venue or address
     * @param description  a short description shown as the marker snippet
     * @param lat          the latitude coordinate for the map marker
     * @param lon          the longitude coordinate for the map marker
     */
    public SearchResult(String id, String name, String locationName,
                        String description, double lat, double lon) {
        this.sessionId = id;
        this.sessionName = name;
        this.locationName = locationName;
        this.description = description;
        this.latitude = lat;
        this.longitude = lon;
    }

    /**
     * Returns the unique identifier for this tutor session.
     *
     * @return the session ID string
     */
    public String getSessionId() { return sessionId; }

    /**
     * Sets the unique identifier for this tutor session.
     *
     * @param sessionId the new session ID string
     */
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    /**
     * Returns the display name of the session, used as the marker title on the map.
     *
     * @return the session name string
     */
    public String getSessionName() { return sessionName; }

    /**
     * Sets the display name of the session, used as the marker title on the map.
     *
     * @param sessionName the new session name string
     */
    public void setSessionName(String sessionName) { this.sessionName = sessionName; }

    /**
     * Returns the human-readable name of the session's location.
     *
     * @return the location name string
     */
    public String getLocationName() { return locationName; }

    /**
     * Sets the human-readable name of the session's location.
     *
     * @param locationName the new location name string
     */
    public void setLocationName(String locationName) { this.locationName = locationName; }

    /**
     * Returns the short description of the session, used as the marker snippet on the map.
     *
     * @return the description string
     */
    public String getDescription() { return description; }

    /**
     * Sets the short description of the session, used as the marker snippet on the map.
     *
     * @param description the new description string
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Returns the latitude coordinate used to place this session's marker on the map.
     *
     * @return the latitude as a double
     */
    public double getLatitude() { return latitude; }

    /**
     * Sets the latitude coordinate used to place this session's marker on the map.
     *
     * @param latitude the new latitude value
     */
    public void setLatitude(double latitude) { this.latitude = latitude; }

    /**
     * Returns the longitude coordinate used to place this session's marker on the map.
     *
     * @return the longitude as a double
     */
    public double getLongitude() { return longitude; }

    /**
     * Sets the longitude coordinate used to place this session's marker on the map.
     *
     * @param longitude the new longitude value
     */
    public void setLongitude(double longitude) { this.longitude = longitude; }
}