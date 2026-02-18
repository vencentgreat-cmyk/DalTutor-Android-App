package com.example.daltutor.data;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

/**
 * Provides access to Firebase Authentication for database operations
 * that require knowledge of the currently signed-in user.
 */
public class FirebaseCRUD {

    private final FirebaseAuth auth;

    /**
     * Constructs a FirebaseCRUD instance and connects it to
     * the Firebase Authentication service.
     */
    public FirebaseCRUD() {
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Returns the currently signed-in Firebase user.
     *
     * @return the currently authenticated FirebaseUser, or null if no user is signed in
     */
    public FirebaseUser getUserRole() {
        return auth.getCurrentUser();
    }
}