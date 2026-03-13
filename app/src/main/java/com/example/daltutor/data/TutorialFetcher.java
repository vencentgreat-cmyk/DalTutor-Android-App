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
                    TutorialSession session = snapshot.getValue(TutorialSession.class);

                    if (session != null) {
                        String tutorId = session.getCreatedBy();

                        if (tutorId != null && !tutorId.trim().isEmpty()) {
                            DatabaseReference userRef = FirebaseDatabase.getInstance()
                                    .getReference("users")
                                    .child(tutorId);

                            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                                    String realName = "Unknown Tutor";
                                    if (userSnapshot.exists()) {
                                        if (userSnapshot.hasChild("name")) {
                                            realName = userSnapshot.child("name").getValue(String.class);
                                        } else if (userSnapshot.hasChild("fullName")) {
                                            realName = userSnapshot.child("fullName").getValue(String.class);
                                        }
                                    }

                                    session.setTutorName(realName);
                                    callback.onSuccess(session);
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    session.setTutorName("Unknown Tutor");
                                    callback.onSuccess(session);
                                }
                            });
                        } else {
                            session.setTutorName("Unknown Tutor");
                            callback.onSuccess(session);
                        }
                    } else {
                        callback.onError("Failed to parse tutorial data.");
                    }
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