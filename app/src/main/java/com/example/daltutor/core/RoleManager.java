package com.example.daltutor.core;

import com.example.daltutor.ui.StudentDashboardActivity;
import com.example.daltutor.ui.TutorDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages user roles (Student and Tutor).
 * Handles fetching roles from Firebase and determining which dashboard
 * a user should be directed to based on their assigned roles.
 */
public class RoleManager {

    public static final String ROLE_STUDENT = "Student";
    public static final String ROLE_TUTOR = "Tutor";
    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;

    /**
     * Creates a new RoleManager and sets up connections to Firebase Authentication
     * and the Firebase Realtime Database under "users".
     */
    public RoleManager() {
        firebaseAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
    }

    /**
     * Returns the role string that was passed in.
     * <p>
     * This is a legacy method kept for backward compatibility with existing unit tests.
     *
     * @param role the role string to check (e.g. "Student" or "Tutor"), may be null
     * @return the same role string if non-null, or null if the input was null
     */
    public String getUserRole(String role){
        if (role != null) {
            return role;
        } else {
            return null;
        }
    }

    /**
     * Callback interface used to receive the result of a role fetch operation.
     */
    public interface RoleCallback {

        /**
         * Called when the user's roles have been successfully retrieved.
         *
         * @param roles a list of role strings (e.g. "Student", "Tutor") assigned to the user;
         *              will contain at least one entry
         */
        void onRolesFetched(List<String> roles);

        /**
         * Called when the role fetch operation fails for any reason.
         *
         * @param error a human-readable message describing what went wrong
         */
        void onError(String error);
    }

    /**
     * Fetches the roles assigned to the currently logged-in user from Firebase.
     * <p>
     *
     * @param callback the RoleCallback that will receive the roles or an error message
     */
    public void fetchUserRoles(RoleCallback callback) {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            callback.onError("No user logged in");
            return;
        }

        String userId = currentUser.getUid();

        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Boolean isStudent = dataSnapshot.child("isStudent").getValue(Boolean.class);
                    Boolean isTutor = dataSnapshot.child("isTutor").getValue(Boolean.class);

                    List<String> roles = new ArrayList<>();

                    if (Boolean.TRUE.equals(isStudent)) {
                        roles.add(ROLE_STUDENT);
                    }
                    if (Boolean.TRUE.equals(isTutor)) {
                        roles.add(ROLE_TUTOR);
                    }

                    if (roles.isEmpty()) {
                        callback.onError("No valid role found");
                    } else {
                        callback.onRolesFetched(roles);
                    }
                } else {
                    callback.onError("User data not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    /**
     * Checks whether the given role string represents a student.
     * <p>
     * This is a legacy method kept for backward compatibility with existing unit tests.
     *
     * @param role the role string to check
     * @return true if the role equals "Student", false otherwise
     */
    public boolean isStudent(String role){
        return ROLE_STUDENT.equals(role);
    }

    /**
     * Checks whether the given list of roles includes the Student role.
     *
     * @param roles the list of role strings assigned to a user; may be null
     * @return true if the list is non-null and contains "Student", false otherwise
     */
    public boolean isStudent(List<String> roles) {
        return roles != null && roles.contains(ROLE_STUDENT);
    }

    /**
     * Checks whether the given role string represents a tutor.
     * <p>
     * This is a legacy method kept for backward compatibility with existing unit tests.
     *
     * @param role the role string to check
     * @return true if the role equals "Tutor", false otherwise
     */
    public boolean isTutor(String role){
        return ROLE_TUTOR.equals(role);
    }

    /**
     * Checks whether the given list of roles includes the Tutor role.
     *
     * @param roles the list of role strings assigned to a user; may be null
     * @return true if the list is non-null and contains "Tutor", false otherwise
     */
    public boolean isTutor(List<String> roles) {
        return roles != null && roles.contains(ROLE_TUTOR);
    }

    /**
     * Checks whether the user has been assigned both the Student and Tutor roles.
     *
     * @param roles the list of role strings assigned to a user; may be null
     * @return true if the list contains both "Student" and "Tutor", false otherwise
     */
    public boolean hasBothRoles(List<String> roles) {
        return isStudent(roles) && isTutor(roles);
    }

    /**
     * Returns the dashboard Activity class that corresponds to the given role string.
     * <p>
     * This is a legacy method kept for backward compatibility with existing unit tests.
     * New code should use getAllDashboards(List) instead.
     *
     * @param role the role string to look up
     * @return StudentDashboardActivity.class for "Student",
     *         TutorDashboardActivity.class for "Tutor",
     *         or null if the role does not match either
     */
    public Class<?> getDashboardActivity(String role){
        if(isStudent(role)){
            return StudentDashboardActivity.class;
        } else if (isTutor(role)) {
            return TutorDashboardActivity.class;
        }
        return null;
    }

    /**
     * Returns a list of dashboard Activity classes for all roles the user holds.
     * <p>
     *
     * @param roles the list of role strings assigned to a user; may be null or empty
     * @return a list of Activity classes for each role the user has; may be empty if
     *         no matching roles are found
     */
    public List<Class<?>> getAllDashboards(List<String> roles) {
        List<Class<?>> dashboards = new ArrayList<>();
        if (isStudent(roles)) {
            dashboards.add(StudentDashboardActivity.class);
        }
        if (isTutor(roles)) {
            dashboards.add(TutorDashboardActivity.class);
        }
        return dashboards;
    }
}