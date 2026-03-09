package com.example.daltutor.tutorials;

import static org.junit.Assert.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.daltutor.model.Tutorial;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.core.TutorialSearchFilter;
import com.example.daltutor.ui.TutorialSearchViewModel;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TutorialSearchViewModelIntegrationTest {

    @Rule
    public InstantTaskExecutorRule instantTaskRule = new InstantTaskExecutorRule();

    @Mock
    private TutorialRepository mockRepository;

    private TutorialSearchViewModel viewModel;
    private List<Tutorial> allTutorials;

    // Halifax reference point (same as ProximitySortTest)
    private static final double REF_LAT = 44.6366;
    private static final double REF_LNG = -63.5917;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        viewModel = new TutorialSearchViewModel(mockRepository, new TutorialSearchFilter());

        allTutorials = Arrays.asList(
                makeTutorial("t1", "CSCI", "2110", "Intro to Linked Lists",
                        "Walkthrough of linked list concepts.",
                        "2026-03-15T14:00:00-07:00", 44.637, -63.587),

                makeTutorial("t2", "CSCI", "3120", "Data Structures",
                        "Trees, heaps, and hash tables.",
                        "2026-03-13T09:00:00-07:00", 44.652, -63.617),

                makeTutorial("t3", "MATH", "1010", "Calculus I",
                        "Derivatives and integrals.",
                        "2026-03-20T11:00:00-07:00", 46.250, -63.130),

                makeTutorial("t4", "PHYS", "1010", "Intro Physics",
                        "Kinematics and dynamics.",
                        "2026-03-10T08:00:00-07:00", 44.700, -63.600)
        );
    }
    private Tutorial makeTutorial(String id, String subject, String numeric,
                                  String title, String description,
                                  String dateTime, double lat, double lng) {
        Tutorial t = new Tutorial();
        t.setId(id);
        t.setClassSubjectCode(subject);
        t.setClassNumericCode(numeric);
        t.setTitle(title);
        t.setDescription(description);
        t.setDateTime(dateTime);
        t.setCreatedBy("uid_" + id);
        t.setLocationName("Loc " + id);
        t.setLatitude(lat);
        t.setLongitude(lng);
        return t;
    }

    // AC1: Full list arrives in LiveData after successful DB fetch
    @Test
    @Ignore("Implementation pending")
    public void ac1_loadTutorials_allTutorialsInLiveData() {
        ArgumentCaptor<TutorialRepository.TutorialCallback> captor =
                ArgumentCaptor.forClass(TutorialRepository.TutorialCallback.class);

        viewModel.loadTutorials();
        Mockito.verify(mockRepository).fetchAllTutorials(captor.capture());
        captor.getValue().onSuccess(allTutorials);

        assertEquals(4, viewModel.getTutorials().getValue().size());
    }

    // AC2: Subject-only filter returns correct subset
    @Test
    @Ignore("Implementation pending")
    public void ac2_searchByCourseCode_subjectOnly_returnsCorrectSubset() {
        viewModel.searchByCourseCode(allTutorials, "CSCI", "");

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertNotNull(result);
        assertEquals(2, result.size());
        for (Tutorial t : result) assertEquals("CSCI", t.getClassSubjectCode());
    }

    // AC2: Subject + numeric filter returns exact course
    @Test
    @Ignore("Implementation pending")
    public void ac2_searchByCourseCode_subjectAndNumeric_returnsExactCourse() {
        viewModel.searchByCourseCode(allTutorials, "CSCI", "2110");

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertEquals(1, result.size());
        assertEquals("Intro to Linked Lists", result.get(0).getTitle());
    }

    // AC3: Keyword search on title returns matches
    @Test
    @Ignore("Implementation pending")
    public void ac3_searchBySubjectMatter_keywordInTitle_returnsMatch() {
        viewModel.searchBySubjectMatter(allTutorials, "Calculus");

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertEquals(1, result.size());
        assertEquals("t3", result.get(0).getId());
    }

    // AC3: Keyword search on description returns matches
    @Test
    @Ignore("Implementation pending")
    public void ac3_searchBySubjectMatter_keywordInDescription_returnsMatch() {
        viewModel.searchBySubjectMatter(allTutorials, "heaps");

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertEquals(1, result.size());
        assertEquals("t2", result.get(0).getId());
    }

    // AC4: Date sort returns earliest tutorial first
    @Test
    @Ignore("Implementation pending")
    public void ac4_sortByDateTime_earliestTutorialIsFirst() {
        viewModel.sortByDateTime(allTutorials);

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertNotNull(result);
        // t4 = 2026-03-10 is earliest
        assertEquals("t4", result.get(0).getId());
    }

    // AC4: Date sort returns latest tutorial last
    @Test
    @Ignore("Implementation pending")
    public void ac4_sortByDateTime_latestTutorialIsLast() {
        viewModel.sortByDateTime(allTutorials);

        List<Tutorial> result = viewModel.getTutorials().getValue();
        // t3 = 2026-03-20 is latest
        assertEquals("t3", result.get(result.size() - 1).getId());
    }

    // AC5: Distance sort returns nearest tutorial first
    @Test
    @Ignore("Implementation pending")
    public void ac5_sortByDistance_nearestTutorialIsFirst() {
        viewModel.sortByDistance(allTutorials, REF_LAT, REF_LNG);

        List<Tutorial> result = viewModel.getTutorials().getValue();
        assertNotNull(result);
        // t1 at (44.637, -63.587) is nearest to REF
        assertEquals("t1", result.get(0).getId());
    }

    // AC5: Distance sort places PEI tutorial farthest
    @Test
    @Ignore("Implementation pending")
    public void ac5_sortByDistance_farthestTutorialIsLast() {
        viewModel.sortByDistance(allTutorials, REF_LAT, REF_LNG);

        List<Tutorial> result = viewModel.getTutorials().getValue();
        // t3 at (46.250, -63.130) is in PEI – farthest
        assertEquals("t3", result.get(result.size() - 1).getId());
    }

    // Combined: Course code filter then date sort (realistic user flow)
    @Test
    @Ignore("Implementation pending")
    public void combined_filterBySubject_thenSortByDate() {
        // Step 1: filter CSCI
        viewModel.searchByCourseCode(allTutorials, "CSCI", "");
        List<Tutorial> csciTutorials = viewModel.getTutorials().getValue();
        assertEquals(2, csciTutorials.size());

        // Step 2: sort the filtered result by date
        viewModel.sortByDateTime(csciTutorials);
        List<Tutorial> sorted = viewModel.getTutorials().getValue();

        // t2 (2026-03-13) is before t1 (2026-03-15)
        assertEquals("t2", sorted.get(0).getId());
        assertEquals("t1", sorted.get(1).getId());
    }

    // combined: Keyword filter then distance sort (realistic user flow)
    @Test
    @Ignore("Implementation pending")
    public void combined_filterByKeyword_thenSortByDistance() {
        // "intro" matches t1 ("Intro to Linked Lists") and t4 ("Intro Physics")
        viewModel.searchBySubjectMatter(allTutorials, "intro");
        List<Tutorial> introTutorials = viewModel.getTutorials().getValue();
        assertEquals(2, introTutorials.size());

        viewModel.sortByDistance(introTutorials, REF_LAT, REF_LNG);
        List<Tutorial> sorted = viewModel.getTutorials().getValue();

        // t1 (44.637, -63.587) is closer than t4 (44.700, -63.600)
        assertEquals("t1", sorted.get(0).getId());
    }
}