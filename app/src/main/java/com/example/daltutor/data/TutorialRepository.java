package com.example.daltutor.data;

import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

/**
 * Abstraction over Firebase Realtime Database "tutorials" node.
 * The real implementation attaches a ValueEventListener; tests supply a mock.
 */
public interface TutorialRepository {

    /**
     * Fetch all tutorials and deliver them via callback.
     */
    void fetchAllTutorials(TutorialCallback callback);

    /**
     * Fetch only the tutorials created by the given tutor UID.
     */
    void fetchTutorialsByTutor(String tutorUid, TutorialCallback callback);

    /**
     * Fetch the registered students for a given tutorial ID.
     * Resolves each UID in registeredUsers to a full Student object.
     */
    void fetchStudentsForTutorial(String tutorialId, StudentCallback callback);

    /**
     * Fetch the tutor ID for a given tutorial ID.
     */
    void fetchTutorForTutorial(String tutorialId, TutorCallback callback);

    void saveTutorial(Tutorial tutorial, DatabaseReference.CompletionListener completionListener);

    interface TutorialCallback {
        void onSuccess(List<Tutorial> tutorials);

        void onFailure(Exception e);
    }

    interface StudentCallback {
        void onSuccess(List<Student> students);

        void onFailure(Exception e);
    }

    interface TutorCallback {
        void onSuccess(String tutorId);
        void onFailure(Exception e);
    }
}