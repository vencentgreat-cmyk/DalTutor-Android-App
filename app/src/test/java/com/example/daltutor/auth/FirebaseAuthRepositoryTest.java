package com.example.daltutor.auth;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Map;

public class FirebaseAuthRepositoryTest {
    @Mock
    private FirebaseAuth mockAuth;

    @Mock
    private FirebaseDatabase mockDatabase;

    @Mock
    private DatabaseReference mockUsersRef;

    @Mock
    private DatabaseReference mockUserRef;

    @Mock
    private AuthResult mockAuthResult;

    @Mock
    private FirebaseUser mockFirebaseUser;

    @Mock
    private Task<Void> mockDatabaseTask;

    private FirebaseAuthRepository repository;
    private String testEmail;
    private String testPassword;
    private String testUserId;
    private boolean callbackWasCalled;
    private String callbackResult;


    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        repository = new FirebaseAuthRepository(mockAuth);
        testEmail = "test@example.com";
        testPassword = "password123";
        callbackWasCalled = false;
        callbackResult = null;

        when(mockDatabase.getReference("users")).thenReturn(mockUsersRef);
        when(mockUsersRef.child(anyString())).thenReturn(mockUserRef);
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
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
    public void testSuccessfulUserCreationAsStudent() {
        // mocks for auth
        Task<AuthResult> mockAuthTask = Tasks.forResult(mockAuthResult);
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // mocks for database
        Task<Void> task = Tasks.forResult(null);
        when(mockUserRef.setValue(any())).thenReturn(task);

        repository.createUser(testEmail, testPassword, false, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = userId;
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = "failure: " + error;
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should succeed with valid credentials", testUserId, callbackResult);

        // verify database entry creation
        verify(mockDatabase).getReference("users");
        verify(mockUsersRef).child(testUserId);

        // capture, verify the user data
        ArgumentCaptor<Map> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(mockUserRef).setValue(dataCaptor.capture());

        Map<String, Object> userData = dataCaptor.getValue();
        assertEquals(testEmail, userData.get("email"));
        assertEquals(testUserId, userData.get("userId"));
        assertEquals(false, userData.get("isTutor"));
        assertEquals(true, userData.get("isStudent"));
        assertNotNull(userData.get("createdAt"));
    }

    @Test
    public void testSuccessfulUserCreationAsTutor() {
        // mocks for auth
        Task<AuthResult> mockAuthTask = Tasks.forResult(mockAuthResult);
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // mocks for database
        Task<Void> task = Tasks.forResult(null);
        when(mockUserRef.setValue(any())).thenReturn(task);

        repository.createUser(testEmail, testPassword, true, false, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = userId;
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = "failure: " + error;
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should succeed with valid credentials", testUserId, callbackResult);

        // capture, verify the user data
        ArgumentCaptor<Map> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(mockUserRef).setValue(dataCaptor.capture());

        Map<String, Object> userData = dataCaptor.getValue();
        assertEquals(testEmail, userData.get("email"));
        assertEquals(testUserId, userData.get("userId"));
        assertEquals(true, userData.get("isTutor"));
        assertEquals(false, userData.get("isStudent"));
    }

    @Test
    public void testSuccessfulUserCreationAsBoth() {
        // mocks for auth
        Task<AuthResult> mockAuthTask = Tasks.forResult(mockAuthResult);
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // mocks for database
        Task<Void> task = Tasks.forResult(null);
        when(mockUserRef.setValue(any())).thenReturn(task);

        repository.createUser(testEmail, testPassword, true, true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = userId;
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = "failure: " + error;
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should succeed with valid credentials", testUserId, callbackResult);

        // capture, verify the user data
        ArgumentCaptor<Map> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(mockUserRef).setValue(dataCaptor.capture());

        Map<String, Object> userData = dataCaptor.getValue();
        assertEquals(true, userData.get("isTutor"));
        assertEquals(true, userData.get("isStudent"));
    }

    @Test
    public void testUserMustBeEitherTutorOrStudent() {
        repository.createUser(testEmail, testPassword, false, false, new AuthRepository.AuthCallback() {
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
        assertEquals("Should fail when user is neither tutor nor student", "failure", callbackResult);

        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
        verify(mockDatabase, never()).getReference(anyString());
    }

    @Test
    public void testDatabaseWriteFailureShouldFailUserCreation() {
        // mocks for auth (failure)
        Task<AuthResult> mockAuthTask = Tasks.forResult(mockAuthResult);
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // mocks for database (failure)
        Exception dbException = new Exception("Database write failed");
        Task<Void> failedTask = Tasks.forException(dbException);
        when(mockUserRef.setValue(any())).thenReturn(failedTask);

        repository.createUser(testEmail, testPassword, false, true, new AuthRepository.AuthCallback() {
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
        assertEquals("Should fail when database write fails", "failure", callbackResult);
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