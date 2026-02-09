package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * UI Tests for User Story 1: Registration (AC1-3)
 * Following TDD: This is the failing "Red" phase.
 */
@RunWith(AndroidJUnit4.class)
public class RegistrationUITest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testEmptyEmailAndShortPasswordShowsError() {
        // AC1 & AC2: Attempt to register with invalid inputs
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText(""), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("123"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        // Verify that an error message is displayed (assuming you'll use setError on the EditText)
        Espresso.onView(ViewMatchers.withText("Invalid Email")).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        Espresso.onView(ViewMatchers.withText("Password too short")).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testRoleSelectionIsRequired() {
        // AC3: Ensure a role must be selected
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText("test@dal.ca"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("password123"), ViewActions.closeSoftKeyboard());

        // Do NOT select a role, just click register
        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        // Verify error message for role selection
        Espresso.onView(ViewMatchers.withText("Please select a role")).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}