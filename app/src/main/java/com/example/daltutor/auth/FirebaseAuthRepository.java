package com.example.daltutor.auth;

public class FirebaseAuthRepository implements AuthRepository {

    @Override
    public void createUser(String email, String password, AuthCallback callback) {
        // TODO: implement this
    }

    @Override
    public void signIn(String email, String password, AuthCallback callback) {
        // TODO: implement this
    }

    @Override
    public void signOut() {
        // TODO: implement this
    }

    @Override
    public String getCurrentUserId() {
        // TODO: implement this
        return null;
    }

    @Override
    public boolean isUserSignedIn() {
        // TODO: implement this
        return false;
    }
}