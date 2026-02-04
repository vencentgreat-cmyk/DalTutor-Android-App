package com.example.daltutor.auth;
import static org.junit.Assert.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * FirebaseAuthServiceTest (TDD specification tests)
 *
 * Current iteration state:
 *  - FirebaseAuthService.login(...) is intentionally NOT implemented yet.
 *  - Therefore, each test currently expects UnsupportedOperationException.
 *
 * Implementation hand-off notes:
 *  - Once login(...) is implemented, REMOVE the expected-exception annotation
 *    and replace it with real assertions described in each test.
 *
 * Important:
 * AC3 and AC4 require observable behaviors (error message, session check,
 * and "skip Firebase sign-in"). To assert these in code, the implementation
 * must expose testable seams (e.g., injected FirebaseAuth or wrapper).
 *
 * REQUIRED FOR IMPLEMENTATION TEAM:
 * Add a constructor to FirebaseAuthService that accepts FirebaseAuth:
 *   public FirebaseAuthService(FirebaseAuth firebaseAuth)
 * This enables dependency injection for testing AC4.
 */
@RunWith(AndroidJUnit4.class)
public class FirebaseAuthServiceTest {

    private AuthService service;

    // These are the expected messages specified by acceptance criteria / UI behavior.
    private static final String AUTH_FAILED = "Authentication Failed";
    private static final String EMPTY_INPUT_WARNING = "Empty input fields";

    @Before
    public void setup() {
        service = new FirebaseAuthService();
    }

    /**
     * AC1: The system successfully authenticates valid credentials against Firebase Auth.
     *
     * After implementation, this test MUST verify:
     * 1) callback.onSuccess() is invoked exactly once.
     * 2) callback.onFailure(...) is NOT invoked.
     * 3) FirebaseAuth.signInWithEmailAndPassword(validEmail, validPassword) is invoked.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void ac1_validCredentials_authenticatesSuccessfully() {
        final boolean[] successCalled = {false};
        final boolean[] failureCalled = {false};

        service.login("valid@example.com", "validPass", new AuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                successCalled[0] = true;
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled[0] = true;
            }
        });

        // After implementation, uncomment:
        // assertTrue("onSuccess should be called", successCalled[0]);
        // assertFalse("onFailure should not be called", failureCalled[0]);
    }

    /**
     * AC2: The system displays an "Authentication Failed" error for invalid email or password.
     *
     * After implementation, this test MUST verify:
     * 1) callback.onFailure("Authentication Failed") is invoked exactly once.
     * 2) callback.onSuccess() is NOT invoked.
     * 3) FirebaseAuth.signInWithEmailAndPassword(wrongEmail, wrongPassword) is invoked.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void ac2_invalidEmailOrPassword_showsAuthenticationFailed() {
        final boolean[] successCalled = {false};
        final boolean[] failureCalled = {false};
        final String[] capturedErrorMessage = {null};

        service.login("wrong@example.com", "wrongPass", new AuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                successCalled[0] = true;
                fail("Invalid credentials should not trigger success callback");
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled[0] = true;
                capturedErrorMessage[0] = errorMessage;
                // After implementation, uncomment:
                // assertEquals(AUTH_FAILED, errorMessage);
            }
        });

        // After implementation, uncomment:
        // assertFalse("onSuccess should not be called", successCalled[0]);
        // assertTrue("onFailure should be called", failureCalled[0]);
        // assertEquals("Error message should be 'Authentication Failed'", AUTH_FAILED, capturedErrorMessage[0]);
    }

    /**
     * AC3: The system handles empty input fields with a warning message.
     *
     * After implementation, this test MUST verify:
     * 1) callback.onFailure("Empty input fields") is invoked exactly once.
     * 2) callback.onSuccess() is NOT invoked.
     * 3) FirebaseAuth.signInWithEmailAndPassword(...) is NEVER called (skip authentication).
     *
     * NOTE: Verification of point 3 requires either:
     *   - Mockito to spy on FirebaseAuth interactions, OR
     *   - Dependency injection to provide a mock FirebaseAuth instance
     */
    @Test(expected = UnsupportedOperationException.class)
    public void ac3_emptyInputFields_warnsAndSkipsFirebaseAuth() {
        final boolean[] successCalled = {false};
        final boolean[] failureCalled = {false};
        final String[] capturedErrorMessage = {null};

        service.login("", "", new AuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                successCalled[0] = true;
                fail("Empty input fields should not trigger success callback");
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled[0] = true;
                capturedErrorMessage[0] = errorMessage;
                // After implementation, uncomment:
                // assertEquals(EMPTY_INPUT_WARNING, errorMessage);
            }
        });

        // After implementation, uncomment:
        // assertFalse("onSuccess should not be called for empty inputs", successCalled[0]);
        // assertTrue("onFailure should be called for empty inputs", failureCalled[0]);
        // assertEquals("Error message should match expected warning", EMPTY_INPUT_WARNING, capturedErrorMessage[0]);

        // To verify FirebaseAuth.signInWithEmailAndPassword was NOT called:
        // Option 1: Use Mockito with injected FirebaseAuth
        //   verify(mockFirebaseAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
        // Option 2: Add a call counter in a testable wrapper around FirebaseAuth
    }

    /**
     * AC4: Login session persists if the user closes and reopens the app.
     *
     * IMPLEMENTATION REQUIREMENT:
     * - FirebaseAuthService MUST check FirebaseAuth.getCurrentUser() before attempting sign-in
     * - If getCurrentUser() returns a non-null user, invoke onSuccess() immediately
     * - Do NOT call signInWithEmailAndPassword() when a session already exists
     *
     * TESTING REQUIREMENT:
     * - This test REQUIRES dependency injection to be properly testable
     * - Recommended: Add constructor to FirebaseAuthService that accepts FirebaseAuth instance
     *   Example: public FirebaseAuthService(FirebaseAuth firebaseAuth)
     * - For production use: public FirebaseAuthService() { this(FirebaseAuth.getInstance()); }
     * - For testing: pass a mocked FirebaseAuth instance
     *
     * After implementation with DI, this test should verify:
     * 1) callback.onSuccess() is invoked exactly once
     * 2) callback.onFailure(...) is NEVER invoked
     * 3) FirebaseAuth.signInWithEmailAndPassword(...) is NEVER called
     * 4) FirebaseAuth.getCurrentUser() IS called to check for existing session
     */
    @Test(expected = UnsupportedOperationException.class)
    public void ac4_sessionPersists_reopenApp_stillLoggedIn() {
        final boolean[] successCalled = {false};
        final boolean[] failureCalled = {false};
        final String[] capturedErrorMessage = {null};

        service.login("any@example.com", "anyPass", new AuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                successCalled[0] = true;
                // Expected after implementation with existing session
            }

            @Override
            public void onFailure(String errorMessage) {
                failureCalled[0] = true;
                capturedErrorMessage[0] = errorMessage;
                fail("A persisted session should not trigger failure callback");
            }
        });

        // After implementation with dependency injection, uncomment:
        // assertTrue("onSuccess should be called when session exists", successCalled[0]);
        // assertFalse("onFailure should not be called when session exists", failureCalled[0]);

        // Mockito verification (requires injected mock FirebaseAuth):
        // verify(mockFirebaseAuth).getCurrentUser();  // Should check for existing user
        // verify(mockFirebaseAuth, never()).signInWithEmailAndPassword(anyString(), anyString());  // Should skip login

        // IMPLEMENTATION TEAM:
        // To make this test work, you MUST:
        // 1. Add a FirebaseAuth parameter to FirebaseAuthService constructor
        // 2. In login(), check if getCurrentUser() != null before calling signInWithEmailAndPassword()
        // 3. If user exists, immediately call callback.onSuccess() and return
    }
    /**
     * AC4 variant: When user is already signed in, login() with valid credentials
     * should succeed immediately without calling signInWithEmailAndPassword()
     */
    @Test(expected = UnsupportedOperationException.class)
    public void ac4_alreadySignedIn_validCredentials_succeedsWithoutReauth() {
        // After DI + implementation, this test should behave almost identically to ac4_sessionPersists...
        // The difference is mostly documentation + future-proofing
        final boolean[] successCalled = {false};
        final boolean[] failureCalled = {false};

        service.login("valid@example.com", "validPass", new AuthService.AuthCallback() {
            @Override
            public void onSuccess() {
                successCalled[0] = true;
            }
            @Override
            public void onFailure(String errorMessage) {
                failureCalled[0] = true;
                fail("Should not fail when already signed in");
            }
        });

        // After implementation uncomment:
        // assertTrue(successCalled[0]);
        // assertFalse(failureCalled[0]);
        // verify(mockFirebaseAuth).getCurrentUser();
        // verify(mockFirebaseAuth, never()).signInWithEmailAndPassword(anyString(), anyString());
    }
}