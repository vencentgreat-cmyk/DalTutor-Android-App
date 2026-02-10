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
    public void testLogoutRedirectsToLogin() {

        onView(withId(R.id.btnLogout)).perform(click());

        onView(withId(R.id.loginBtn)).check(matches(isDisplayed()));
    }
}