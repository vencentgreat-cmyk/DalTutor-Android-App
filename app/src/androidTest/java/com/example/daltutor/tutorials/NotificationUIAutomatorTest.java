package com.example.daltutor.tutorials;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class NotificationUIAutomatorTest {

    private UiDevice device;
    private static final int TIMEOUT = 5000;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.pressHome();

        // Launch app
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage("com.example.daltutor");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);


        device.wait(Until.hasObject(By.res("com.example.daltutor:id/login_button")), TIMEOUT);
        device.findObject(By.res("com.example.daltutor:id/login_button")).click();


        device.wait(Until.hasObject(By.res("com.example.daltutor:id/loginEmail")), TIMEOUT);
        device.findObject(By.res("com.example.daltutor:id/loginEmail")).setText("student@test.com");
        device.findObject(By.res("com.example.daltutor:id/loginPassword")).setText("password123");
        device.findObject(By.res("com.example.daltutor:id/loginButton")).click();


        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationBellIcon")), TIMEOUT);
    }
    // AC 2 — Notification list is visible after clicking bell icon
    @Test
    public void testNotificationListIsDisplayed() {
        UiObject2 bellIcon = device.findObject(
                By.res("com.example.daltutor:id/notificationBellIcon")
        );
        assertNotNull("Bell icon should be visible", bellIcon);
        bellIcon.click();

        UiObject2 notificationList = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/notificationList")),
                TIMEOUT
        );
        assertNotNull("Notification list should be displayed", notificationList);
    }

    // AC 2 — Clicking a notification navigates to tutorial detail page
    @Test
    public void testClickNotificationOpensTutorialDetail() {
        device.findObject(By.res("com.example.daltutor:id/notificationBellIcon")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationList")), TIMEOUT);

        UiObject2 firstNotification = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/notificationItem")),
                TIMEOUT
        );
        assertNotNull("There should be at least one notification", firstNotification);
        firstNotification.click();

        UiObject2 tutorialDetailScreen = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/tutorialDetailLayout")),
                TIMEOUT
        );
        assertNotNull("Tutorial detail page should be displayed", tutorialDetailScreen);
    }

    // AC 3 — Disabling notifications in Settings stops new notifications
    @Test
    public void testDisableNotificationsInSettings() {
        // Navigate to Settings
        device.findObject(By.res("com.example.daltutor:id/settingsButton")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationToggle")), TIMEOUT);

        UiObject2 toggle = device.findObject(
                By.res("com.example.daltutor:id/notificationToggle")
        );
        assertNotNull("Notification toggle should be visible in Settings", toggle);

        // Turn off notifications
        if (toggle.isChecked()) {
            toggle.click();
        }

        assertTrue("Notification toggle should be off", !toggle.isChecked());
    }

    // AC 3 — Re-enabling notifications in Settings works
    @Test
    public void testReEnableNotificationsInSettings() {
        device.findObject(By.res("com.example.daltutor:id/settingsButton")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationToggle")), TIMEOUT);

        UiObject2 toggle = device.findObject(
                By.res("com.example.daltutor:id/notificationToggle")
        );

        // Make sure it's off first, then turn on
        if (toggle.isChecked()) {
            toggle.click();
        }
        toggle.click();

        assertTrue("Notification toggle should be on after re-enabling", toggle.isChecked());
    }
}