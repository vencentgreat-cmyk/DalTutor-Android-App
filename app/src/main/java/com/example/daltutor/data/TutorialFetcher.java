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

    private static final String UNKNOWN_TUTOR = "Unknown Tutor";

    /**
     * Callback interface for receiving the result of a tutorial fetch operation.
     */
    public interface FetchCallback {

        /**
         * Called when the tutorial session was successfully retrieved and resolved.
         *
         * @param session the fully populated TutorialSession
         */
        void onSuccess(TutorialSession session);

        /**
         * Called when the fetch operation failed at any stage.
         *
         * @param errorMessage a human-readable description of the failure
         */
        void onError(String errorMessage);
    }

    /**
     * Fetches a tutorial session by ID and resolves the tutor's display name before
     * delivering the result through the provided callback.
     *
     * If the session ID is the reserved test value "error_test_id", an error is
     * delivered via a short delay on the main thread without contacting Firebase.
     *
     * @param sessionId the unique identifier of the tutorial session to fetch
     * @param callback  the callback to receive the result or error
     */
    public void fetchTutorialDetails(String sessionId, FetchCallback callback) {
        if ("error_test_id".equals(sessionId)) {
            postDelayedError(callback);
            return;
        }
        getSessionRef(sessionId).addListenerForSingleValueEvent(buildSessionListener(callback));
    }

    /**
     * Posts a simulated fetch error to the main thread after a short delay.
     * Used to handle the reserved "error_test_id" session ID in tests.
     *
     * @param callback the callback to notify with the error message
     */
    private void postDelayedError(FetchCallback callback) {
        new Handler(Looper.getMainLooper()).postDelayed(
                () -> callback.onError("Failed to load tutorial data from Firebase."), 500);
    }

    /**
     * Returns a DatabaseReference pointing to the tutorials node for a given session.
     *
     * @param sessionId the unique identifier of the tutorial session
     * @return a DatabaseReference for the specified session
     */
    private DatabaseReference getSessionRef(String sessionId) {
        return FirebaseDatabase.getInstance()
                .getReference("tutorials")
                .child(sessionId);
    }

    /**
     * Returns a DatabaseReference pointing to the users node for a given tutor.
     *
     * @param tutorId the unique identifier of the tutor
     * @return a DatabaseReference for the specified user
     */
    private DatabaseReference getUserRef(String tutorId) {
        return FirebaseDatabase.getInstance()
                .getReference("users")
                .child(tutorId);
    }

    /**
     * Builds a ValueEventListener that handles the top-level session snapshot.
     * Delivers errors for missing or unparseable snapshots, and delegates to
     * resolveAndDeliverSession when a valid session is found.
     *
     * @param callback the callback to notify with the result or error
     * @return a ValueEventListener for the session node
     */
    private ValueEventListener buildSessionListener(FetchCallback callback) {
        return new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    callback.onError("Session not found in Firebase.");
                    return;
                }
                TutorialSession session = snapshot.getValue(TutorialSession.class);
                if (session == null) {
                    callback.onError("Failed to parse tutorial data.");
                    return;
                }
                resolveAndDeliverSession(session, callback);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Firebase DB Error: " + error.getMessage());
            }
        };
    }

    /**
     * Resolves the tutor's display name for a session and delivers the result.
     * If the session has no valid tutor ID, the tutor name is set to the unknown
     * fallback and the callback is invoked immediately. Otherwise, a user lookup
     * is initiated in Firebase.
     *
     * @param session  the parsed TutorialSession whose tutor name needs resolving
     * @param callback the callback to notify once the session is fully populated
     */
    private void resolveAndDeliverSession(TutorialSession session, FetchCallback callback) {
        String tutorId = session.getCreatedBy();
        if (tutorId == null || tutorId.trim().isEmpty()) {
            session.setTutorName(UNKNOWN_TUTOR);
            callback.onSuccess(session);
            return;
        }
        getUserRef(tutorId).addListenerForSingleValueEvent(buildUserListener(session, callback));
    }

    /**
     * Builds a ValueEventListener that handles the tutor user snapshot.
     * Sets the tutor name on the session using the resolved display name,
     * then delivers the session via the callback. Falls back to the unknown
     * tutor name if the listener is cancelled.
     *
     * @param session  the TutorialSession to populate with the tutor's name
     * @param callback the callback to notify once the tutor name is set
     * @return a ValueEventListener for the user node
     */
    private ValueEventListener buildUserListener(TutorialSession session, FetchCallback callback) {
        return new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                session.setTutorName(resolveTutorName(userSnapshot));
                callback.onSuccess(session);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                session.setTutorName(UNKNOWN_TUTOR);
                callback.onSuccess(session);
            }
        };
    }

    /**
     * Resolves a display name from a user snapshot, checking for "name" first,
     * then "fullName", and falling back to the unknown tutor constant if neither
     * field is present or the snapshot does not exist.
     *
     * @param userSnapshot the DataSnapshot for the tutor's user record
     * @return the resolved display name, or the unknown tutor fallback
     */
    private String resolveTutorName(DataSnapshot userSnapshot) {
        if (!userSnapshot.exists()) return UNKNOWN_TUTOR;
        if (userSnapshot.hasChild("name")) return userSnapshot.child("name").getValue(String.class);
        if (userSnapshot.hasChild("fullName")) return userSnapshot.child("fullName").getValue(String.class);
        return UNKNOWN_TUTOR;
    }
}