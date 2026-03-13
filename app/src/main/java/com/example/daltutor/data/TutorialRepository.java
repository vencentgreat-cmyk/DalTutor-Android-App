package com.example.daltutor.data;

import com.example.daltutor.model.Tutorial;
import java.util.List;
import com.google.firebase.database.DatabaseReference;

/**
 * Abstraction over Firebase Realtime Database "tutorials" node.
 * The real implementation attaches a ValueEventListener; tests supply a mock.
 */
public interface TutorialRepository {
    /**
     * Fetch all tutorials and deliver them via callback.
     */
    void fetchAllTutorials(TutorialCallback callback);

    interface TutorialCallback {
        void onSuccess(List<Tutorial> tutorials);
        void onFailure(Exception e);
    }

    void saveTutorial(Tutorial tutorial, DatabaseReference.CompletionListener completionListener);
}