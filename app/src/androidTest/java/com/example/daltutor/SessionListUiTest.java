package com.example.daltutor;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.ui.SessionListActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SessionListUiTest {

    @Rule
    public ActivityScenarioRule<SessionListActivity> activityRule =
            new ActivityScenarioRule<>(SessionListActivity.class);

    @Test
    public void headerTextView_isDisplayed() {
        onView(withId(R.id.session_list_header))
                .check(matches(isDisplayed()));
    }

    @Test
    public void headerTextView_hasCorrectText() {
        onView(withId(R.id.session_list_header))
                .check(matches(withText(R.string.display_session_header)));
    }

    @Test
    public void sessionList_isDisplayed(){
        onView(withId(R.id.session_list))
                .check(matches(isDisplayed()));
    }

    @Test
    public void sessionList_sessionNameIsDisplayed(){
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("Calculus"))));
    }

    @Test
    public void sessionList_sessionDateIsDisplayed(){
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("2026-3-20"))));
    }

    @Test
    public void sessionList_sessionTimeIsDisplayed(){
        onData(anything()).inAdapterView(withId(R.id.session_list)).
                atPosition(0).check(matches(withText(containsString("2:30 pm"))));
    }

    @Test
    public void sessionList_sessionLocationIsDisplayed(){
        onData(anything()).inAdapterView(withId(R.id.session_list)).
                atPosition(0).check(matches(withText(containsString("McCain Room 101"))));
    }

    @Test
    public void sessionList_navigateToTutorActivityOnClick(){
        onData(anything()).inAdapterView(withId(R.id.session_list)).
                atPosition(0).perform(click());

        onView(withId(R.id.registered_students)).check(matches(isDisplayed()));
    }
}
