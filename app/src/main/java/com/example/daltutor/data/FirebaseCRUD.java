package com.example.daltutor.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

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