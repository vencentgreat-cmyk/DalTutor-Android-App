package com.example.daltutor.core;

import com.example.daltutor.StudentDashboardActivity;
import com.example.daltutor.TutorDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RoleManager {

    public static final String ROLE_STUDENT = "Student";
    public static final String ROLE_TUTOR = "Tutor";
    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;

    // Constructor without firebase for testing
    public RoleManager() {
    }
    public RoleManager(FirebaseAuth firebaseAuth) {
        firebaseAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
    }

    // legacy method - kept for unit tests
    public String getUserRole(String role){
        if (role != null) {
            return role;
        } else {
            return null;
        }
    }

    public interface RoleCallback {
        void onRolesFetched(List<String> roles);
        void onError(String error);
    }

    // fetch user roles from Firebase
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

    // check if user has student role
    // legacy method - kept for unit tests
    public boolean isStudent(String role){
        return ROLE_STUDENT.equals(role);
    }

    // check if user has student role
    public boolean isStudent(List<String> roles) {
        return roles != null && roles.contains(ROLE_STUDENT);
    }

    // check if user has tutor role
    // legacy method - kept for unit tests
    public boolean isTutor(String role){
        return ROLE_TUTOR.equals(role);
    }

    // check if user has tutor role
    public boolean isTutor(List<String> roles) {
        return roles != null && roles.contains(ROLE_TUTOR);
    }

    // check if user has both roles
    public boolean hasBothRoles(List<String> roles) {
        return isStudent(roles) && isTutor(roles);
    }

    // legacy method - kept for unit tests
    public Class<?> getDashboardActivity(String role){
        if(isStudent(role)){
            return StudentDashboardActivity.class;
        } else if (isTutor(role)) {
            return TutorDashboardActivity.class;
        }
        return null;
    }

    // get all possible dashboards for a user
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