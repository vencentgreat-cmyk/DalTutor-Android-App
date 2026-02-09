package com.example.daltutor.data;

import com.google.firebase.auth.FirebaseAuth;

public class FirebaseCRUD {

    private final FirebaseAuth auth;

    public FirebaseCRUD() {
        auth = FirebaseAuth.getInstance();
    }

    public void sendPasswordResetEmail(String email) {
        auth.sendPasswordResetEmail(email);
    }
}
