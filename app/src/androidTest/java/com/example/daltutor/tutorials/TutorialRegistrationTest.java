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
import androidx.test.espresso.IdlingRegistry;
import androidx.test.espresso.idling.CountingIdlingResource;

import com.example.daltutor.R;
import com.example.daltutor.ui.TutorialDetailActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class TutorialRegistrationTest {

    private final String scenario;
    private final String expectedMessage;

    public TutorialRegistrationTest(String scenario, String expectedMessage) {
        this.scenario = scenario;
        this.expectedMessage = expectedMessage;
    }

    @Parameterized.Parameters(name = "scenario={0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                { "NOT_FOUND", "Tutorial Not Found"      },
                { "FULL",      "Tutorial Full"           },
                { "SUCCESS",   "Registration Successful!" }
        });
    }

    private CountingIdlingResource idlingResource;

    @Before
    public void registerIdlingResource() {
        idlingResource = new CountingIdlingResource("TutorialRegistration");
        IdlingRegistry.getInstance().register(idlingResource);
    }

    @After
    public void unregisterIdlingResource() {
        IdlingRegistry.getInstance().unregister(idlingResource);
    }

    @Test
    public void testRegisterButtonIsVisible() {
        try (ActivityScenario<TutorialDetailActivity> ignored =
                     ActivityScenario.launch(TutorialDetailActivity.class)) {
            onView(withId(R.id.tutorialRegisterButton)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testStatusMessageAfterRegister() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), TutorialDetailActivity.class);
        intent.putExtra("TEST_SCENARIO", scenario);

        try (ActivityScenario<TutorialDetailActivity> ignored = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tutorialRegisterButton)).perform(click());
            onView(withId(R.id.tvStatusMessage))
                    .check(matches(withText(expectedMessage)))
                    .check(matches(isDisplayed()));
        }
    }
}