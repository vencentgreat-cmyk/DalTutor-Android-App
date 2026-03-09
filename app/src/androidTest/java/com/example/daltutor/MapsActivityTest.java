package com.example.daltutor;

import androidx.lifecycle.Lifecycle;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.pressImeActionButton;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.junit.Assert.assertNotNull;

import android.view.View;

import com.example.daltutor.ui.MapsActivity;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class MapsActivityTest {

    @Rule
    public ActivityScenarioRule<MapsActivity> activityRule =
            new ActivityScenarioRule<>(MapsActivity.class);

    @Test
    public void testMapIsDisplayed() {
        activityRule.getScenario().onActivity(activity -> {
            // check the fragment container instead of the map itself
            View mapContainer = activity.findViewById(R.id.map);
            assertNotNull(mapContainer);
        });
    }

    //uncomment the tests when search bar is implemented for map

    //@Test
//    public void testSearchBarIsDisplayed() {
//        onView(withId(R.id.searchBar)).check(matches(isDisplayed()));
//    }

//    @Test
//    public void testSearchNavigatesToResults() {
//        onView(withId(R.id.searchBar)).perform(click());
//        try { Thread.sleep(1000); } catch (InterruptedException e) {}
//        onView(withId(R.id.searchBar)).perform(typeText("Halifax"));
//        onView(withId(R.id.searchBar)).perform(pressImeActionButton());
//        try { Thread.sleep(2000); } catch (InterruptedException e) {}
//        onView(withId(R.id.map)).check(matches(isDisplayed()));
//    }
}