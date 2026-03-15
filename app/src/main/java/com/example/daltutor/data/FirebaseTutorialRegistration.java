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
 * Registers a user to a tutorial session stored in the Firebase Realtime Database.
 */
public class FirebaseTutorialRegistration implements TutorialRegistration {
    private final DatabaseReference tutorialRef;
    private final String userID;

    /**
     * @param database   the Firebase database instance
     * @param tutorialID the ID of the tutorial to register for
     * @param userID     the UID of the user registering
     */
    public FirebaseTutorialRegistration(FirebaseDatabase database, String tutorialID, String userID) {
        if (tutorialID == null) throw new IllegalArgumentException("Tutorial ID required");
        this.tutorialRef = database.getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
    }

    /**
     * Initiates registration by checking tutorial capacity.
     */
    @Override
    public void register() {
        getTutorialCapacity();
    }

    /**
     * Reads the tutorial's maxCapacity and registeredUsers list, then registers
     * the user if the tutorial has capacity and they aren't already registered.
     */
    @Override
    public void getTutorialCapacity() {
        tutorialRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer maxCapacity = snapshot.child("maxCapacity").getValue(Integer.class);
                DataSnapshot registeredSnapshot = snapshot.child("registeredUsers");

                List<String> registeredUsers = new ArrayList<>();
                for (DataSnapshot userSnapshot : registeredSnapshot.getChildren()) {
                    String uid = userSnapshot.getValue(String.class);
                    if (uid != null) registeredUsers.add(uid);
                }

                boolean isFull = maxCapacity != null && registeredUsers.size() >= maxCapacity;
                boolean alreadyRegistered = registeredUsers.contains(userID);

                if (!isFull && !alreadyRegistered) {
                    registeredUsers.add(userID);
                    tutorialRef.child("registeredUsers").setValue(registeredUsers);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}