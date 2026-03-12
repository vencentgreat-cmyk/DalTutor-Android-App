package com.example.daltutor.tutorials;

import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FirebaseTutorialRepositoryTest {

    @Mock private FirebaseDatabase  mockDatabase;
    @Mock private DatabaseReference mockRootRef;
    @Mock private DatabaseReference mockTutorialsRef;
    @Mock private DatabaseReference mockPushRef;

    @Mock private DatabaseReference mockSpecificTutorialRef;
    @Mock private DatabaseReference mockRegisteredUsersRef;
    @Mock private DatabaseReference mockSpecificUserRef;

    private FirebaseTutorialRepository repository;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        when(mockDatabase.getReference())        .thenReturn(mockRootRef);
        when(mockRootRef.child("tutorials"))     .thenReturn(mockTutorialsRef);
        when(mockTutorialsRef.push())            .thenReturn(mockPushRef);
        when(mockPushRef.getKey())               .thenReturn("generated-push-key-123");
        when(mockPushRef.setValue(any()))        .thenReturn(null);
        doNothing().when(mockPushRef).setValue(any(), any());

        when(mockTutorialsRef.child(anyString())).thenReturn(mockSpecificTutorialRef);
        when(mockSpecificTutorialRef.child("registeredUsers")).thenReturn(mockRegisteredUsersRef);
        when(mockRegisteredUsersRef.child(anyString())).thenReturn(mockSpecificUserRef);

        repository = new FirebaseTutorialRepository(mockDatabase);
    }

    @Test
    public void saveTutorial_callsSetValueWithCorrectTutorial() {
        Tutorial tutorial = buildValidTutorial();

        repository.saveTutorial(tutorial, null);

        ArgumentCaptor<Tutorial> captor = ArgumentCaptor.forClass(Tutorial.class);
        verify(mockPushRef).setValue(captor.capture());

        Tutorial saved = captor.getValue();
        assertEquals("Intro to Linked Lists",          saved.getTitle());
        assertEquals("CSCI",                           saved.getClassSubjectCode());
        assertEquals("2110",                           saved.getClassNumericCode());
        assertEquals("A beginner-friendly walkthrough.", saved.getDescription());
        assertEquals("Goldberg",                       saved.getLocationName());
        assertEquals(44.6374, saved.getLatitude(),  0.0001);
        assertEquals(-63.5872, saved.getLongitude(), 0.0001);
        assertNotNull(saved.getDateTime());
        assertEquals("uid_tutor_001",                  saved.getCreatedBy());
    }

    @Test
    public void saveTutorial_navigatesToTutorialsNode() {
        repository.saveTutorial(buildValidTutorial(), null);

        verify(mockRootRef).child("tutorials");
        verify(mockTutorialsRef).push();
    }

    @Test
    public void saveTutorial_injectsGeneratedKeyIntoTutorial() {
        Tutorial tutorial = buildValidTutorial();

        repository.saveTutorial(tutorial, null);

        // repository must write the push key back onto the model
        assertEquals("generated-push-key-123", tutorial.getId());
    }

    @Test
    public void saveTutorial_withListener_callsSetValueWithListener() {
        DatabaseReference.CompletionListener listener = (error, ref) -> {};

        repository.saveTutorial(buildValidTutorial(), listener);

        // two-arg setValue(Object, CompletionListener) must be used when a listener is provided
        verify(mockPushRef).setValue(any(), any(DatabaseReference.CompletionListener.class));
    }

    @Test
    public void registerUserForTutorial_updatesCorrectFirebasePath() {
        String tutorialId = "TUT_999";
        String studentId = "STUDENT_123";

        repository.registerUserForTutorial(tutorialId, studentId);

        verify(mockTutorialsRef).child(tutorialId);
        verify(mockSpecificTutorialRef).child("registeredUsers");
        verify(mockRegisteredUsersRef).child(studentId);
        verify(mockSpecificUserRef).setValue(true);
    }

    @Test
    public void getTutorial_targetsCorrectNode() {
        String tutorialId = "TUT_FETCH_1";

        repository.getTutorial(tutorialId);

        verify(mockTutorialsRef).child(tutorialId);
    }

    private Tutorial buildValidTutorial() {
        return new Tutorial(
                null,                            // id – assigned by repo
                "CSCI",                             // classSubjectCode
                "2110",                             // classNumericCode
                "Intro to Linked Lists",            // title
                "A beginner-friendly walkthrough.", // description
                "2026-03-15T14:00:00-07:00",        // dateTime
                "uid_tutor_001",                    // createdBy
                "Goldberg",                         // locationName
                44.6374,                            // latitude
                -63.5872,                           // longitude
                null                                // registeredUsers
        );
    }
}