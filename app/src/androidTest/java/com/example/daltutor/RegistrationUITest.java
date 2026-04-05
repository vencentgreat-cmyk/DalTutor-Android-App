package com.example.daltutor;

import static org.awaitility.Awaitility.await;

import androidx.test.core.app.ActivityScenario;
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

import java.util.concurrent.TimeUnit;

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
        String duplicateEmail = "user_" + System.currentTimeMillis() + "@dal.ca";

        Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                .perform(ViewActions.typeText(duplicateEmail), ViewActions.closeSoftKeyboard());
        Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                .perform(ViewActions.typeText("password123"), ViewActions.closeSoftKeyboard());
        Espresso.onView(ViewMatchers.withId(R.id.checkBoxTutor)).perform(ViewActions.click());
        Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

        await().atMost(10, TimeUnit.SECONDS).until(() ->
                activityRule.getScenario().getState() == androidx.lifecycle.Lifecycle.State.DESTROYED
        );

        try (ActivityScenario<RegistrationActivity> secondScenario = ActivityScenario.launch(RegistrationActivity.class)) {

            Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                    .perform(ViewActions.typeText(duplicateEmail), ViewActions.closeSoftKeyboard());
            Espresso.onView(ViewMatchers.withId(R.id.editTextPassword))
                    .perform(ViewActions.typeText("password456"), ViewActions.closeSoftKeyboard());
            Espresso.onView(ViewMatchers.withId(R.id.checkBoxStudent)).perform(ViewActions.click());
            Espresso.onView(ViewMatchers.withId(R.id.buttonRegister)).perform(ViewActions.click());

            await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
                Espresso.onView(ViewMatchers.withId(R.id.editTextEmail))
                        .check(ViewAssertions.matches(ViewMatchers.hasErrorText("Email is already registered")));
            });
        }
    }
}