package com.example.daltutor.auth;

import com.google.firebase.auth.FirebaseAuth;
import android.content.Context;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FirebaseAuthRepositoryTest {
    @Mock
    private FirebaseAuth mockAuth;
    @Mock
    private Context mockContext;
    private FirebaseAuthRepository repository;
    private String testEmail;
    private String testPassword;
    private boolean callbackWasCalled;
    private String callbackResult;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new FirebaseAuthRepository(mockAuth, mockContext);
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

        // verify Firebase was never called
        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testInvalidEmailFormatShouldFail() {
        repository.createUser("notanemail", testPassword, new AuthRepository.AuthCallback() {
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
        assertEquals("Should fail with invalid email format", "failure", callbackResult);

        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testWeakPasswordShouldFail() {
        // password too short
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

        // verify Firebase was never called
        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testPasswordWithoutNumberShouldFail() {
        callbackWasCalled = false;
        callbackResult = null;

        // password has no numbers
        repository.createUser(testEmail, "password", new AuthRepository.AuthCallback() {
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
        assertEquals("Should fail with password lacking numbers", "failure", callbackResult);

        // verify Firebase was never called
        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testGetCurrentUserIdWhenNoUser() {
        when(mockAuth.getCurrentUser()).thenReturn(null);

        String userId = repository.getCurrentUserId();
        assertNull("Should return null when no user is signed in", userId);
    }

    @Test
    public void testIsUserSignedInWhenNoUser() {
        when(mockAuth.getCurrentUser()).thenReturn(null);

        boolean isSignedIn = repository.isUserSignedIn();
        assertFalse("Should return false when no user is signed in", isSignedIn);
    }
}