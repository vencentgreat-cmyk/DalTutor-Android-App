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
        if (!student.isNotificationsEnabled()) {
            return;
        }

        String preferredSubject = student.getPreferredSubject();
        String preferredSkill = student.getPreferredSkillLevel();

        boolean isMatch = preferredSubject != null
                && tutorial.getClassSubjectCode() != null
                && tutorial.getClassSubjectCode().equals(preferredSubject)
                && (preferredSkill == null
                || tutorial.getDescription() == null
                || tutorial.getDescription().equals(preferredSkill));

        if (isMatch) {
            List<Notification> notifications = studentNotifications
                    .getOrDefault(student.getId(), new ArrayList<>());

            for (Notification n : notifications) {
                if (n.getTutorialId().equals(tutorial.getId())) {
                    return;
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