package com.example.daltutor.auth;

import com.example.daltutor.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Map;

@RunWith(org.robolectric.RobolectricTestRunner.class)
@Config(sdk = 30)
public class FirebaseRegistrationTest {
    @Mock
    private FirebaseAuth mockAuth;
    @Mock
    private Context mockContext;
    @Mock
    private FirebaseDatabase mockDatabase;
    @Mock
    private DatabaseReference mockUsersRef;
    @Mock
    private DatabaseReference mockUserRef;
    @Mock
    private Task<AuthResult> mockAuthTask;
    @Mock
    private Task<Void> mockDatabaseTask;
    @Mock
    private Task<Void> mockDeleteTask;
    @Mock
    private AuthResult mockAuthResult;
    @Mock
    private FirebaseUser mockFirebaseUser;

    private AutoCloseable closeable;
    private FirebaseAuthRepository repository;
    private String testEmail;
    private String testPassword;
    private String testUserId;
    private boolean callbackWasCalled;
    private String callbackResult;


    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        repository = new FirebaseAuthRepository(mockAuth, mockDatabase, mockContext);
        testEmail = "test@example.com";
        testPassword = "password123";
        testUserId = "test-user-id-123";
        callbackWasCalled = false;
        callbackResult = null;

        lenient().when(mockDatabase.getReference("users")).thenReturn(mockUsersRef);
        lenient().when(mockUsersRef.child(testUserId)).thenReturn(mockUserRef);

        // stub all string resources used by validateCredentials and related helpers
        // so tests that exercise the validation path do not receive null from the mock context
        lenient().when(mockContext.getString(R.string.INVALID_EMAIL_EMPTY)).thenReturn("Email must not be empty");
        lenient().when(mockContext.getString(R.string.INVALID_EMAIL_FORMAT)).thenReturn("Invalid email format");
        lenient().when(mockContext.getString(R.string.INVALID_PASSWORD_EMPTY)).thenReturn("Password must not be empty");
        lenient().when(mockContext.getString(R.string.INVALID_PASSWORD_STRENGTH)).thenReturn("Password is too weak");
        lenient().when(mockContext.getString(R.string.EMAIL_ALREADY_IN_USE)).thenReturn("Email is already registered");
        lenient().when(mockContext.getString(R.string.USER_CREATION_FAIL)).thenReturn("User creation failed");
        lenient().when(mockContext.getString(R.string.DATABASE_WRITE_FAIL)).thenReturn("Database write failed");
        lenient().when(mockContext.getString(R.string.UNKNOWN_ERROR)).thenReturn("Unknown error");
        lenient().when(mockContext.getString(R.string.LOGIN_EMPTY_EMAIL_PASSWORD)).thenReturn("Email and password must not be empty");
        lenient().when(mockContext.getString(R.string.LOGIN_INCORRECT_CREDENTIALS)).thenReturn("Incorrect credentials");
        lenient().when(mockContext.getString(R.string.LOGIN_UNKNOWN_ERROR)).thenReturn("Unknown login error");
    }

    @After
    public void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    // Auth tests

    @Test
    public void testImproperEmailShouldFail() {
        repository.createUser("", testPassword, true, false, new AuthRepository.AuthCallback() {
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

        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testInvalidEmailFormatShouldFail() {
        repository.createUser("notanemail", testPassword, true, false, new AuthRepository.AuthCallback() {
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
        repository.createUser(testEmail, "12345", true, false, new AuthRepository.AuthCallback() {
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

        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    @Test
    public void testPasswordWithoutNumberShouldFail() {
        callbackWasCalled = false;
        callbackResult = null;

        repository.createUser(testEmail, "password", true, false, new AuthRepository.AuthCallback() {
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

        verify(mockAuth, never()).createUserWithEmailAndPassword(anyString(), anyString());
    }

    // Auth + Database tests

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
    public void testDuplicateEmailShouldFail() {
        // setup auth task to fail with FirebaseAuthUserCollisionException
        FirebaseAuthUserCollisionException collisionException = mock(FirebaseAuthUserCollisionException.class);
        when(collisionException.getMessage()).thenReturn("The email address is already in use by another account.");

        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(false);
        when(mockAuthTask.getException()).thenReturn(collisionException);

        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        repository.createUser(testEmail, testPassword, true, false, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                callbackWasCalled = true;
                callbackResult = "success";
            }

            @Override
            public void onFailure(String error) {
                callbackWasCalled = true;
                callbackResult = error;
            }
        });

        assertTrue("Callback should be called", callbackWasCalled);
        assertEquals("Should fail with duplicate email error", "Email is already registered", callbackResult);

        // verify that database operations were never attempted
        verify(mockDatabase, never()).getReference(anyString());
    }

    @Test
    public void testSuccessfulUserCreationAsStudent() {
        // setup auth task to call onComplete with success
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // setup database task to call onSuccess
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
        doAnswer(invocation -> {
            OnSuccessListener<Void> listener = invocation.getArgument(0);
            listener.onSuccess(null);
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnSuccessListener(any());

        doAnswer(invocation -> {
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnFailureListener(any());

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

        // capture and verify user data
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
        // setup auth task
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // setup database task
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
        doAnswer(invocation -> {
            OnSuccessListener<Void> listener = invocation.getArgument(0);
            listener.onSuccess(null);
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnSuccessListener(any());

        doAnswer(invocation -> {
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnFailureListener(any());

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

        // capture and verify user data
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
        // setup auth task
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // setup database task
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
        doAnswer(invocation -> {
            OnSuccessListener<Void> listener = invocation.getArgument(0);
            listener.onSuccess(null);
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnSuccessListener(any());

        doAnswer(invocation -> {
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnFailureListener(any());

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

        // capture and verify user data
        ArgumentCaptor<Map> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(mockUserRef).setValue(dataCaptor.capture());

        Map<String, Object> userData = dataCaptor.getValue();
        assertEquals(true, userData.get("isTutor"));
        assertEquals(true, userData.get("isStudent"));
    }

    @Test
    public void testDatabaseWriteFailureShouldFailUserCreation() {
        // setup auth task (success)
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // setup user delete task (needed for rollback)
        when(mockFirebaseUser.delete()).thenReturn(mockDeleteTask);
        doAnswer(invocation -> {
            OnCompleteListener<Void> listener = invocation.getArgument(0);
            listener.onComplete(mockDeleteTask);
            return mockDeleteTask;
        }).when(mockDeleteTask).addOnCompleteListener(any());

        // setup database task (failure)
        Exception dbException = new Exception("Database write failed");
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
        doAnswer(invocation -> {
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnSuccessListener(any());

        doAnswer(invocation -> {
            OnFailureListener listener = invocation.getArgument(0);
            listener.onFailure(dbException);
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnFailureListener(any());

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
    public void testDatabaseWriteFailureShouldTriggerAuthRollback() {
        // setup auth task (success)
        when(mockAuth.createUserWithEmailAndPassword(testEmail, testPassword)).thenReturn(mockAuthTask);
        when(mockAuthTask.isSuccessful()).thenReturn(true);
        doAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockAuthTask);
            return mockAuthTask;
        }).when(mockAuthTask).addOnCompleteListener(any());

        when(mockAuth.getCurrentUser()).thenReturn(mockFirebaseUser);
        when(mockFirebaseUser.getUid()).thenReturn(testUserId);
        when(mockFirebaseUser.getEmail()).thenReturn(testEmail);

        // setup user delete task
        when(mockFirebaseUser.delete()).thenReturn(mockDeleteTask);
        doAnswer(invocation -> {
            OnCompleteListener<Void> listener = invocation.getArgument(0);
            listener.onComplete(mockDeleteTask);
            return mockDeleteTask;
        }).when(mockDeleteTask).addOnCompleteListener(any());

        // setup database task (failure)
        Exception dbException = new Exception("Database write failed");
        when(mockUserRef.setValue(any())).thenReturn(mockDatabaseTask);
        doAnswer(invocation -> {
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnSuccessListener(any());

        doAnswer(invocation -> {
            OnFailureListener listener = invocation.getArgument(0);
            listener.onFailure(dbException);
            return mockDatabaseTask;
        }).when(mockDatabaseTask).addOnFailureListener(any());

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

        // verify that user deletion was attempted
        verify(mockFirebaseUser).delete();
        verify(mockDeleteTask).addOnCompleteListener(any());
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