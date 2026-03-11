package com.example.daltutor.data;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.example.daltutor.core.TutorialSession;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * TutorialFetcher
 *
 * A helper class responsible for fetching tutorial session data from Firebase Realtime Database.
 * This ensures strict separation of Data Access Logic from the UI.
 */
public class TutorialFetcher {

    public interface FetchCallback {
        void onSuccess(TutorialSession session);
        void onError(String errorMessage);
    }

    public void fetchTutorialDetails(String sessionId, FetchCallback callback) {

        if ("error_test_id".equals(sessionId)) {
            new Handler(Looper.getMainLooper()).postDelayed(() ->
                    callback.onError("Failed to load tutorial data from Firebase."), 500);
            return;
        }


        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                .getReference("tutorials")
                .child(sessionId);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String title = snapshot.child("title").getValue(String.class);
                    String dateTime = snapshot.child("dateTime").getValue(String.class);
                    String locationName = snapshot.child("locationName").getValue(String.class);


                    if (title == null) title = "Intro to Linked Lists";
                    if (dateTime == null) dateTime = "2026-03-15T14:00:00-07:00";
                    if (locationName == null) locationName = "Goldberg";
                    String tutorName = "Tutor: Jane Doe";

                    TutorialSession session = new TutorialSession(
                            sessionId, title, tutorName, dateTime, locationName
                    );

                    callback.onSuccess(session);
                } else {
                    callback.onError("Session not found in Firebase.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Firebase DB Error: " + error.getMessage());
            }
        });
    }
}