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
        // Checks that all three text boxes and the button are on the screen
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_subject))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.edit_text_skill_level))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.edit_text_tutor))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        Espresso.onView(ViewMatchers.withId(R.id.btn_save_preferences))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void inputAndSavePreferencesTest() {
        // Types in a subject
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_subject))
                .perform(ViewActions.typeText("CSCI"), ViewActions.closeSoftKeyboard());

        // Types in a course code
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_skill_level))
                .perform(ViewActions.typeText("3130"), ViewActions.closeSoftKeyboard());

        // Types in a preferred tutor
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_tutor))
                .perform(ViewActions.typeText("James Tutor"), ViewActions.closeSoftKeyboard());

        // Clicks your save button
        Espresso.onView(ViewMatchers.withId(R.id.btn_save_preferences))
                .perform(ViewActions.click());

        // Verifies the text remained in the boxes after clicking save
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_subject))
                .check(ViewAssertions.matches(ViewMatchers.withText("CSCI")));

        Espresso.onView(ViewMatchers.withId(R.id.edit_text_tutor))
                .check(ViewAssertions.matches(ViewMatchers.withText("James Tutor")));
    }

    @Test
    public void clearSubjectPreferenceTest() {
        // 1. Type something in first
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_subject))
                .perform(ViewActions.typeText("CSCI"), ViewActions.closeSoftKeyboard());

        // 2. Click the 'X' button next to it
        Espresso.onView(ViewMatchers.withId(R.id.btn_clear_subject))
                .perform(ViewActions.click());

        // 3. Verify the box is now empty
        Espresso.onView(ViewMatchers.withId(R.id.edit_text_subject))
                .check(ViewAssertions.matches(ViewMatchers.withText("")));
    }
}