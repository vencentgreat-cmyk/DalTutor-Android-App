package com.example.daltutor.model;

public class Notification {
    private String tutorialId;

    public Notification(String tutorialId) {
        this.tutorialId = tutorialId;
    }

    public String getTutorialId() {
        return tutorialId;
    }
}