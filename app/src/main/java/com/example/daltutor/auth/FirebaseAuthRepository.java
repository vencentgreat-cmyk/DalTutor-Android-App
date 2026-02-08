package com.example.daltutor.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.regex.Pattern;

public class FirebaseAuthRepository implements AuthRepository {
    private FirebaseAuth mAuth;

    // email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // password must contain at least 6 characters, including at least one letter and one number
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );

    public FirebaseAuthRepository(FirebaseAuth firebaseAuth) {
        mAuth = firebaseAuth;
    }

    @Override
    public void createUser(String email, String password, AuthCallback callback) {
        // validate email with regex
        if (email == null || email.trim().isEmpty()) {
            callback.onFailure("Email cannot be empty");
            return;
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            callback.onFailure("Invalid email format");
            return;
        }

        // validate password with regex
        if (password == null || password.isEmpty()) {
            callback.onFailure("Password cannot be empty");
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            callback.onFailure("Password must be at least 6 characters and contain at least one letter and one number");
            return;
        }

        // create user with Firebase
        mAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            callback.onSuccess(user.getUid());
                        } else {
                            callback.onFailure("User creation failed");
                        }
                    } else {
                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";
                        callback.onFailure(errorMessage);
                    }
                });
    }

    @Override
    public void createUser(String email, String password, boolean isTutor, boolean isStudent, AuthCallback callback) {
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
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    @Override
    public boolean isUserSignedIn() {
        return mAuth.getCurrentUser() != null;
    }
}