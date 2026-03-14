package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import com.example.daltutor.ui.RegistrationActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RegistrationUITest {

    @Rule
    public ActivityScenarioRule<RegistrationActivity> activityRule =
            new ActivityScenarioRule<>(RegistrationActivity.class);

    @Test
    public void testEmptyEmailAndShortPasswordShowsError() {
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText(""), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("123"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.checkBoxTutor))
                .perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withId(R.id.checkBoxStudent))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .check(ViewAssertions.matches(ViewMatchers.hasErrorText("Invalid email format")));
        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .check(ViewAssertions.matches(ViewMatchers.hasErrorText("Password must be at least 6 characters and contain at least one letter and one number")));
    }

    @Test
    public void testRoleSelectionIsRequired() {
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText("test@dal.ca"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("password123"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.textViewRoleError))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .check(ViewAssertions.matches(ViewMatchers.withText("Please select at least one role")));
    }

    @Test
    public void testEmailAlreadyInUseShowsErrorOnEmailField() {
        // register user once
        String duplicateEmail = "duplicate@dal.ca";

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText(duplicateEmail), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("password123"),
                        ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.checkBoxTutor))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        // wait for registration to complete
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // register user second time
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.clearText());
        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.clearText());

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText(duplicateEmail), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("password456"),
                        ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.checkBoxStudent))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        // wait for registration to fail
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .check(ViewAssertions.matches(ViewMatchers.hasErrorText("Email is already registered")));

        // verify duplicate error was caught
        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .check(ViewAssertions.matches(ViewMatchers
                        .hasErrorText("Email is already registered")));

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .check(ViewAssertions.matches(ViewMatchers.hasFocus()));
    }
}