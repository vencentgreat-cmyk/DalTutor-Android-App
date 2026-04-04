package com.example.daltutor.data;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository handling Firebase Realtime Database operations for Student Preferences.
 * Follows the Repository Pattern to decouple UI logic from data persistence.
 */
public class FirebasePreferenceRepository {

    private final DatabaseReference usersRef;

    /**
     * Default constructor for production use.
     */
    public FirebasePreferenceRepository() {
        this(FirebaseDatabase.getInstance());
    }

    /**
     * Injected constructor for unit testing with Mockito.
     * @param database The FirebaseDatabase instance to use.
     */
    public FirebasePreferenceRepository(FirebaseDatabase database) {
        this.usersRef = database.getReference().child("users");
    }

    public interface PreferenceCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface LoadPreferenceCallback {
        void onLoaded(String subject, String skillLevel, String tutor);
        void onFailure(Exception e);
    }

    /**
     * Saves user preferences using updateChildren to avoid overwriting other profile data.
     */
    public void savePreferences(String userId, String subject, String skillLevel, String tutor, PreferenceCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("preferredSubject", subject);
        updates.put("preferredSkillLevel", skillLevel);
        updates.put("preferredTutor", tutor);

        usersRef.child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Fetches existing preferences for the specified user.
     */
    public void loadPreferences(String userId, LoadPreferenceCallback callback) {
        usersRef.child(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                String subject = task.getResult().child("preferredSubject").getValue(String.class);
                String skillLevel = task.getResult().child("preferredSkillLevel").getValue(String.class);
                String tutor = task.getResult().child("preferredTutor").getValue(String.class);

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
     * Deletes a single preference field. Essential for ET5 compliance.
     * @param fieldKey The database key (e.g., "preferredSubject").
     */
    public void removePreferenceField(String userId, String fieldKey, PreferenceCallback callback) {
        usersRef.child(userId).child(fieldKey).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }
}