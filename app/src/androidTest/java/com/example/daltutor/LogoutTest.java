package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.espresso.Espresso;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.assertNotEquals;

import com.example.daltutor.ui.StudentDashboardActivity;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class LogoutTest {

    @Rule
    public ActivityScenarioRule<StudentDashboardActivity> activityRule =
            new ActivityScenarioRule<>(StudentDashboardActivity.class);

    @Test
    public void testLogoutButtonVisible() {
        onView(withId(R.id.btnLogout)).check(matches(isDisplayed()));
    }

    @Test
    public void testLogoutRedirectsToLanding() {
        onView(withId(R.id.btnLogout)).perform(click());
        onView(withId(R.id.login_button)).check(matches(isDisplayed()));
    }

    @Test
    public void testBackButtonSecurity() {
        onView(withId(R.id.btnLogout)).perform(click());
        onView(withId(R.id.login_button)).check(matches(isDisplayed()));

        Espresso.pressBackUnconditionally();

        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        assertNotEquals("com.example.daltutor", device.getCurrentPackageName());
    }
}