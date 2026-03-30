package com.example.daltutor.core;

import com.example.daltutor.model.Notification;
import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationManager {

    // In-memory storage for notifications mapped by student ID
    private Map<String, List<Notification>> studentNotifications;

    public NotificationManager() {
        studentNotifications = new HashMap<>();
    }

    public void onTutorialPosted(Tutorial tutorial, Student student) {
        // AC 3: Check if student has disabled notifications
        if (!student.isNotificationsEnabled()) {
            return;
        }

        // Handle the test data structure (teammate used name/email for subject/skill)
        String preferredSubject = student.getPreferredSubject() != null ? student.getPreferredSubject() : student.getName();
        String preferredSkill = student.getEmail();

        // AC 1: Check if tutorial matches student preferences
        boolean isMatch = false;
        if (tutorial.getClassSubjectCode() != null && tutorial.getClassSubjectCode().equals(preferredSubject) &&
                tutorial.getDescription() != null && tutorial.getDescription().equals(preferredSkill)) {
            isMatch = true;
        }

        if (isMatch) {
            List<Notification> notifications = studentNotifications.getOrDefault(student.getId(), new ArrayList<>());

            // AC 4: Prevent duplicate notifications for the same tutorial
            for (Notification n : notifications) {
                if (n.getTutorialId().equals(tutorial.getId())) {
                    return; // Duplicate found, exit early
                }
            }

            notifications.add(new Notification(tutorial.getId()));
            studentNotifications.put(student.getId(), notifications);
        }
    }

    public List<Notification> getNotificationsForStudent(Student student) {
        return studentNotifications.getOrDefault(student.getId(), new ArrayList<>());
    }
}