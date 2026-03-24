package com.example.daltutor.model;

import androidx.annotation.NonNull;
import java.io.Serializable;

/**
 * Represents a student registered in a tutor session.
 */
public class Student implements Serializable {

    private String id;
    private String name;
    private String email;

    // 你为 Notification Tests 添加的字段
    private String preferredSubject;
    private String preferredSkillLevel;
    private boolean notificationsEnabled = true;

    // 无参构造函数（Firebase 通常需要）
    public Student() {}

    // 完整的构造函数
    public Student(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Getter 和 Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public String getPreferredSubject() { return preferredSubject; }
    public void setPreferredSubject(String preferredSubject) {
        this.preferredSubject = preferredSubject;
    }
}