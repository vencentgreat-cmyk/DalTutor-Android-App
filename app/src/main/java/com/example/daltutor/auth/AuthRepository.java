package com.example.daltutor.auth;

public interface AuthRepository {
    interface AuthCallback {
        void onSuccess(String userId);
        void onFailure(String error);
    }

    void createUser(String email, String password, AuthCallback callback);
    void signIn(String email, String password, AuthCallback callback);
    void signOut();
    String getCurrentUserId();
    boolean isUserSignedIn();
}