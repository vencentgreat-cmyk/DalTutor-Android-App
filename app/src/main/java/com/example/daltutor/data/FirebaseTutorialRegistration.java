package com.example.daltutor.data;

import androidx.annotation.NonNull;

import com.example.daltutor.core.TutorialValidator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class FirebaseTutorialRegistration implements TutorialRegistration {
    private final DatabaseReference tutorialRef;
    private final String userID;
    private int registrationCapacity;
    private int registrationCurrent;

    public FirebaseTutorialRegistration(String tutorialID, String userID) {
        this(FirebaseDatabase.getInstance(), tutorialID, userID);
    }

    public FirebaseTutorialRegistration(FirebaseDatabase database, String tutorialID, String userID) {
        this.tutorialRef = database.getReference().child("tutorials").child(tutorialID);
        this.userID = userID;
    }

    public void register() {
        getTutorialCapacity();
        if (registrationCurrent < registrationCapacity) {
            // TODO: Add user to the tutorial on Firebase
        }
    }

    public void getTutorialCapacity() {
        registrationCapacity = Integer.parseInt(tutorialRef.child("capacity").toString());
        tutorialRef.child("registeredUsers").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                registrationCurrent = (int)dataSnapshot.getChildrenCount();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // TODO: Handle error
            }
        });
    }
}
