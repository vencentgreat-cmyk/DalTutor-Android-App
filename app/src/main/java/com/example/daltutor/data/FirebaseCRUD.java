package com.example.daltutor.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class FirebaseCRUD {

    private final FirebaseAuth auth;
    private final DatabaseReference database;

    public FirebaseCRUD(){
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
    }

    public FirebaseUser getUserRole(){
        return auth.getCurrentUser();
    }
    public void sendPasswordResetEmail(String email) {
        auth.sendPasswordResetEmail(email);
    }

    /**
     * Checks if a user with the given email exists in the users table
     * @param email The email to check
     * @param callback Callback to handle the result
     */
    public void checkUserExists(String email, UserExistsCallback callback) {
        Query query = database.child("users")
                .orderByChild("email")
                .equalTo(email);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                callback.onResult(dataSnapshot.exists(), null);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onResult(false, databaseError.toException());
            }
        });
    }

    /**
     * Callback interface for user existence check
     */
    public interface UserExistsCallback {
        void onResult(boolean exists, Exception error);
    }
}
