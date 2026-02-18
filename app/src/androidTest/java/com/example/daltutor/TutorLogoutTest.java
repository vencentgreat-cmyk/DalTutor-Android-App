package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import com.example.daltutor.ui.TutorDashboardActivity;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class TutorLogoutTest {

    @Rule
    public ActivityScenarioRule<TutorDashboardActivity> activityRule =
            new ActivityScenarioRule<>(TutorDashboardActivity.class);

    @Test
    public void testLogoutButtonVisible() {
        onView(withId(R.id.btnLogout)).check(matches(isDisplayed()));
    }

    @Test
    public void testLogoutRedirectsToLogin() {
        onView(withId(R.id.btnLogout)).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withId(R.id.login_button)).check(matches(isDisplayed()));
    }
}