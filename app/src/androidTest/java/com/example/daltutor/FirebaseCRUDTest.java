package com.example.daltutor;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.daltutor.data.FirebaseCRUD;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class FirebaseCRUDTest {

    private FirebaseCRUD firebaseCRUD;
    private DatabaseReference testDatabase;
    private static final String TEST_EMAIL_EXISTS = "user1@test.com";
    private static final String TEST_EMAIL_NOT_EXISTS = "nonexistent@example.com";
    private static final int TIMEOUT_SECONDS = 10;

    @Before
    public void setUp() throws Exception {
        firebaseCRUD = new FirebaseCRUD();
        testDatabase = FirebaseDatabase.getInstance().getReference();
    }

    @Test
    public void testCheckUserExists_UserExists() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean resultExists = new AtomicBoolean(false);
        AtomicReference<Exception> resultError = new AtomicReference<>();

        firebaseCRUD.checkUserExists(TEST_EMAIL_EXISTS, (exists, error) -> {
            resultExists.set(exists);
            resultError.set(error);
            latch.countDown();
        });

        // Wait for the async operation to complete
        boolean completed = latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);

        assertTrue("Operation timed out", completed);
        assertNull("Should not have error", resultError.get());
        assertTrue("User should exist", resultExists.get());
    }

    @Test
    public void testCheckUserExists_UserDoesNotExist() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean resultExists = new AtomicBoolean(true);
        AtomicReference<Exception> resultError = new AtomicReference<>();

        firebaseCRUD.checkUserExists(TEST_EMAIL_NOT_EXISTS, (exists, error) -> {
            resultExists.set(exists);
            resultError.set(error);
            latch.countDown();
        });

        // Wait for the async operation to complete
        boolean completed = latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);

        assertTrue("Operation timed out", completed);
        assertNull("Should not have error", resultError.get());
        assertFalse("User should not exist", resultExists.get());
    }

    @Test
    public void testCheckUserExists_MultipleUsers() throws Exception {
        // Add another test user
        String testEmail2 = "user2@test.com";

        // Test first user
        CountDownLatch latch1 = new CountDownLatch(1);
        AtomicBoolean result1 = new AtomicBoolean(false);

        firebaseCRUD.checkUserExists(TEST_EMAIL_EXISTS, (exists, error) -> {
            result1.set(exists);
            latch1.countDown();
        });

        latch1.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertTrue("First user should exist", result1.get());

        // Test second user
        CountDownLatch latch2 = new CountDownLatch(1);
        AtomicBoolean result2 = new AtomicBoolean(false);

        firebaseCRUD.checkUserExists(testEmail2, (exists, error) -> {
            result2.set(exists);
            latch2.countDown();
        });

        latch2.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertTrue("Second user should exist", result2.get());
    }
}