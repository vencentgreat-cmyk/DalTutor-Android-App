package com.example.daltutor.model;

/**
 * Represents a notification tied to a specific tutorial.
 */
public class Notification {
    private String tutorialId;

    /**
     * @param tutorialId the ID of the tutorial this notification is for
     */
    public Notification(String tutorialId) {
        this.tutorialId = tutorialId;
    }

    /**
     * @return the ID of the tutorial this notification is for
     */
    public String getTutorialId() {
        return tutorialId;
    }
}