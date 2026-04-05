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
        String validationError = validateCredentials(email, password);
        if (validationError != null) {
            callback.onFailure(validationError);
            return;
        }

        // create user with Firebase
        mAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        handleCreatedUser(callback);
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
        userData.put("rating", 0.0);
        userData.put("numRating", 0);

        // Write to database
        userRef.setValue(userData)
                .addOnSuccessListener(aVoid ->
                        callback.onSuccess(userId)
                )
                .addOnFailureListener(e -> handleDatabaseWriteFailure(userId, e, callback));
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

        String validationError = validateCredentials(email, password);
        if (validationError != null) {
            callback.onFailure(validationError);
            return;
        }

        // create user with Firebase
        mAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        handleCreatedUserWithRoles(email, isTutor, isStudent, callback);
                    } else {
                        handleCreateUserFailure(task.getException(), callback);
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
                        handleSignedInUser(callback);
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

    /**
     * Validates an email and password against format and strength rules.
     *
     * @param email    the email address to validate
     * @param password the password to validate
     * @return an error message string if validation fails, or null if both inputs are valid
     */
    private String validateCredentials(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            return context.getString(R.string.INVALID_EMAIL_EMPTY);
        }
        if (!CredentialValidator.isValidEmail(email)) {
            return context.getString(R.string.INVALID_EMAIL_FORMAT);
        }
        if (password == null || password.isEmpty()) {
            return context.getString(R.string.INVALID_PASSWORD_EMPTY);
        }
        if (!CredentialValidator.isValidPassword(password)) {
            return context.getString(R.string.INVALID_PASSWORD_STRENGTH);
        }
        return null;
    }

    /**
     * Resolves the current Firebase user after a successful account creation and reports
     * success or failure to the callback.
     *
     * @param callback callback used to report success or failure
     */
    private void handleCreatedUser(AuthCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            callback.onSuccess(user.getUid());
        } else {
            callback.onFailure(context.getString(R.string.USER_CREATION_FAIL));
        }
    }

    /**
     * Resolves the current Firebase user after a successful account creation and
     * proceeds to persist the user's role data in the database.
     *
     * @param email     the user's email address
     * @param isTutor   true if the user should be assigned the tutor role
     * @param isStudent true if the user should be assigned the student role
     * @param callback  callback used to report success or failure
     */
    private void handleCreatedUserWithRoles(String email, boolean isTutor, boolean isStudent, AuthCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            createUserInDatabase(user.getUid(), email.trim(), isTutor, isStudent, callback);
        } else {
            callback.onFailure(context.getString(R.string.USER_CREATION_FAIL));
        }
    }

    /**
     * Maps a Firebase account creation exception to the appropriate error message
     * and reports it to the callback.
     *
     * @param exception the exception thrown by the Firebase task, or null
     * @param callback  callback used to report the failure
     */
    private void handleCreateUserFailure(Exception exception, AuthCallback callback) {
        if (exception instanceof FirebaseAuthUserCollisionException) {
            callback.onFailure(context.getString(R.string.EMAIL_ALREADY_IN_USE));
        } else {
            String errorMessage = exception != null
                    ? exception.getMessage()
                    : context.getString(R.string.UNKNOWN_ERROR);
            callback.onFailure(errorMessage);
        }
    }

    /**
     * Resolves the current Firebase user after a successful sign-in and reports
     * success or failure to the callback.
     *
     * @param callback callback used to report success or failure
     */
    private void handleSignedInUser(AuthCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            callback.onSuccess(user.getUid());
        } else {
            callback.onFailure(context.getString(R.string.LOGIN_UNKNOWN_ERROR));
        }
    }

    /**
     * Handles a database write failure by performing an atomic rollback of the
     * Firebase Authentication account for the given user ID, then reporting the
     * original database error to the callback.
     *
     * @param userId   the UID of the account to roll back
     * @param e        the exception from the failed database write
     * @param callback callback used to report the failure
     */
    private void handleDatabaseWriteFailure(String userId, Exception e, AuthCallback callback) {
        // Atomic rollback: delete the authenticated user since database write failed
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String errorMessage = e.getMessage() != null
                ? e.getMessage()
                : context.getString(R.string.DATABASE_WRITE_FAIL);

        if (currentUser != null && currentUser.getUid().equals(userId)) {
            currentUser.delete()
                    .addOnCompleteListener(deleteTask ->
                        // report the original database error regardless of delete success
                        callback.onFailure(errorMessage)
                    );
        } else {
            // if user doesn't exist or mismatch, just report the database error
            callback.onFailure(errorMessage);
        }
    }

}