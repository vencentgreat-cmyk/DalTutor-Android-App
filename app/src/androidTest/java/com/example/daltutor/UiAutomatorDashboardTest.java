package com.example.daltutor;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

@RunWith(AndroidJUnit4.class)
public class UiAutomatorDashboardTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    private static final int UI_TIMEOUT = 3000;
    private UiDevice device;

    @Before
    public void setup(){
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();

        Intent intent = new Intent(context, DashboardChoiceActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        device.wait(Until.hasObject(By.pkg("com.example.daltutor").depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfStudentButtonIsVisible(){
        device.wait(Until.hasObject(By.res("com.example.daltutor", "studentDashboardButton")), UI_TIMEOUT);

        UiObject2 studentButton = device.findObject(By.res("com.example.daltutor", "studentDashboardButton"));
        assertNotNull("Student dashboard button not found", studentButton);
        assertTrue("Student dashboard button is not visible", studentButton.isEnabled());
    }

    @Test
    public void checkIfTutorButtonIsVisible(){
        device.wait(Until.hasObject(By.res("com.example.daltutor", "tutorDashboardButton")), UI_TIMEOUT);

        UiObject2 tutorButton = device.findObject(By.res("com.example.daltutor", "tutorDashboardButton"));
        assertNotNull("Tutor dashboard button not found", tutorButton);
        assertTrue("Tutor dashboard button is not visible", tutorButton.isEnabled());
    }

    @Test
    public void checkIfStudentButtonNavigatesToStudentDashboard(){
        device.wait(Until.hasObject(By.res("com.example.daltutor", "studentDashboardButton")), UI_TIMEOUT);

        UiObject2 studentButton = device.findObject(By.res("com.example.daltutor", "studentDashboardButton"));
        assertNotNull("Student dashboard button not found", studentButton);

        studentButton.click();
        device.waitForIdle();

        boolean navigated = device.wait(Until.hasObject(By.res("com.example.daltutor", "studentDashboardTitle")), UI_TIMEOUT);
        assertTrue("Did not navigate to Student Dashboard", navigated);
    }

    @Test
    public void checkIfTutorButtonNavigatesToTutorDashboard(){
        device.wait(Until.hasObject(By.res("com.example.daltutor", "tutorDashboardButton")), UI_TIMEOUT);

        UiObject2 tutorButton = device.findObject(By.res("com.example.daltutor", "tutorDashboardButton"));
        assertNotNull("Tutor dashboard button not found", tutorButton);

        tutorButton.click();
        device.waitForIdle();

        boolean navigated = device.wait(Until.hasObject(By.res("com.example.daltutor", "tutorDashboardTitle")), UI_TIMEOUT);
        assertTrue("Did not navigate to Tutor Dashboard", navigated);
    }
}