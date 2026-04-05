package com.example.daltutor.core;

import com.example.daltutor.model.Notification;
import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages in-memory notifications for students based on their preferences.
 */
public class NotificationManager {

    // In-memory storage for notifications mapped by student ID
    private Map<String, List<Notification>> studentNotifications;

    /**
     * Constructs a NotificationManager with an empty notification store.
     */
    public NotificationManager() {
        studentNotifications = new HashMap<>();
    }

    /**
     * Evaluates whether a newly posted tutorial matches a student's preferences
     * and, if so, creates a notification for them. Does nothing if notifications
     * are disabled for the student or a notification for the tutorial already exists.
     *
     * @param tutorial the tutorial that was posted
     * @param student the student to potentially notify
     */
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

    /**
     * Returns all notifications for the given student.
     *
     * @param student the student whose notifications to retrieve
     * @return a list of notifications, or an empty list if there are none
     */
    public List<Notification> getNotificationsForStudent(Student student) {
        return studentNotifications.getOrDefault(student.getId(), new ArrayList<>());
    }
}