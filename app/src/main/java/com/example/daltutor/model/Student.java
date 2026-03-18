package com.example.daltutor.model;

public class Student {
    private String id;
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    public Student(String id, String preferredSubject, String preferredSkillLevel) {
        this.id = id;
        this.preferredSubject = preferredSubject;
        this.preferredSkillLevel = preferredSkillLevel;
    }

    public void setNotificationsEnabled(boolean enabled) {
        this.notificationsEnabled = enabled;
    }
}