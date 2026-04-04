package com.example.daltutor.data;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Firebase Realtime Database implementation for saving Student Preferences.
 */
public class FirebasePreferenceRepository {

    private final DatabaseReference usersRef;

    /**
     * Production constructor using the default FirebaseDatabase instance.
     */
    public FirebasePreferenceRepository() {
        this(FirebaseDatabase.getInstance());
    }

    /**
     * Testable constructor with an injected FirebaseDatabase instance.
     *
     * @param database the Firebase database to use
     */
    public FirebasePreferenceRepository(FirebaseDatabase database) {
        this.usersRef = database.getReference().child("users");
    }

    public interface PreferenceCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    /**
     * Updates the specific preference fields for a given user without overwriting their profile.
     *
     * @param userId     the Firebase UID of the student
     * @param subject    the preferred subject (e.g., "CSCI")
     * @param skillLevel the preferred course/skill level (e.g., "3130")
     * @param tutor      the preferred tutor's name
     * @param callback   delivers success or failure
     */
    public void savePreferences(String userId, String subject, String skillLevel, String tutor, PreferenceCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("preferredSubject", subject);
        updates.put("preferredSkillLevel", skillLevel);
        updates.put("preferredTutor", tutor);

        usersRef.child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    // New Interface for loading data
    public interface LoadPreferenceCallback {
        void onLoaded(String subject, String skillLevel, String tutor);
        void onFailure(Exception e);
    }

    /**
     * Retrieves the student's existing preferences from Firebase.
     */
    public void loadPreferences(String userId, LoadPreferenceCallback callback) {
        usersRef.child(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                String subject = task.getResult().child("preferredSubject").getValue(String.class);
                String skillLevel = task.getResult().child("preferredSkillLevel").getValue(String.class);
                String tutor = task.getResult().child("preferredTutor").getValue(String.class);

                // Return the values, or empty strings if they are null
                callback.onLoaded(
                        subject != null ? subject : "",
                        skillLevel != null ? skillLevel : "",
                        tutor != null ? tutor : ""
                );
            } else {
                callback.onFailure(task.getException());
            }
        });
    }

    /**
     * Instantly deletes a specific preference field from the database.
     * Used when the student clicks the "X" clear buttons.
     *
     * @param userId   the Firebase UID
     * @param fieldKey the exact database key to delete (e.g., "preferredSubject")
     * @param callback delivers success or failure
     */
    public void removePreferenceField(String userId, String fieldKey, PreferenceCallback callback) {
        usersRef.child(userId).child(fieldKey).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e));
    }
}