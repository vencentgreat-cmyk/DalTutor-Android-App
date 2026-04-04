package com.example.daltutor.data;

import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class UserPreferences {
    public UserPreferences(FirebaseDatabase database, String userID) {}
    public void saveTutorPreferences(ArrayList<String> tutors) {}
    public void saveCoursePreferences(ArrayList<String> courses) {}
}
