package com.example.daltutor.data;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Firebase implementation of TutorialRegistration.
 * Checks capacity and existing enrollment before writing to the database.
 */
public class FirebaseTutorialRegistration implements TutorialRegistration {

    public enum Result { SUCCESS, CAN_REGISTER, ALREADY_REGISTERED, TUTORIAL_FULL, ERROR }

    public interface Callback {
        void onResult(Result result);
    }

    private final DatabaseReference tutorialRef;
    private final String userID;
    private final Callback callback;

    /**
     * @param database   FirebaseDatabase instance used to build the tutorial reference
     * @param tutorialID unique identifier of the tutorial node in the database
     * @param userID     unique identifier of the user to register
     * @param callback   receives the outcome of the registration attempt
     */
    public FirebaseTutorialRegistration(
            @NonNull FirebaseDatabase database,
            @NonNull String tutorialID,
            @NonNull String userID,
            @NonNull Callback callback) {
        if (tutorialID.isEmpty()) throw new IllegalArgumentException("Tutorial ID must not be empty");
        if (userID.isEmpty()) throw new IllegalArgumentException("User ID must not be empty");

        this.tutorialRef = database.getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
        this.callback = callback;
    }

    /**
     * Reads current enrollment and capacity, then registers the user if space is available.
     */
    @Override
    public void register() {
        fetchEnrollment(snapshot -> {
            if (snapshot.alreadyRegistered) {
                callback.onResult(Result.ALREADY_REGISTERED);
                return;
            }
            if (snapshot.isFull) {
                callback.onResult(Result.TUTORIAL_FULL);
                return;
            }
            snapshot.registeredUsers.add(userID);
            tutorialRef.child("registeredUsers").setValue(snapshot.registeredUsers)
                    .addOnSuccessListener(unused -> callback.onResult(Result.SUCCESS))
                    .addOnFailureListener(e -> callback.onResult(Result.ERROR));
        });
    }

    /**
     * Checks whether the user can register without writing to the database.
     */
    @Override
    public void canRegister() {
        fetchEnrollment(snapshot -> {
            if (snapshot.alreadyRegistered) {
                callback.onResult(Result.ALREADY_REGISTERED);
            } else if (snapshot.isFull) {
                callback.onResult(Result.TUTORIAL_FULL);
            } else {
                callback.onResult(Result.CAN_REGISTER);
            }
        });
    }

    // --- Private helpers ---

    private interface EnrollmentCallback {
        void onFetched(EnrollmentSnapshot snapshot);
    }

    private static class EnrollmentSnapshot {
        final List<String> registeredUsers;
        final boolean isFull;
        final boolean alreadyRegistered;

        EnrollmentSnapshot(List<String> registeredUsers, boolean isFull, boolean alreadyRegistered) {
            this.registeredUsers = registeredUsers;
            this.isFull = isFull;
            this.alreadyRegistered = alreadyRegistered;
        }
    }

    private void fetchEnrollment(EnrollmentCallback enrollmentCallback) {
        tutorialRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer maxCapacity = snapshot.child("maxCapacity").getValue(Integer.class);

                List<String> registeredUsers = new ArrayList<>();
                for (DataSnapshot userSnapshot : snapshot.child("registeredUsers").getChildren()) {
                    String uid = userSnapshot.getValue(String.class);
                    if (uid != null) registeredUsers.add(uid);
                }

                boolean isFull = maxCapacity != null && registeredUsers.size() >= maxCapacity;
                boolean alreadyRegistered = registeredUsers.contains(userID);

                enrollmentCallback.onFetched(new EnrollmentSnapshot(registeredUsers, isFull, alreadyRegistered));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResult(Result.ERROR);
            }
        });
    }
}