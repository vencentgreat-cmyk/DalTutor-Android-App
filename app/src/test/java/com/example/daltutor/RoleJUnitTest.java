package com.example.daltutor;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.example.daltutor.core.RoleManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;


@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RoleJUnitTest {

    @Mock
    private FirebaseUser mockUser;

    @Mock
    private DatabaseReference mockDatabase;

    private RoleManager roleManager;

    @Before
    public void setup(){
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext());
        MockitoAnnotations.openMocks(this);
        roleManager = new RoleManager();
    }

    //Ac1 Tests

    @Test
    public void checkUserRoleIsStudent(){
        String expect = "Student";
        String userRole = roleManager.getUserRole("Student");
        assertEquals(expect, userRole);
    }

    @Test
    public void checkUserRoleIsTutor(){
        String expect = "Tutor";
        String userRole = roleManager.getUserRole("Tutor");
        assertEquals(expect, userRole);
    }

    @Test
    public void studentRoleReturnsTrue(){
        assertTrue(roleManager.isStudent("Student"));
    }


    @Test
    public void studentRoleReturnsFalse(){
        assertFalse(roleManager.isStudent("Tutor"));
    }


    @Test
    public void tutorRoleReturnsTrue(){
        assertTrue(roleManager.isTutor("Tutor"));
    }

    @Test
    public void tutorRoleReturnsFalse(){
        assertFalse(roleManager.isTutor("Student"));
    }

    @Test
    public void testNullRole(){
        String userRole = roleManager.getUserRole(null);
        assertEquals(null, userRole);
    }

}
