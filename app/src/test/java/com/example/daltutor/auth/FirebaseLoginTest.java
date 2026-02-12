package com.example.daltutor.auth;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.content.Context;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.ArgumentMatchers.anyInt;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FirebaseLoginTest {

    private static final String AUTH_FAILED = "Authentication Failed: Entered email or password is incorrect";
    private static final String EMPTY_INPUT_WARNING = "Authentication Failed: Email or password field is empty";

    @Mock
    private FirebaseAuth mockAuth;
    @Mock
    private Context mockContext;
    @Mock
    private FirebaseDatabase mockDatabase;
    @Mock
    private FirebaseUser mockUser;

    private FirebaseAuthRepository repository;
    private AutoCloseable closeable;

    @Before
    public void setup() {
        closeable = MockitoAnnotations.openMocks(this);
        repository = new FirebaseAuthRepository(mockAuth, mockDatabase, mockContext);
    }

    @After
    public void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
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
        Task<AuthResult> mockTask = mock(Task.class);
        when(mockTask.isSuccessful()).thenReturn(false);
        when(mockTask.getException()).thenReturn(new Exception("Mock auth failure"));

        when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(mockTask);

        // Immediately invoke the listener
        when(mockTask.addOnCompleteListener(any())).thenAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockTask);
            return mockTask;
        });
    }

    @Test
    public void ac1_validCredentials_authenticatesSuccessfully() {
        String email = "valid@example.com";
        String password = "validPass";

        when(mockAuth.getCurrentUser()).thenReturn(null).thenReturn(mockUser);
        when(mockUser.getUid()).thenReturn("test-uid-123");
        stubFirebaseSignInSuccess(email, password);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> userId = new AtomicReference<>(null);

        repository.signIn(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                successCalled.set(true);
                userId.set(uid);
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled.set(true);
            }
        });

        assertTrue("onSuccess should be called for valid credentials", successCalled.get());
        assertFalse("onFailure should NOT be called for valid credentials", failureCalled.get());

        verify(mockAuth, times(2)).getCurrentUser();
        verify(mockAuth).signInWithEmailAndPassword(email, password);
    }

    @Test
    public void ac2_invalidEmailOrPassword_showsAuthenticationFailed() throws InterruptedException {
        String email = "wrong@example.com";
        String password = "wrongPass";
        when(mockContext.getString(anyInt())).thenReturn(AUTH_FAILED);

        // Setup: No current user, failed sign-in
        when(mockAuth.getCurrentUser()).thenReturn(null);
        stubFirebaseSignInFailure(email, password);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> error = new AtomicReference<>(null);

        repository.signIn(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                successCalled.set(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled.set(true);
                error.set(errorMessage);}
        });

        assertFalse("onSuccess should NOT be called for invalid credentials", successCalled.get());
        assertTrue("onFailure should be called for invalid credentials", failureCalled.get());
        assertEquals("Error message was incorrect", AUTH_FAILED, error.get());

        verify(mockAuth).getCurrentUser();
        verify(mockAuth).signInWithEmailAndPassword(email, password);
    }

    @Test
    public void ac3_emptyInputFields_warnsAndSkipsFirebaseAuth() {
        String email = "";
        String password = "";
        when(mockContext.getString(anyInt())).thenReturn(EMPTY_INPUT_WARNING);

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> error = new AtomicReference<>(null);

        repository.signIn(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                successCalled.set(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled.set(true);
                error.set(errorMessage);
            }
        });

        assertFalse("onSuccess should NOT be called for empty inputs", successCalled.get());
        assertTrue("onFailure should be called for empty inputs", failureCalled.get());
        assertEquals("Error message was incorrect", EMPTY_INPUT_WARNING, error.get());

        verify(mockAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
        verify(mockAuth, never()).getCurrentUser();
    }
    @Test
    public void ac4_sessionPersists_reopenApp_stillLoggedIn() {
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);
        when(mockUser.getUid()).thenReturn("existing-uid-456");

        AtomicBoolean successCalled = new AtomicBoolean(false);
        AtomicBoolean failureCalled = new AtomicBoolean(false);
        AtomicReference<String> userId = new AtomicReference<>(null);

        repository.signIn("any@example.com", "anyPass", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                successCalled.set(true);
                userId.set(uid);
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled.set(true);
            }
        });

        assertTrue("onSuccess should be called when session exists", successCalled.get());
        assertFalse("onFailure should NOT be called when session exists", failureCalled.get());
        assertEquals("Existing user ID should be returned", "existing-uid-456", userId.get());

        verify(mockAuth).getCurrentUser();
        verify(mockAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
    }
}