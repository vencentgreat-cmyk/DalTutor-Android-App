package com.example.daltutor.data;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FirebaseTutorialRegistration implements TutorialRegistration {
    private final DatabaseReference tutorialRef;
    private final String userID;

    public FirebaseTutorialRegistration(FirebaseDatabase database, String tutorialID, String userID) {
        if (tutorialID == null) throw new IllegalArgumentException("Tutorial ID required");
        this.tutorialRef = database.getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
    }

    @Override
    public void register() {
        getTutorialCapacity();
    }

    /**
     * Implements the required interface method.
     * Fetches capacity and current enrollment to determine if registration can proceed.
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