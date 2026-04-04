package com.example.daltutor.data;

import com.example.daltutor.model.Student;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseUserRepository implements UserRepository{

    private final DatabaseReference usersRef;

    public FirebaseUserRepository() {
        this(FirebaseDatabase.getInstance().getReference("users"));
    }


    public FirebaseUserRepository(DatabaseReference usersRef) {
        this.usersRef = usersRef;
    }

    @Override
    public void saveUserRating(Student user, DatabaseReference.CompletionListener completionListener) {
        DatabaseReference refRating = usersRef.child(user.getId()).child("rating");
        DatabaseReference refNumRating = usersRef.child(user.getId()).child("numRating");
        if (completionListener != null) {
            refRating.setValue(user.getRating(), completionListener);
            refNumRating.setValue(user.getNumRating(), completionListener);
        } else {
            refRating.setValue(user.getRating());
            refNumRating.setValue(user.getNumRating());
        }
    }
}
