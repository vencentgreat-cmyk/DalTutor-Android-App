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

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.model.Tutorial;
import com.example.daltutor.ui.SessionListActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SessionListUiTest {

    private TutorialRepository fakeRepository() {
        return new TutorialRepository() {
            @Override
            public void fetchTutorialsByTutor(String tutorUid, TutorialCallback callback) {
                List<Tutorial> tutorials = Arrays.asList(
                        new Tutorial.Builder()
                                .id("fake_001")
                                .title("Calculus")
                                .dateTime("2026-03-20T14:30:00-03:00")
                                .locationName("McCain Room 101")
                                .maxCapacity(30)
                                .build(),
                        new Tutorial.Builder()
                                .id("fake_002")
                                .title("French")
                                .dateTime("2026-03-22T10:00:00-03:00")
                                .locationName("McCain Room 103")
                                .maxCapacity(20)
                                .build(),
                        new Tutorial.Builder()
                                .id("fake_003")
                                .title("Calculus")
                                .dateTime("2026-03-20T13:15:00-03:00")
                                .locationName("McCain Room 105")
                                .maxCapacity(25)
                                .build()
                );
                callback.onSuccess(tutorials);
            }

            @Override
            public void fetchAllTutorials(TutorialCallback callback) {
                /* Overwritten in testing */
            }

            @Override
            public void fetchStudentsForTutorial(String tutorialId, StudentCallback callback) {
                /* Overwritten in testing */
            }

            @Override
            public void fetchTutorForTutorial(String tutorialId, TutorCallback callback) {
                /* Overwritten in testing */
            }

            @Override
            public void saveTutorial(Tutorial tutorial,
                                     com.google.firebase.database.DatabaseReference.CompletionListener listener) {
                /* Overwritten in testing */
            }
        };
    }

    @Before
    public void setUp() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                SessionListActivity.class
        );
        ActivityScenario<SessionListActivity> scenario = ActivityScenario.launch(intent);
        scenario.onActivity(activity -> {
            activity.setRepository(fakeRepository());
            activity.setCurrentUid("fake_uid");
            activity.runOnUiThread(activity::loadSessions);
        });
    }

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
    public void sessionList_isDisplayed() {
        onView(withId(R.id.session_list))
                .check(matches(isDisplayed()));
    }

    @Test
    public void sessionList_sessionNameIsDisplayed() {
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("Calculus"))));
    }

    @Test
    public void sessionList_sessionDateIsDisplayed() {
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("Mar 20, 2026"))));
    }

    @Test
    public void sessionList_sessionTimeIsDisplayed() {
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("2:30 PM"))));
    }

    @Test
    public void sessionList_sessionLocationIsDisplayed() {
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).check(matches(withText(containsString("McCain Room 101"))));
    }

    @Test
    public void sessionList_navigateToTutorActivityOnClick() {
        onData(anything()).inAdapterView(withId(R.id.session_list))
                .atPosition(0).perform(click());
        onView(withId(R.id.main)).check(matches(isDisplayed()));
    }
}