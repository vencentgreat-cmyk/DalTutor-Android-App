package com.example.daltutor;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ForgotPasswordUIAutomatorTest {

    private UiDevice device;
    private static final int TIMEOUT = 5000; // 5 seconds

    @Before
    public void setUp() throws UiObjectNotFoundException {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Launch App
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage("com.example.daltutor");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        // wait until the app is ready
        device.wait(Until.hasObject(By.res("com.example.daltutor", "login_button")), TIMEOUT);
        device.findObject(By.res("com.example.daltutor", "login_button")).click();

        // click Forgot Password on Login Screen
        device.wait(Until.hasObject(By.res("com.example.daltutor", "forgotPasswordButton")), TIMEOUT);
        device.findObject(By.res("com.example.daltutor", "forgotPasswordButton")).click();

        // looking for the specific email field we are about to test
        device.wait(Until.hasObject(By.res("com.example.daltutor", "emailField")), TIMEOUT);
    }

    @Test
    public void checkIfEmailIsValid() {
        UiObject2 emailField = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/emailField")),
                TIMEOUT
        );
        assertNotNull("Email field should be visible", emailField);
        emailField.setText("user1@test.com");

        UiObject2 submitButton = device.findObject(
                By.res("com.example.daltutor:id/submitButton")
        );
        assertNotNull("Submit button should be visible", submitButton);
        submitButton.click();

        UiObject2 statusLabel = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/statusLabel")),
                TIMEOUT
        );
        assertNotNull("Status label should be visible", statusLabel);

        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        device.wait(Until.hasObject(
                By.res("com.example.daltutor:id/statusLabel")
                        .text(context.getString(R.string.password_reset_sent))
        ), 10000);

        String actualText = statusLabel.getText();
        assertEquals(context.getString(R.string.password_reset_sent),
                actualText);
    }

    @Test
    public void checkIfEmailIsInvalid() {
        UiObject2 emailField = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/emailField")),
                TIMEOUT
        );
        assertNotNull("Email field should be visible", emailField);
        emailField.setText("fakeemail.edu");

        UiObject2 submitButton = device.findObject(
                By.res("com.example.daltutor:id/submitButton")
        );
        assertNotNull("Submit button should be visible", submitButton);
        submitButton.click();

        UiObject2 statusLabel = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/statusLabel")),
                TIMEOUT
        );
        assertNotNull("Status label should be visible", statusLabel);

        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String expectedError = context.getString(R.string.INVALID_EMAIL_FORMAT);

        device.wait(Until.hasObject(
                By.res("com.example.daltutor:id/statusLabel").text(expectedError)
        ), TIMEOUT);

        String actualText = statusLabel.getText();
        assertEquals(expectedError, actualText);
    }
}