package com.example.daltutor.data;

import com.example.daltutor.model.Student;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public interface UserRepository {


    void saveUserRating(Student user, DatabaseReference.CompletionListener completionListener);

    interface UserCallback {
        void onSuccess(List<Student> users);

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
