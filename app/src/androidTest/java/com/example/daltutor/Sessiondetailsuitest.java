package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;

// TODO (UI Developer): Replace this import with the actual Tutorial Detail Activity class
// import com.example.daltutor.ui.TutorialDetailActivity;

// TODO (UI Developer): Replace this import with the actual Student Dashboard Activity
import com.example.daltutor.ui.StudentDashboardActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class Sessiondetailsuitest {

    // TODO (UI Developer): Replace StudentDashboardActivity with the correct
    // starting Activity once the tutorial list is implemented
    @Rule
    public ActivityScenarioRule<StudentDashboardActivity> activityRule =
            new ActivityScenarioRule<>(StudentDashboardActivity.class);

    /**
     * AC_2_1: Navigate from session list to details screen.
     * Taps a tutorial card in the list and verifies the detail screen appears.
     */
    @Test
    public void testNavigateFromListToDetailsScreen() {
        // Step 1: Tap a tutorial card in the session list
        // TODO (UI Developer): Replace PLACEHOLDER_session_list_item with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_session_list_item))
                .perform(ViewActions.click());

        // Step 2: Verify the detail screen root layout is displayed
        // TODO (UI Developer): Replace PLACEHOLDER_detail_root_layout with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_detail_root_layout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    /**
     * AC_2_2: Details screen displays all required fields.
     * Verifies that title, tutor name, date/time, and location are all visible.
     * Data comes from Firebase: tutorials/tutorial_001
     */
    @Test
    public void testDetailsScreenDisplaysAllRequiredFields() {
        // Navigate to detail screen first
        // TODO (UI Developer): Replace PLACEHOLDER_session_list_item with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_session_list_item))
                .perform(ViewActions.click());

        // Verify tutorial title is displayed
        // Expected value from Firebase: "Intro to Linked Lists"
        // TODO (UI Developer): Replace PLACEHOLDER_text_title with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_text_title))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .check(ViewAssertions.matches(ViewMatchers.withText("Intro to Linked Lists")));

        // Verify tutor name is displayed
        // TODO (UI Developer): Replace PLACEHOLDER_text_tutor_name with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_text_tutor_name))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // Verify date/time is displayed
        // Expected value from Firebase: "2026-03-15T14:00:00-07:00"
        // TODO (UI Developer): Replace PLACEHOLDER_text_date_time with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_text_date_time))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // Verify location name is displayed
        // Expected value from Firebase: "Goldberg"
        // TODO (UI Developer): Replace PLACEHOLDER_text_location with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_text_location))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .check(ViewAssertions.matches(ViewMatchers.withText("Goldberg")));
    }

    /**
     * AC_2_3: Show loading state while fetching session details.
     * Verifies that a progress bar appears immediately after tapping a tutorial card.
     */
    @Test
    public void testShowLoadingStateWhileFetchingDetails() {
        // Navigate to detail screen
        // TODO (UI Developer): Replace PLACEHOLDER_session_list_item with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_session_list_item))
                .perform(ViewActions.click());

        // Verify progress bar is shown while Firebase data is loading
        // TODO (UI Developer): Replace PLACEHOLDER_progress_bar with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_progress_bar))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    /**
     * AC_2_4: Back navigation returns from details to list screen.
     * Taps a card, opens detail screen, presses back, verifies return to dashboard.
     */
    @Test
    public void testBackNavigationReturnsToListScreen() {
        // Step 1: Navigate to detail screen
        // TODO (UI Developer): Replace PLACEHOLDER_session_list_item with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_session_list_item))
                .perform(ViewActions.click());

        // Step 2: Verify detail screen is showing
        // TODO (UI Developer): Replace PLACEHOLDER_detail_root_layout with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_detail_root_layout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // Step 3: Press back button
        Espresso.pressBack();

        // Step 4: Verify we returned to the student dashboard / session list
        // TODO (UI Developer): Replace PLACEHOLDER_student_dashboard_layout with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_student_dashboard_layout))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    /**
     * AC_2_5: Show error state when session details fail to load.
     * Verifies that an error message is displayed when Firebase data cannot be fetched.
     *
     * Note for UI Developer: This test requires either:
     * (a) A way to simulate network failure or Firebase error in the app, OR
     * (b) A test mode flag that triggers the error state automatically.
     * Please implement one of the above so this test can be triggered reliably.
     */
    @Test
    public void testShowErrorStateWhenDetailsFailToLoad() {
        // Navigate to detail screen
        // TODO (UI Developer): Replace PLACEHOLDER_session_list_item with real ID
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_session_list_item))
                .perform(ViewActions.click());

        // Verify error message TextView is displayed when loading fails
        // TODO (UI Developer): Replace PLACEHOLDER_text_error with real ID
        // Also ensure the Activity has logic to show this view on Firebase failure
        Espresso.onView(ViewMatchers.withId(R.id.PLACEHOLDER_text_error))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}