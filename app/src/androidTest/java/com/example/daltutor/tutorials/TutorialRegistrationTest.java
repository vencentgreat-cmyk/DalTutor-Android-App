package com.example.daltutor.tutorials;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;

// targeting a detail activity rather than MainActivity

import com.example.daltutor.ui.TutorialDetailActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class TutorialRegistrationTest {

    @Rule
    public ActivityScenarioRule<TutorialDetailActivity> activityRule =
            new ActivityScenarioRule<>(TutorialDetailActivity.class);

    @Test
    public void testRegisterButtonIsVisible() {
        // ac1: register button is visible on details page
        Espresso.onView(ViewMatchers.withText("Register"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testTutorialNotFoundMessage() {
        // ac2: error message if tutorial doesn't exist
        Espresso.onView(ViewMatchers.withText("Tutorial Not Found"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testTutorialFullMessage() {
        // ac3: error message when tutorial is full
        Espresso.onView(ViewMatchers.withText("Register")).perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withText("Tutorial Full"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testRegistrationSuccessfulMessage() {
        // ac4/ac5: success flow and message
        Espresso.onView(ViewMatchers.withText("Register")).perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withText("Registration Successful!"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}