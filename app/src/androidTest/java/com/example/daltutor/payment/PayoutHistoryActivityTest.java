package com.example.daltutor.payment;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.R;
import com.example.daltutor.ui.PayoutHistoryActivity;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PayoutHistoryActivityTest {

    private ActivityScenario<PayoutHistoryActivity> launchActivity() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(),
                PayoutHistoryActivity.class);
        return ActivityScenario.launch(intent);
    }

    @Test
    @Ignore("Implementation pending")
    public void recyclerView_isDisplayed() {
        try (ActivityScenario<PayoutHistoryActivity> scenario = launchActivity()) {
            onView(withId(R.id.rv_payment_history)).check(matches(isDisplayed()));
        }
    }

    @Test
    @Ignore("Implementation pending")
    public void activityLaunches_withoutCrashing() {
        try (ActivityScenario<PayoutHistoryActivity> scenario = launchActivity()) {
            onView(withId(R.id.rv_payment_history)).check(matches(isDisplayed()));
        }
    }
}