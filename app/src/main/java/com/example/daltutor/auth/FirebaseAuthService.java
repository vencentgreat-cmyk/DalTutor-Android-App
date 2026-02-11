package com.example.daltutor.auth;
import com.example.daltutor.auth.AuthService.AuthCallback;

import com.google.firebase.auth.FirebaseAuth;

public class FirebaseAuthService implements AuthService {
    private final FirebaseAuth auth;

    public FirebaseAuthService() {
        this(FirebaseAuth.getInstance());
    }

    public FirebaseAuthService(FirebaseAuth auth) {
        this.auth = auth;
    }

    @Override
    public void login(String email, String password, AuthService.AuthCallback callback) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

}
