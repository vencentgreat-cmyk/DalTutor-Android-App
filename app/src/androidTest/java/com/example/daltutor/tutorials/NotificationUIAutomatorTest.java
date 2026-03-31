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

        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage("com.example.daltutor");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/login_button")), 8000);
        UiObject2 loginBtn = device.findObject(By.res("com.example.daltutor:id/login_button"));
        if (loginBtn != null) {
            loginBtn.click();
        }

        boolean loginPageAppeared = device.wait(
                Until.hasObject(By.res("com.example.daltutor:id/loginEmail")), 8000);

        if (!loginPageAppeared) {
            device.waitForIdle(3000);
        }

        UiObject2 emailField = device.findObject(By.res("com.example.daltutor:id/loginEmail"));
        UiObject2 passwordField = device.findObject(By.res("com.example.daltutor:id/loginPassword"));
        UiObject2 loginButton = device.findObject(By.res("com.example.daltutor:id/loginButton"));

        if (emailField != null && passwordField != null && loginButton != null) {
            emailField.setText("student@test.com");
            passwordField.setText("password123");
            loginButton.click();
        }

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationBellIcon")), 10000);
    }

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

    @Test
    public void testClickNotificationOpensTutorialDetail() {
        device.findObject(By.res("com.example.daltutor:id/notificationBellIcon")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationList")), TIMEOUT);

        // 等待 Firebase 加载完成，给更多时间
        device.waitForIdle(3000);

        UiObject2 firstNotification = device.wait(
                Until.findObject(By.desc("notificationItem")),
                10000
        );
        assertNotNull("There should be at least one notification", firstNotification);
        firstNotification.click();

        UiObject2 tutorialDetailScreen = device.wait(
                Until.findObject(By.res("com.example.daltutor:id/activity_tutorial_detail_root")),
                TIMEOUT
        );
        assertNotNull("Tutorial detail page should be displayed", tutorialDetailScreen);
    }

    @Test
    public void testDisableNotificationsInSettings() {
        device.findObject(By.res("com.example.daltutor:id/settingsButton")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationToggle")), TIMEOUT);

        UiObject2 toggle = device.findObject(
                By.res("com.example.daltutor:id/notificationToggle")
        );
        assertNotNull("Notification toggle should be visible in Settings", toggle);

        if (toggle.isChecked()) {
            toggle.click();
        }

        assertTrue("Notification toggle should be off", !toggle.isChecked());
    }

    @Test
    public void testReEnableNotificationsInSettings() {
        device.findObject(By.res("com.example.daltutor:id/settingsButton")).click();

        device.wait(Until.hasObject(By.res("com.example.daltutor:id/notificationToggle")), TIMEOUT);

        UiObject2 toggle = device.findObject(
                By.res("com.example.daltutor:id/notificationToggle")
        );

        if (toggle.isChecked()) {
            toggle.click();
        }
        toggle.click();

        assertTrue("Notification toggle should be on after re-enabling", toggle.isChecked());
    }
}