package com.example.daltutor.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.example.daltutor.model.Notification;
import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class NotificationManagerTest {

    private NotificationManager notificationManager;
    private Student student;
    private Tutorial matchingTutorial;
    private Tutorial nonMatchingTutorial;

    @Before
    public void setUp() {
        notificationManager = new NotificationManager();

        student = new Student("student1", "Alice", "alice@test.com");
        student.setPreferredSubject("Math");
        student.setPreferredSkillLevel("Beginner");
        student.setNotificationsEnabled(true);

        matchingTutorial = new Tutorial();
        matchingTutorial.setId("tut_001");
        matchingTutorial.setClassSubjectCode("Math");
        matchingTutorial.setDescription("Beginner");

        nonMatchingTutorial = new Tutorial();
        nonMatchingTutorial.setId("tut_002");
        nonMatchingTutorial.setClassSubjectCode("Physics");
        nonMatchingTutorial.setDescription("Advanced");
    }

    // AC 1 — Notification is created when tutorial matches student preferences
    @Test
    public void testNotificationCreatedForMatchingTutorial() {
        notificationManager.onTutorialPosted(matchingTutorial, student);

        List<Notification> notifications = notificationManager.getNotificationsForStudent(student);
        assertEquals("Student should have 1 notification", 1, notifications.size());
        assertEquals("tut_001", notifications.get(0).getTutorialId());
    }

    // AC 1 — No notification when tutorial does not match student preferences
    @Test
    public void testNoNotificationForNonMatchingTutorial() {
        notificationManager.onTutorialPosted(nonMatchingTutorial, student);

        List<Notification> notifications = notificationManager.getNotificationsForStudent(student);
        assertTrue("Student should have no notifications", notifications.isEmpty());
    }

    // AC 3 — No notification created when student has disabled notifications
    @Test
    public void testNoNotificationWhenDisabled() {
        student.setNotificationsEnabled(false);
        notificationManager.onTutorialPosted(matchingTutorial, student);

        List<Notification> notifications = notificationManager.getNotificationsForStudent(student);
        assertTrue("Disabled student should receive no notifications", notifications.isEmpty());
    }

    // AC 4 — No duplicate notification for the same tutorial
    @Test
    public void testNoDuplicateNotification() {
        notificationManager.onTutorialPosted(matchingTutorial, student);
        notificationManager.onTutorialPosted(matchingTutorial, student); // trigger again

        List<Notification> notifications = notificationManager.getNotificationsForStudent(student);
        assertEquals("Should only have 1 notification, no duplicates", 1, notifications.size());
    }
}