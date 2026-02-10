package com.example.daltutor.auth;

import static org.junit.Assert.*;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class FirebaseAuthRepositoryInstrumentedTest {

    private FirebaseAuthRepository repository;
    private FirebaseAuth firebaseAuth;
    private FirebaseDatabase firebaseDatabase;
    private String testUserId;

    @Before
    public void setUp() {
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseDatabase = FirebaseDatabase.getInstance();
        Context context = ApplicationProvider.getApplicationContext();
        repository = new FirebaseAuthRepository(firebaseAuth, firebaseDatabase, context);

        // sign out any existing user
        firebaseAuth.signOut();
        testUserId = null;
    }

    @After
    public void tearDown() throws InterruptedException {
        if (testUserId != null) {
            CountDownLatch latch = new CountDownLatch(1);

            // clear user from database
            DatabaseReference userRef = firebaseDatabase.getReference("users").child(testUserId);
            userRef.removeValue().addOnCompleteListener(task -> {
                // clear user from auth
                if (firebaseAuth.getCurrentUser() != null) {
                    firebaseAuth.getCurrentUser().delete().addOnCompleteListener(deleteTask -> {
                        latch.countDown();
                    });
                } else {
                    latch.countDown();
                }
            });

            latch.await(10, TimeUnit.SECONDS);
        }

        firebaseAuth.signOut();
    }

    @Test
    public void testCreateStudentUser() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] resultUserId = {null};

        String testEmail = "teststudent" + System.currentTimeMillis() + "@example.com";
        String testPassword = "password123";

        repository.createUser(testEmail, testPassword, false, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                resultUserId[0] = userId;
                testUserId = userId;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                latch.countDown();
            }
        });

        // wait for async operation to complete
        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertTrue("User creation should succeed", success[0]);
        assertNotNull("User ID should not be null", resultUserId[0]);

        // verify user's signed in
        assertTrue("User should be signed in", repository.isUserSignedIn());
        assertEquals("Current user ID should match", resultUserId[0], repository.getCurrentUserId());

        verifyDatabaseEntry(resultUserId[0], testEmail, false, true);
    }

    @Test
    public void testCreateTutorUser() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] resultUserId = {null};

        String testEmail = "testtutor" + System.currentTimeMillis() + "@example.com";
        String testPassword = "password123";

        repository.createUser(testEmail, testPassword, true, false, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                resultUserId[0] = userId;
                testUserId = userId;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertTrue("User creation should succeed", success[0]);
        assertNotNull("User ID should not be null", resultUserId[0]);

        verifyDatabaseEntry(resultUserId[0], testEmail, true, false);
    }

    @Test
    public void testCreateUserWithBothRoles() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] resultUserId = {null};

        String testEmail = "testboth" + System.currentTimeMillis() + "@example.com";
        String testPassword = "password123";

        repository.createUser(testEmail, testPassword, true, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                resultUserId[0] = userId;
                testUserId = userId;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertTrue("User creation should succeed", success[0]);

        // Verify database entry
        verifyDatabaseEntry(resultUserId[0], testEmail, true, true);
    }

    @Test
    public void testCreateUserWithInvalidEmail() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] errorMessage = {null};

        repository.createUser("invalidemail", "password123", false, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                errorMessage[0] = error;
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertFalse("User creation should fail", success[0]);
        assertNotNull("Error message should not be null", errorMessage[0]);
    }

    @Test
    public void testCreateUserWithWeakPassword() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] errorMessage = {null};

        String testEmail = "test" + System.currentTimeMillis() + "@example.com";

        repository.createUser(testEmail, "12345", false, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                testUserId = userId;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                errorMessage[0] = error;
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertFalse("User creation should fail", success[0]);
        assertNotNull("Error message should not be null", errorMessage[0]);
    }

    @Test
    public void testCreateUserWithoutRole() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] success = {false};
        final String[] errorMessage = {null};

        String testEmail = "test" + System.currentTimeMillis() + "@example.com";

        repository.createUser(testEmail, "password123", false, false, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                success[0] = true;
                testUserId = userId;
                latch.countDown();
            }

            @Override
            public void onFailure(String error) {
                success[0] = false;
                errorMessage[0] = error;
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Operation should complete within 10 seconds", completed);
        assertFalse("User creation should fail", success[0]);
        assertTrue("Error should mention role requirement",
                errorMessage[0].contains("tutor or student"));
    }

    private void verifyDatabaseEntry(String userId, String email, boolean isTutor, boolean isStudent) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] found = {false};

        DatabaseReference userRef = firebaseDatabase.getReference("users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    assertEquals("Email should match", email, dataSnapshot.child("email").getValue(String.class));
                    assertEquals("User ID should match", userId, dataSnapshot.child("userId").getValue(String.class));
                    assertEquals("isTutor should match", isTutor, dataSnapshot.child("isTutor").getValue(Boolean.class));
                    assertEquals("isStudent should match", isStudent, dataSnapshot.child("isStudent").getValue(Boolean.class));
                    assertNotNull("createdAt should exist", dataSnapshot.child("createdAt").getValue());
                    found[0] = true;
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue("Database read should complete within 10 seconds", completed);
        assertTrue("User data should exist in database", found[0]);
    }
}