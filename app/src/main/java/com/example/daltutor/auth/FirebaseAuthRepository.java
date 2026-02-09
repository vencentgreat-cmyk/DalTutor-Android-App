package com.example.daltutor.auth;

import android.content.Context;

import com.example.daltutor.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class FirebaseAuthRepository implements AuthRepository {
    private FirebaseAuth mAuth;
    private FirebaseDatabase mDatabase;
    private Context context;


    // email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // password must contain at least 6 characters, including at least one letter and one number
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );

    public FirebaseAuthRepository(FirebaseAuth firebaseAuth, FirebaseDatabase firebaseDatabase, Context context) {
        mAuth = firebaseAuth;
        mDatabase = firebaseDatabase;
        this.context = context;
    }

    @Override
    public void createUser(String email, String password, AuthCallback callback) {
        // validate email with regex
        if (email == null || email.trim().isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_EMPTY));
            return;
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_FORMAT));
            return;
        }

        // validate password with regex
        if (password == null || password.isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_EMPTY));
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_STRENGTH));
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
                            callback.onFailure(context.getString(R.string.USER_CREATION_FAIL));
                        }
                    } else {
                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : context.getString(R.string.UNKNOWN_ERROR);
                        callback.onFailure(errorMessage);
                    }
                });
    }

    private void createUserInDatabase(String userId, String email, boolean isTutor, boolean isStudent, AuthCallback callback) {
        DatabaseReference usersRef = mDatabase.getReference("users");
        DatabaseReference userRef = usersRef.child(userId);

        // Create user data map
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);
        userData.put("email", email);
        userData.put("isTutor", isTutor);
        userData.put("isStudent", isStudent);
        userData.put("createdAt", System.currentTimeMillis());

        // Write to database
        userRef.setValue(userData)
                .addOnSuccessListener(aVoid -> {
                    callback.onSuccess(userId);
                })
                .addOnFailureListener(e -> {
                    String errorMessage = e.getMessage() != null
                            ? e.getMessage()
                            : context.getString(R.string.DATABASE_WRITE_FAIL);
                    callback.onFailure(errorMessage);
                });
    }

    @Override
    public void createUser(String email, String password, boolean isTutor, boolean isStudent, AuthCallback callback) {
        // validate that user must be at least one role
        if (!isTutor && !isStudent) {
            callback.onFailure("User must be either a tutor or student (or both)");
            return;
        }

        // validate email with regex
        if (email == null || email.trim().isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_EMPTY));
            return;
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_FORMAT));
            return;
        }

        // validate password with regex
        if (password == null || password.isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_EMPTY));
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_STRENGTH));
            return;
        }

        // create user with Firebase
        mAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();

                            // Create user entry in database
                            createUserInDatabase(userId, email.trim(), isTutor, isStudent, callback);
                        } else {
                            callback.onFailure(context.getString(R.string.USER_CREATION_FAIL));
                        }
                    } else {
                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : context.getString(R.string.UNKNOWN_ERROR);
                        callback.onFailure(errorMessage);
                    }
                });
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