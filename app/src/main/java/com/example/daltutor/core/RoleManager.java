package com.example.daltutor.core;

import com.example.daltutor.StudentDashboard;
import com.example.daltutor.TutorDashboard;

public class RoleManager {

    public static final String ROLE_STUDENT = "Student";
    public static final String ROLE_TUTOR = "Tutor";

    //get the user's role
    public String getUserRole(String role){
        if (role != null) {
            return role;
        } else {
            return null;
        }
    }
    //check if student
    public boolean isStudent(String role){
        return ROLE_STUDENT.equals(role);
    }

    //get the dashboard activity
    public Class<?> getDashboardActivity(String role){
        if(isStudent(role)){
            return StudentDashboard.class;
        }
        return null;
    }


}
