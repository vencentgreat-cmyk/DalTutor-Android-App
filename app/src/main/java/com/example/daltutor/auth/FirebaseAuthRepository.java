package com.example.daltutor.auth;

import android.content.Context;
import com.example.daltutor.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.regex.Pattern;

public class FirebaseAuthRepository implements AuthRepository {
    private FirebaseAuth mAuth;
    private Context context;

    // email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // password must contain at least 6 characters, including at least one letter and one number
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );

    public FirebaseAuthRepository(FirebaseAuth firebaseAuth, Context context) {
        mAuth = firebaseAuth;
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