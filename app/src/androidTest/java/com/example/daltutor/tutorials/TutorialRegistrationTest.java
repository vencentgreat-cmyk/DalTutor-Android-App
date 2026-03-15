package com.example.daltutor.tutorials;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.TutorialDetailActivity;

import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * UI tests for the Tutorial Registration flow (Story 5).
 * Adheres to DalTutor architectural standards using ID-based matching.
 */
@RunWith(AndroidJUnit4.class)
public class TutorialRegistrationTest {

    @Rule
    public ActivityScenarioRule<TutorialDetailActivity> activityRule =
            new ActivityScenarioRule<>(TutorialDetailActivity.class);

    /**
     * AC_5_1: Verify the registration button is visible to the student.
     */
    @Test
    public void testRegisterButtonIsVisible() {
        onView(withId(R.id.tutorialRegisterButton))
                .check(matches(isDisplayed()));
    }

    /**
     * AC_5_3: Verify error feedback when the tutorial is full.
     */
    @Ignore("Red Phase: Implementation pending in TutorialDetailActivity")
    @Test
    public void testTutorialFullMessage() {
        // Assume the activity is launched in a state where the tutorial is full
        onView(withId(R.id.tutorialRegisterButton)).perform(click());

        onView(withId(R.id.tvStatusMessage))
                .check(matches(withText("This tutorial is currently full.")))
                .check(matches(isDisplayed()));
    }

    /**
     * AC_5_5: Verify successful registration feedback.
     */
    @Ignore("Red Phase: Implementation pending in TutorialDetailActivity")
    @Test
    public void testRegistrationSuccessfulMessage() {
        onView(withId(R.id.tutorialRegisterButton)).perform(click());

        onView(withId(R.id.tvStatusMessage))
                .check(matches(withText("Registration Successful!")))
                .check(matches(isDisplayed()));
    }
}