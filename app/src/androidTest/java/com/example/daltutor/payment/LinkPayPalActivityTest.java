package com.example.daltutor.payment;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.LinkPayPalActivity;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LinkPayPalActivityTest {

    private ActivityScenario<LinkPayPalActivity> launchActivity() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(),
                LinkPayPalActivity.class);
        return ActivityScenario.launch(intent);
    }

    @Test
    @Ignore("Implementation pending")
    public void inputAndButton_areDisplayed() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email)).check(matches(isDisplayed()));
            onView(withId(R.id.btn_save_paypal)).check(matches(isDisplayed()));
        }
    }

    @Test
    @Ignore("Implementation pending")
    public void saveWithEmptyEmail_showsEmptyError() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.btn_save_paypal)).perform(click());

            onView(withId(R.id.text_status))
                    .check(matches(isDisplayed()))
                    .check(matches(withText(R.string.error_email_empty)));
        }
    }

    @Test
    @Ignore("Implementation pending")
    public void saveWithInvalidEmail_showsFormatError() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email))
                    .perform(typeText("not-an-email"), closeSoftKeyboard());

            onView(withId(R.id.btn_save_paypal)).perform(click());

            onView(withId(R.id.text_status))
                    .check(matches(isDisplayed()))
                    .check(matches(withText(R.string.error_email_invalid)));
        }
    }

    @Test
    @Ignore("Implementation pending")
    public void saveWithValidEmail_disablesButtonWhileLoading() {
        try (ActivityScenario<LinkPayPalActivity> scenario = launchActivity()) {
            onView(withId(R.id.input_paypal_email))
                    .perform(typeText("tutor@paypal.com"), closeSoftKeyboard());

            onView(withId(R.id.btn_save_paypal)).perform(click());

            onView(withId(R.id.btn_save_paypal)).check(matches(isNotEnabled()));
        }
    }
}