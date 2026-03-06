package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.daltutor.ui.StudentDashboardActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SessionDetailsUITest {

    // Start testing from the student dashboard (which contains the session list)
    @Rule
    public ActivityScenarioRule<StudentDashboardActivity> activityRule =
            new ActivityScenarioRule<>(StudentDashboardActivity.class);

    @Test
    public void testNavigateFromListToDetailsScreen() {
        // AC_2_1: Navigate from session list to details screen
        // Assuming the ID of a session card in the list is sessionCardView
        Espresso.onView(ViewMatchers.withId(R.id.sessionCardView))
                .perform(ViewActions.click());

        // Check if the root layout of the details screen is displayed
        Espresso.onView(ViewMatchers.withId(R.id.sessionDetailsLayout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testDetailsScreenDisplaysAllRequiredFields() {
        // AC_2_2: Details screen displays all required fields
        Espresso.onView(ViewMatchers.withId(R.id.sessionCardView))
                .perform(ViewActions.click());

        // Check if all required fields on the details screen are displayed
        // (These IDs need to match the ones created by the UI developer)
        Espresso.onView(ViewMatchers.withId(R.id.textSessionTitle))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        Espresso.onView(ViewMatchers.withId(R.id.textTutorName))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        Espresso.onView(ViewMatchers.withId(R.id.textSessionTime))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        Espresso.onView(ViewMatchers.withId(R.id.textSessionLocation))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testShowLoadingStateWhileFetchingDetails() {
        // AC_2_3: Show loading state while fetching session details
        Espresso.onView(ViewMatchers.withId(R.id.sessionCardView))
                .perform(ViewActions.click());

        // Check if the loading animation or progress bar appears after clicking
        Espresso.onView(ViewMatchers.withId(R.id.progressBarLoading))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testBackNavigationReturnsToListScreen() {
        // AC_2_4: Back navigation returns from details to list screen
        // 1. Click to enter the details screen
        Espresso.onView(ViewMatchers.withId(R.id.sessionCardView))
                .perform(ViewActions.click());

        // 2. Verify that the details screen is currently displayed
        Espresso.onView(ViewMatchers.withId(R.id.sessionDetailsLayout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // 3. Click the system back button
        Espresso.pressBack();

        // 4. Check if it successfully navigates back to the outer list screen
        Espresso.onView(ViewMatchers.withId(R.id.studentDashboardLayout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testShowErrorStateWhenDetailsFailToLoad() {
        // AC_2_5: Show error state when session details fail to load
        // Note: To make this test pass in a real app run, you might need to
        // simulate a network disconnection or have a mock error state triggered.
        Espresso.onView(ViewMatchers.withId(R.id.sessionCardView))
                .perform(ViewActions.click());

        // Assuming loading fails, check if the error message TextView is displayed
        Espresso.onView(ViewMatchers.withId(R.id.textErrorMessage))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}