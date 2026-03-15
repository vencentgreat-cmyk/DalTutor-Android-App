package com.example.daltutor.tutorials;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.TutorialDetailActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class TutorialRegistrationTest {

    private void waitABit() {
        try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    @Test
    public void testRegisterButtonIsVisible() {
        try (ActivityScenario<TutorialDetailActivity> scenario =
                     ActivityScenario.launch(TutorialDetailActivity.class)) {
            onView(withId(R.id.tutorialRegisterButton)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testTutorialNotFoundMessage() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), TutorialDetailActivity.class);
        intent.putExtra("TEST_SCENARIO", "NOT_FOUND");

        try (ActivityScenario<TutorialDetailActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tutorialRegisterButton)).perform(click());
            waitABit();
            onView(withId(R.id.tvStatusMessage))
                    .check(matches(withText("Tutorial Not Found")))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void testTutorialFullMessage() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), TutorialDetailActivity.class);
        intent.putExtra("TEST_SCENARIO", "FULL");

        try (ActivityScenario<TutorialDetailActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tutorialRegisterButton)).perform(click());
            waitABit();
            onView(withId(R.id.tvStatusMessage))
                    .check(matches(withText("Tutorial Full")))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void testRegistrationSuccessfulMessage() {
        // Send the SUCCESS scenario so it doesn't fail on a null Auth token
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), TutorialDetailActivity.class);
        intent.putExtra("TEST_SCENARIO", "SUCCESS");

        try (ActivityScenario<TutorialDetailActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tutorialRegisterButton)).perform(click());
            waitABit();
            onView(withId(R.id.tvStatusMessage))
                    .check(matches(withText("Registration Successful!")))
                    .check(matches(isDisplayed()));
        }
    }
}