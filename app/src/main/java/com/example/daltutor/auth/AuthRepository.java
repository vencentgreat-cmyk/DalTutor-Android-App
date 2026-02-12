package com.example.daltutor.auth;

import com.google.firebase.auth.FirebaseUser;

public interface AuthRepository {
    interface AuthCallback {
        void onSuccess(String userId);
        void onFailure(String error);
    }

    void createUser(String email, String password, AuthCallback callback);
    void createUser(String email, String password, boolean isTutor, boolean isStudent, AuthCallback callback);
    void signIn(String email, String password, AuthCallback callback);
    void signOut();
    String getCurrentUserId();
    boolean isUserSignedIn();
}