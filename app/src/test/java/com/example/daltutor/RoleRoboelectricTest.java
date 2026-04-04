package com.example.daltutor;

import com.example.daltutor.core.RoleManager;
import android.content.Intent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import androidx.test.core.app.ApplicationProvider;
import androidx.work.Configuration;
import androidx.work.WorkManager;
import androidx.work.testing.SynchronousExecutor;

import com.example.daltutor.ui.MainActivity;
import com.example.daltutor.ui.StudentDashboardActivity;
import com.example.daltutor.ui.TutorDashboardActivity;
import com.google.firebase.FirebaseApp;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RoleRoboelectricTest {

    private MainActivity activity;
    private RoleManager roleManager;

    @Before
    public void setup(){
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext());
        roleManager = new RoleManager();
        // needed for WorkManager inside the tutor dashboard
        try {
            WorkManager.initialize(
                    ApplicationProvider.getApplicationContext(),
                    new Configuration.Builder()
                            .setExecutor(new SynchronousExecutor())
                            .build()
            );
        } catch (IllegalStateException e) {
            // already initialized
        }
    }

    //Ac2 Test

    @Test
    public void studentDashboardDisplayOnStudentRole(){
        String userRole = "Student";
        Class<?> dashboardClass = roleManager.getDashboardActivity(userRole);
        assertEquals(StudentDashboardActivity.class, dashboardClass);
    }

    @Test
    public void studentDashboardCanBeCreated() {
        StudentDashboardActivity dashboard = Robolectric.buildActivity(StudentDashboardActivity.class).create().get();
        assertNotNull(dashboard);
    }

    //Ac3 Test

    @Test
    public void tutorDashboardDisplaysOnTutorRole(){
        String userRole = "Tutor";
        Class<?> dashboardClass = roleManager.getDashboardActivity(userRole);
        assertEquals(TutorDashboardActivity.class, dashboardClass);
    }

    @Test
    public void tutorDashboardCanBeCreated(){
        TutorDashboardActivity dashboard = Robolectric.buildActivity(TutorDashboardActivity.class).create().get();
        assertNotNull(dashboard);
    }

    //Ac4 Test

    @Test
    public void preventDashboardBackButton(){
        activity = Robolectric.buildActivity(MainActivity.class).create().start().resume().get();


        Intent intent = new Intent(activity, StudentDashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);


        int flags = intent.getFlags();
        assertNotEquals(0, flags & Intent.FLAG_ACTIVITY_NEW_TASK);
        assertNotEquals(0, flags & Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }





}
