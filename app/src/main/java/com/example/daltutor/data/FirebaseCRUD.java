package com.example.daltutor.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class FirebaseCRUD {

    private final FirebaseAuth auth;

    public FirebaseCRUD(){
        auth = FirebaseAuth.getInstance();
    }

    public FirebaseUser getUserRole(){
        return auth.getCurrentUser();
    }
    public void sendPasswordResetEmail(String email) {
        auth.sendPasswordResetEmail(email);
    }


}
