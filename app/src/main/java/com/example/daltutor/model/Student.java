package com.example.daltutor.model;

import java.io.Serializable;

public class Student implements Serializable {

    private String id;
    private String name;
    private String email;
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    public Student() {}

    public Student(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean enabled) { this.notificationsEnabled = enabled; }

    public String getPreferredSubject() { return preferredSubject; }
    public void setPreferredSubject(String preferredSubject) { this.preferredSubject = preferredSubject; }

    public String getPreferredSkillLevel() { return preferredSkillLevel; }
    public void setPreferredSkillLevel(String preferredSkillLevel) { this.preferredSkillLevel = preferredSkillLevel; }
}