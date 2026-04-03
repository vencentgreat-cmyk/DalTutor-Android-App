package com.example.daltutor;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.ui.UserPreferencesActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class UserPreferencesActivityUITest {

    @Rule
    public ActivityScenarioRule<UserPreferencesActivity> activityRule =
            new ActivityScenarioRule<>(UserPreferencesActivity.class);

    @Test
    public void uiElementsVisibleTest() {
        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_input))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.pref_course_input))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_btn))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.pref_course_btn))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.pref_save))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void tutorPreferenceSavedSuccessfully() {
        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_input))
                .perform(ViewActions.typeText("James Tutor"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_btn))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.pref_save))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("James Tutor"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void coursePreferenceSavedSuccessfully() {
        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_input))
                .perform(ViewActions.typeText("CSCI 3130"), ViewActions.closeSoftKeyboard());

        Espresso.onView(ViewMatchers.withId(R.id.pref_tutor_btn))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withId(R.id.pref_save))
                .perform(ViewActions.click());

        Espresso.onView(ViewMatchers.withText("CSCI 3130"))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }
}
