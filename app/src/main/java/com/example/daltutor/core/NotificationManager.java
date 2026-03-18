package com.example.daltutor.core;

import com.example.daltutor.model.Notification;
import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;

import java.util.ArrayList;
import java.util.List;

public class NotificationManager {

    public NotificationManager() {
    }

    public void onTutorialPosted(Tutorial tutorial, Student student) {
        // TODO for teammate: Implement matching logic and create notification
    }

    public List<Notification> getNotificationsForStudent(Student student) {
        // TODO for teammate: Implement logic to retrieve notifications
        return new ArrayList<>();
    }
}