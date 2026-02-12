package com.example.daltutor.auth;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FirebaseAuthServiceTest {

    private static final String AUTH_FAILED = "Authentication Failed";
    private static final String EMPTY_INPUT_WARNING = "Empty input fields";

    @Mock
    private FirebaseAuth mockAuth;

    @Mock
    private FirebaseUser mockUser;

    private AuthService service;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
        service = new FirebaseAuthService(mockAuth);
    }

    private void stubFirebaseSignInSuccess(String email, String password) {
        @SuppressWarnings("unchecked")
        Task<AuthResult> mockTask = (Task<AuthResult>) mock(Task.class);

        when(mockTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockTask);
            return mockTask;
        }).when(mockTask).addOnCompleteListener(any(OnCompleteListener.class));

        when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(mockTask);
    }

    private void stubFirebaseSignInFailure(String email, String password) {
        @SuppressWarnings("unchecked")
        Task<AuthResult> mockTask = (Task<AuthResult>) mock(Task.class);

        when(mockTask.isSuccessful()).thenReturn(false);
        when(mockTask.getException()).thenReturn(new Exception("invalid credentials"));

        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockTask);
            return mockTask;
        }).when(mockTask).addOnCompleteListener(any(OnCompleteListener.class));

        when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(mockTask);
    }

    // ---------- AC1 ----------
    @Test
//    @Ignore("AC1: Waiting for FirebaseAuthService.login() implementation")
    public void ac1_validCredentials_authenticatesSuccessfully() {
        String email = "valid@example.com";
        String password = "validPass";


        when(mockAuth.getCurrentUser()).thenReturn(null);
        stubFirebaseSignInSuccess(email, password);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);

        try {
            service.login(email, password, new AuthService.AuthCallback() {
                @Override
                public void onSuccess() {
                    successCalled.set(true);
                }

                @Override
                public void onFailure(String errorMessage) {
                    failureCalled.set(true);
                }
            });
        } catch (UnsupportedOperationException ex) {
            fail("login() should not throw UnsupportedOperationException in TDD implementation phase.");
        }

        assertTrue("onSuccess should be called for valid credentials", successCalled.get());
        assertFalse("onFailure should NOT be called for valid credentials", failureCalled.get());

        verify(mockAuth).getCurrentUser();
        verify(mockAuth).signInWithEmailAndPassword(email, password);
    }


    @Test
//    @Ignore("AC2: Waiting for FirebaseAuthService.login() implementation")
    public void ac2_invalidEmailOrPassword_showsAuthenticationFailed() {
        String email = "wrong@example.com";
        String password = "wrongPass";

        when(mockAuth.getCurrentUser()).thenReturn(null);
        stubFirebaseSignInFailure(email, password);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> error = new AtomicReference<>(null);

        try {
            service.login(email, password, new AuthService.AuthCallback() {
                @Override
                public void onSuccess() {
                    successCalled.set(true);
                }

                @Override
                public void onFailure(String errorMessage) {
                    failureCalled.set(true);
                    error.set(errorMessage);
                }
            });
        } catch (UnsupportedOperationException ex) {
            fail("login() should not throw UnsupportedOperationException in TDD implementation phase.");
        }

        assertFalse("onSuccess should NOT be called for invalid credentials", successCalled.get());
        assertTrue("onFailure should be called for invalid credentials", failureCalled.get());
        assertEquals("Error message should be 'Authentication Failed'", AUTH_FAILED, error.get());

        verify(mockAuth).getCurrentUser();
        verify(mockAuth).signInWithEmailAndPassword(email, password);
    }

    @Test
//    @Ignore("AC3: Waiting for FirebaseAuthService.login() implementation")
    public void ac3_emptyInputFields_warnsAndSkipsFirebaseAuth() {
        String email = "";
        String password = "";

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> error = new AtomicReference<>(null);

        try {
            service.login(email, password, new AuthService.AuthCallback() {
                @Override
                public void onSuccess() {
                    successCalled.set(true);
                }

                @Override
                public void onFailure(String errorMessage) {
                    failureCalled.set(true);
                    error.set(errorMessage);
                }
            });
        } catch (UnsupportedOperationException ex) {
            fail("login() should not throw UnsupportedOperationException in TDD implementation phase.");
        }

        assertFalse("onSuccess should NOT be called for empty inputs", successCalled.get());
        assertTrue("onFailure should be called for empty inputs", failureCalled.get());
        assertEquals("Error message should be 'Empty input fields'", EMPTY_INPUT_WARNING, error.get());


        verify(mockAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
        verify(mockAuth, never()).getCurrentUser();
    }

    // ---------- AC4 ----------
    @Test
//    @Ignore("AC4: Waiting for FirebaseAuthService.login() implementation")
    public void ac4_sessionPersists_reopenApp_stillLoggedIn() {

        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);

        try {
            service.login("any@example.com", "anyPass", new AuthService.AuthCallback() {
                @Override
                public void onSuccess() {
                    successCalled.set(true);
                }

                @Override
                public void onFailure(String errorMessage) {
                    failureCalled.set(true);
                }
            });
        } catch (UnsupportedOperationException ex) {
            fail("login() should not throw UnsupportedOperationException in TDD implementation phase.");
        }

        assertTrue("onSuccess should be called when session exists", successCalled.get());
        assertFalse("onFailure should NOT be called when session exists", failureCalled.get());

        verify(mockAuth).getCurrentUser();
        verify(mockAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
    }
}
