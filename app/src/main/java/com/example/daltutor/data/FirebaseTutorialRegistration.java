package com.example.daltutor.data;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Firebase implementation of TutorialRegistration that registers a user for a tutorial
 * by checking capacity against current enrollment before writing to the database.
 */
public class FirebaseTutorialRegistration implements TutorialRegistration {
    private final DatabaseReference tutorialRef;
    private final String userID;

    /**
     * @param database the FirebaseDatabase instance used to build the tutorial reference
     * @param tutorialID the unique identifier of the tutorial node in the database
     * @param userID the unique identifier of the user to register
     */
    public FirebaseTutorialRegistration(FirebaseDatabase database, String tutorialID, String userID) {
        if (tutorialID == null) throw new IllegalArgumentException("Tutorial ID required");
        this.tutorialRef = database.getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
    }

    /**
     * Initiates the registration process for the user by checking tutorial capacity.
     */
    @Override
    public void register() {
        getTutorialCapacity();
    }

    /**
     * Fetches the tutorial's capacity and current enrollment count from Firebase.
     * If space is available, registers the user under the tutorial's registeredUsers node.
     */
    @Override
    public void getTutorialCapacity() {
        tutorialRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer capacity = snapshot.child("capacity").getValue(Integer.class);
                long currentCount = snapshot.child("registeredUsers").getChildrenCount();

                if (capacity != null && currentCount < capacity) {
                    tutorialRef.child("registeredUsers").child(userID).setValue(true);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}