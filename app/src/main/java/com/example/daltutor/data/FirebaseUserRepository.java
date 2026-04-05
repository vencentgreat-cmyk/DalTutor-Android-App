package com.example.daltutor.data;

import com.example.daltutor.model.Student;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Firebase Realtime Database implementation of UserRepository.
 */
public class FirebaseUserRepository implements UserRepository {

    private final DatabaseReference usersRef;

    /**
     * Production constructor using the default FirebaseDatabase instance.
     */
    public FirebaseUserRepository() {
        this(FirebaseDatabase.getInstance().getReference("users"));
    }

    /**
     * Testable constructor with an injected DatabaseReference.
     *
     * @param usersRef reference pointing to the "users" node
     */
    public FirebaseUserRepository(DatabaseReference usersRef) {
        this.usersRef = usersRef;
    }

    /**
     * Persists the student's current rating and rating count to Firebase.
     * Both fields are written independently; if a completionListener is provided
     * it is attached to each write.
     *
     * @param user               the student whose rating and numRating to persist
     * @param completionListener optional callback invoked on success or failure; may be null
     */
    @Override
    public void saveUserRating(Student user, DatabaseReference.CompletionListener completionListener) {
        DatabaseReference refRating    = usersRef.child(user.getId()).child("rating");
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