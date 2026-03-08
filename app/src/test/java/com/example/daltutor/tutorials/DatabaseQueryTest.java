package com.example.daltutor.tutorials;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.ui.TutorialSearchViewModel;
import com.example.daltutor.core.TutorialSearchFilter;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Assumptions:
 *  - TutorialRepository is an interface; the real impl talks to Firebase.
 *  - SearchViewModel.loadTutorials() triggers the repository call.
 *  - LiveData.getValue() is used to inspect results (no Observer needed in unit tests).
 */
@RunWith(MockitoJUnitRunner.class)
public class DatabaseQueryTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();
    @Mock
    private TutorialRepository mockRepository;

    private TutorialSearchViewModel viewModel;
    private List<Tutorial> sampleTutorials;

    @Before
    public void setUp() {
        viewModel = new TutorialSearchViewModel(mockRepository, new TutorialSearchFilter());

        sampleTutorials = Arrays.asList(
                makeTutorial("t1", "CSCI", "2110", "Intro to Linked Lists",
                        "2026-03-15T14:00:00-07:00", 44.637, -63.587),
                makeTutorial("t2", "MATH", "1010", "Calculus Basics",
                        "2026-03-16T10:00:00-07:00", 44.640, -63.590)
        );
    }

    private Tutorial makeTutorial(String id, String subject, String numeric,
                                  String title, String dateTime,
                                  double lat, double lng) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode(subject);
        t.setClassNumericCode(numeric);
        t.setTitle(title);
        t.setDescription("Description for " + title);
        t.setDateTime(dateTime);
        t.setCreatedBy("uid_" + id);
        t.setLocationName("Location " + id);
        t.setLatitude(lat);
        t.setLongitude(lng);
        return t;
    }

    // AC1: Repository is called exactly once when loadTutorials() fires
    @Test
    @Ignore("Implementation pending")
    public void loadTutorials_callsRepository_exactly_once() {
        viewModel.loadTutorials();

        verify(mockRepository, times(1)).fetchAllTutorials(any());
    }

    // AC1: Successful fetch posts the full tutorial list to LiveData
    @Test
    @Ignore("Implementation pending")
    public void loadTutorials_onSuccess_postsListToLiveData() {
        // Arrange: capture the callback and invoke it synchronously
        ArgumentCaptor<TutorialRepository.TutorialCallback> captor =
                ArgumentCaptor.forClass(TutorialRepository.TutorialCallback.class);

        viewModel.loadTutorials();
        verify(mockRepository).fetchAllTutorials(captor.capture());

        // Act: simulate Firebase returning data
        captor.getValue().onSuccess(sampleTutorials);

        // Assert
        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertNotNull("LiveData should not be null after success", result);
        assertEquals("All tutorials from DB should be present", 2, result.size());
    }

    // AC1: An empty database returns an empty list (not null / crash)
    @Test
    @Ignore("Implementation pending")
    public void loadTutorials_emptyDatabase_postsEmptyList() {
        ArgumentCaptor<TutorialRepository.TutorialCallback> captor =
                ArgumentCaptor.forClass(TutorialRepository.TutorialCallback.class);

        viewModel.loadTutorials();
        verify(mockRepository).fetchAllTutorials(captor.capture());
        captor.getValue().onSuccess(Collections.emptyList());

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertNotNull(result);
        assertTrue("Empty DB should yield empty list", result.isEmpty());
    }

    // AC1: Firebase failure posts an error message to errorLiveData
    @Test
    @Ignore("Implementation pending")
    public void loadTutorials_onFailure_postsErrorMessage() {
        ArgumentCaptor<TutorialRepository.TutorialCallback> captor =
                ArgumentCaptor.forClass(TutorialRepository.TutorialCallback.class);

        viewModel.loadTutorials();
        verify(mockRepository).fetchAllTutorials(captor.capture());
        captor.getValue().onFailure(new Exception("Network error"));

        String error = viewModel.getError().getValue();
        assertNotNull("Error LiveData should contain a message", error);
        assertEquals("Network error", error);
    }

    // AC1: Each returned tutorial preserves all Firebase fields
    @Test
    @Ignore("Implementation pending")
    public void loadTutorials_tutorialFieldsAreIntact() {
        ArgumentCaptor<TutorialRepository.TutorialCallback> captor =
                ArgumentCaptor.forClass(TutorialRepository.TutorialCallback.class);

        viewModel.loadTutorials();
        verify(mockRepository).fetchAllTutorials(captor.capture());
        captor.getValue().onSuccess(sampleTutorials);

        Tutorial first = viewModel.getTutorials().getValue().get(0);
        assertEquals("t1",              first.getId());
        assertEquals("CSCI",            first.getClassSubjectCode());
        assertEquals("2110",            first.getClassNumericCode());
        assertEquals("Intro to Linked Lists", first.getTitle());
    }

    // AC1: Repository is never called before loadTutorials() is invoked
    @Test
    @Ignore("Implementation pending")
    public void repository_notCalledBeforeLoad() {
        verifyNoInteractions(mockRepository);
    }


}