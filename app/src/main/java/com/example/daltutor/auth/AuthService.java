package com.example.daltutor.auth;

public interface AuthService {
    /**
     Attempts to sign in the user.
     @param email User email
     @param password User password
     @param callback Result callback
     */
    void login(String email, String password, AuthCallback callback);

    interface AuthCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }
}