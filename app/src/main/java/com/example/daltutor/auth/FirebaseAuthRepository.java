package com.example.daltutor.auth;

import android.content.Context;
import com.example.daltutor.R;
import com.example.daltutor.core.CredentialValidator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Firebase-backed implementation of the AuthRepository interface.
 * Handles user authentication and user data persistence using Firebase Authentication
 * and Firebase Realtime Database.
 */
public class FirebaseAuthRepository implements AuthRepository {
    private FirebaseAuth mAuth;
    private FirebaseDatabase mDatabase;
    private Context context;

    /**
     * Constructs a FirebaseAuthRepository.
     *
     * @param firebaseAuth     FirebaseAuth instance used for authentication
     * @param firebaseDatabase FirebaseDatabase instance used for user data storage
     * @param context          Android context used for accessing string resources
     */
    public FirebaseAuthRepository(FirebaseAuth firebaseAuth, FirebaseDatabase firebaseDatabase, Context context) {
        mAuth = firebaseAuth;
        mDatabase = firebaseDatabase;
        this.context = context;
    }

    /**
     * Creates a new user account using email and password authentication.
     * Validates the email and password before attempting Firebase account creation.
     *
     * This overload is intended strictly for testing purposes. The four-parameter
     * overload that accepts role flags is preferred for production use.
     *
     * @param email    the user's email address
     * @param password the user's password
     * @param callback callback used to report success or failure
     */
    @Override
    public void createUser(String email, String password, AuthCallback callback) {
        // validate email with regex
        if (email == null || email.trim().isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_EMPTY));
            return;
        }

        if (!CredentialValidator.isValidEmail(email)) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_FORMAT));
            return;
        }

        // validate password with regex
        if (password == null || password.isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_EMPTY));
            return;
        }

        if (!CredentialValidator.isValidPassword(password)) {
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

    /**
     * Writes a new user record to the Firebase Realtime Database under the "users" node.
     * Stores the user's ID, email, role flags, and the time the account was created.
     *
     * @param userId    the Firebase UID of the newly created user
     * @param email     the user's email address
     * @param isTutor   true if the user should be assigned the tutor role
     * @param isStudent true if the user should be assigned the student role
     * @param callback  callback used to report success or failure
     */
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
                    // Atomic rollback: delete the authenticated user since database write failed
                    FirebaseUser currentUser = mAuth.getCurrentUser();
                    if (currentUser != null && currentUser.getUid().equals(userId)) {
                        currentUser.delete()
                                .addOnCompleteListener(deleteTask -> {
                                    // report the original database error regardless of delete success
                                    String errorMessage = e.getMessage() != null
                                            ? e.getMessage()
                                            : context.getString(R.string.DATABASE_WRITE_FAIL);
                                    callback.onFailure(errorMessage);
                                });
                    } else {
                        // if user doesn't exist or mismatch, just report the database error
                        String errorMessage = e.getMessage() != null
                                ? e.getMessage()
                                : context.getString(R.string.DATABASE_WRITE_FAIL);
                        callback.onFailure(errorMessage);
                    }
                });
    }

    /**
     * Creates a new user account with assigned roles (tutor and/or student).
     * Validates the email and password, then creates the Firebase Authentication account.
     * On success, the user's profile and role information are saved to the database
     * via createUserInDatabase.
     *
     * @param email     the user's email address
     * @param password  the user's password
     * @param isTutor   true if the user should be assigned the tutor role
     * @param isStudent true if the user should be assigned the student role
     * @param callback  callback used to report success or failure
     */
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

        if (!CredentialValidator.isValidEmail(email)) {
            callback.onFailure(context.getString(R.string.INVALID_EMAIL_FORMAT));
            return;
        }

        // validate password with regex
        if (password == null || password.isEmpty()) {
            callback.onFailure(context.getString(R.string.INVALID_PASSWORD_EMPTY));
            return;
        }

        if (!CredentialValidator.isValidPassword(password)) {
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

                            // create user entry in database
                            createUserInDatabase(userId, email.trim(), isTutor, isStudent, callback);
                        } else {
                            callback.onFailure(context.getString(R.string.USER_CREATION_FAIL));
                        }
                    } else {
                        // check for duplicate email error
                        Exception exception = task.getException();
                        if (exception instanceof FirebaseAuthUserCollisionException) {
                            callback.onFailure(context.getString(R.string.EMAIL_ALREADY_IN_USE));
                        } else {
                            String errorMessage = exception != null
                                    ? exception.getMessage()
                                    : context.getString(R.string.UNKNOWN_ERROR);
                            callback.onFailure(errorMessage);
                        }
                    }
                });
    }

    /**
     * Signs in an existing user using their email and password.
     * If a user is already signed in, their UID is returned immediately without
     * making another network request.
     * Reports an error if either field is empty, or if the credentials are incorrect.
     *
     * @param email    the user's email address
     * @param password the user's password
     * @param callback callback used to report success or failure
     */
    @Override
    public void signIn(String email, String password, AuthCallback callback) {
        // check for empty input fields first
        if ((email == null || email.trim().isEmpty()) || (password == null || password.isEmpty())) {
            callback.onFailure(context.getString(R.string.LOGIN_EMPTY_EMAIL_PASSWORD));
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            callback.onSuccess(currentUser.getUid());
            return;
        }

        mAuth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            callback.onSuccess(user.getUid());
                        } else {
                            callback.onFailure(context.getString(R.string.LOGIN_UNKNOWN_ERROR));
                        }
                    } else {
                        callback.onFailure(context.getString(R.string.LOGIN_INCORRECT_CREDENTIALS));
                    }
                });
    }

    /**
     * Signs out the currently authenticated user from Firebase.
     */
    @Override
    public void signOut() {
        mAuth.signOut();
    }

    /**
     * Returns the UID of the currently authenticated user.
     *
     * @return the current user's UID, or null if no user is signed in
     */
    @Override
    public String getCurrentUserId() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /**
     * Checks whether a user is currently signed in.
     *
     * @return true if a user is authenticated, false otherwise
     */
    @Override
    public boolean isUserSignedIn() {
        return mAuth.getCurrentUser() != null;
    }

}