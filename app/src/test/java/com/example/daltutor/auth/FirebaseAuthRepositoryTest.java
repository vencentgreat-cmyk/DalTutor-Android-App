package com.example.daltutor.auth;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class FirebaseAuthRepositoryTest {
    private FirebaseAuthRepository repository;
    private String testEmail;
    private String testPassword;
    private boolean callbackWasCalled;
    private String callbackResult;

    @Before
    public void setUp() {
        repository = new FirebaseAuthRepository();
        testEmail = "test@example.com";
        testPassword = "password123";
        callbackWasCalled = false;
        callbackResult = null;
    }

    @Test
    public void testImproperEmailShouldFail() {
        repository.createUser("", testPassword, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = "success";
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = "failure";
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should fail with empty email", "failure", callbackResult);
    }

    @Test
    public void testWeakPasswordShouldFail() {
        repository.createUser(testEmail, "12345", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = "success";
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = "failure";
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should fail with short password", "failure", callbackResult);
    }

    @Test
    public void testGetCurrentUserIdWhenNoUser() {
        String userId = repository.getCurrentUserId();
        assertNull("Should return null when no user is signed in", userId);
    }

    @Test
    public void testIsUserSignedInWhenNoUser() {
        boolean isSignedIn = repository.isUserSignedIn();
        assertFalse("Should return false when no user is signed in", isSignedIn);
    }

    @Test
    public void testSignOutDoesNotCrash() {
        // just make sure it doesn't throw an exception
        repository.signOut();
        // if we get here, the test passed
        assertTrue(true);
    }
}