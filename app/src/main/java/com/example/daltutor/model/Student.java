package com.example.daltutor.model;

import java.io.Serializable;

/**
 * Represents a student with notification preferences and account details.
 */
public class Student implements Serializable {

    private String id;
    private String name;
    private String email;
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    public Student() {}

    /**
     * @param name the student's name
     * @param email the student's email
     * @param id the student's unique ID
     */
    public Student(String name, String email, String id) {
        this.name = name;
        this.email = email;
        this.id = id;
    }

    /** @return the student's unique ID */
    public String getId() { return id; }

    /** @param id the student's unique ID */
    public void setId(String id) { this.id = id; }

    /** @return the student's name */
    public String getName() { return name; }

    /** @param name the student's name */
    public void setName(String name) { this.name = name; }

    /** @return the student's email */
    public String getEmail() { return email; }

    /** @param email the student's email */
    public void setEmail(String email) { this.email = email; }

    /** @return true if notifications are enabled for this student */
    public boolean isNotificationsEnabled() { return notificationsEnabled; }

    /** @param enabled whether notifications should be enabled */
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled = enabled; }

    /** @return the student's preferred subject code */
    public String getPreferredSubject() { return preferredSubject; }

    /** @param preferredSubject the student's preferred subject code */
    public void setPreferredSubject(String preferredSubject) { this.preferredSubject = preferredSubject; }

    /** @return the student's preferred skill level */
    public String getPreferredSkillLevel() { return preferredSkillLevel; }

    /** @param preferredSkillLevel the student's preferred skill level */
    public void setPreferredSkillLevel(String preferredSkillLevel) { this.preferredSkillLevel = preferredSkillLevel; }
}