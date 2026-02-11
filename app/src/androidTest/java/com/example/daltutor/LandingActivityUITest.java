package com.example.daltutor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.intent.matcher.IntentMatchers;
import androidx.test.espresso.matcher.ViewMatchers;
import com.example.daltutor.ui.LandingActivity;
import com.example.daltutor.ui.RegistrationActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LandingActivityUITest {

    @Rule
    public ActivityScenarioRule<LandingActivity> activityRule =
            new ActivityScenarioRule<>(LandingActivity.class);

    @Before
    public void setup() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testWelcomeMessageIsDisplayed() {
        Espresso.onView(ViewMatchers.withId(R.id.welcome_message))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testSignupButtonIsDisplayed() {
        Espresso.onView(ViewMatchers.withId(R.id.signup_button))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testLoginButtonIsDisplayed() {
        Espresso.onView(ViewMatchers.withId(R.id.login_button))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testSignupButtonNavigatesToRegistrationActivity() {
        Espresso.onView(ViewMatchers.withId(R.id.signup_button))
                .perform(ViewActions.click());

        Intents.intended(IntentMatchers.hasComponent(RegistrationActivity.class.getName()));
    }

    @Ignore
    @Test
    public void testSignupButtonNavigatesToLoginActivity() {
        Espresso.onView(ViewMatchers.withId(R.id.login_button))
                .perform(ViewActions.click());

        // TODO: Make this test functional once the LoginActivity is on main
        // Intents.intended(IntentMatchers.hasComponent(LoginActivity.class.getName()));
    }
}