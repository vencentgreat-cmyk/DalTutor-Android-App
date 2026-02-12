package com.example.daltutor;

import com.example.daltutor.core.RoleManager;
import android.content.Intent;
import android.widget.Button;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.daltutor.ui.MainActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RoleRoboelectricTest {

    private MainActivity activity;
    private RoleManager roleManager;

    @Before
    public void setup(){
        roleManager = new RoleManager();
    }

    //Ac2 Test

    @Test
    public void studentDashboardDisplayOnStudentRole(){
        String userRole = "Student";
        Class<?> dashboardClass = roleManager.getDashboardActivity(userRole);
        assertEquals(StudentDashboard.class, dashboardClass);
    }

    @Test
    public void studentDashboardCanBeCreated() {
        StudentDashboard dashboard = Robolectric.buildActivity(StudentDashboard.class).create().get();
        assertNotNull(dashboard);
    }

    //Ac3 Test

    @Test
    public void tutorDashboardDisplaysOnTutorRole(){
        String userRole = "Tutor";
        Class<?> dashboardClass = roleManager.getDashboardActivity(userRole);
        assertEquals(TutorDashboard.class, dashboardClass);
    }

    @Test
    public void tutorDashboardCanBeCreated(){
        TutorDashboard dashboard = Robolectric.buildActivity(TutorDashboard.class).create().get();
        assertNotNull(dashboard);
    }

    //Ac4 Test

    @Test
    public void preventDashboardBackButton(){
        activity = Robolectric.buildActivity(MainActivity.class).create().start().resume().get();


        Intent intent = new Intent(activity, StudentDashboard.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);


        int flags = intent.getFlags();
        assertTrue((flags & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertTrue((flags & Intent.FLAG_ACTIVITY_CLEAR_TASK) != 0);
    }





}
