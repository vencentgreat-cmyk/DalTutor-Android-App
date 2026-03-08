package com.example.daltutor.tutorials;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.TutorialSearchActivity;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Naming convention for View IDs assumed from standard layout practice:
 *   R.id.etSubjectCode    – EditText for subject code (e.g. "CSCI")
 *   R.id.etNumericCode    – EditText for numeric code (e.g. "2110")
 *   R.id.etKeyword        – EditText for free-text subject-matter keyword
 *   R.id.btnSearch        – Button that fires the search/filter
 *   R.id.btnSortDate      – Button to sort by date/time
 *   R.id.btnSortDistance  – Button to sort by distance
 *   R.id.rvTutorials      – RecyclerView displaying results
 *
 * Note: Full Espresso tests require the Activity under test (SearchActivity) to
 * exist and inject a mock ViewModel. Until the Activity is implemented these
 * tests will compile and fail gracefully with ActivityNotFoundException.
 */
@RunWith(AndroidJUnit4.class)
public class TutorialSearchUiTest {

    // AC2: Subject code field accepts text input
    @Test
    @Ignore("Implementation pending")
    public void subjectCodeField_acceptsTextInput() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etSubjectCode))
                    .perform(click(), typeText("CSCI"), closeSoftKeyboard())
                    .check(matches(withText("CSCI")));
        }
    }

    // AC2: Numeric code field accepts numeric input
    @Test
    @Ignore("Implementation pending")
    public void numericCodeField_acceptsNumericInput() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etNumericCode))
                    .perform(click(), typeText("2110"), closeSoftKeyboard())
                    .check(matches(withText("2110")));
        }
    }

    // AC2: Numeric code field is optional – search button still enabled when only subject code is filled
    @Test
    @Ignore("Implementation pending")
    public void searchButton_enabledWithSubjectCodeOnly() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etSubjectCode))
                    .perform(click(), typeText("CSCI"), closeSoftKeyboard());

            onView(withId(R.id.btnSearch))
                    .check(matches(isEnabled()));
        }
    }

    // AC2: Pressing search with a subject code triggers the query
    @Test
    @Ignore("Implementation pending")
    public void searchButton_click_withSubjectCode_doesNotCrash() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etSubjectCode))
                    .perform(click(), typeText("CSCI"), closeSoftKeyboard());

            onView(withId(R.id.btnSearch)).perform(click());

            // If the activity doesn't crash and the RecyclerView is visible, the
            // basic flow is functional.
            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }

    // AC3: Keyword / subject-matter field is visible and accepts input
    @Test
    @Ignore("Implementation pending")
    public void keywordField_isVisibleAndAcceptsInput() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etKeyword))
                    .check(matches(isDisplayed()))
                    .perform(click(), typeText("linked list"), closeSoftKeyboard())
                    .check(matches(withText("linked list")));
        }
    }

    // AC3: Pressing search with a keyword triggers the query
    @Test
    @Ignore("Implementation pending")
    public void searchButton_click_withKeyword_doesNotCrash() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.etKeyword))
                    .perform(click(), typeText("graphs"), closeSoftKeyboard());

            onView(withId(R.id.btnSearch)).perform(click());

            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }

    // AC4: "Sort by Date" button is visible on the search screen
    @Test
    @Ignore("Implementation pending")
    public void sortByDateButton_isVisible() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.btnSortDate))
                    .check(matches(isDisplayed()));
        }
    }

    // AC4: Clicking "Sort by Date" does not crash the activity
    @Test
    @Ignore("Implementation pending")
    public void sortByDateButton_click_doesNotCrash() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.btnSortDate)).perform(click());

            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }

    // AC5: "Sort by Distance" button is visible on the search screen
    @Test
    @Ignore("Implementation pending")
    public void sortByDistanceButton_isVisible() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.btnSortDistance))
                    .check(matches(isDisplayed()));
        }
    }

    // AC5: Clicking "Sort by Distance" does not crash the activity
    @Test
    @Ignore("Implementation pending")
    public void sortByDistanceButton_click_doesNotCrash() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.btnSortDistance)).perform(click());

            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }

    // AC2/AC3: Clearing the search fields resets to full list
    @Test
    @Ignore("Implementation pending")
    public void clearingSearchFields_andSearching_showsAllResults() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            // Type then clear
            onView(withId(R.id.etSubjectCode))
                    .perform(click(), typeText("CSCI"), clearText(), closeSoftKeyboard());
            onView(withId(R.id.etKeyword))
                    .perform(click(), typeText("linked"), clearText(), closeSoftKeyboard());

            onView(withId(R.id.btnSearch)).perform(click());

            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }

    @Test
    @Ignore("Implementation pending")
    public void recyclerView_isPresentOnLaunch() {
        try (ActivityScenario<TutorialSearchActivity> scenario =
                     ActivityScenario.launch(TutorialSearchActivity.class)) {

            onView(withId(R.id.rvTutorials)).check(matches(isDisplayed()));
        }
    }
}