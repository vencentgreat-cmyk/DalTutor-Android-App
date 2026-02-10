//package com.example.daltutor.auth;
//
//import android.os.Bundle;
//import android.util.Log;
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.database.FirebaseDatabase;
//
///**
// * This acts as a "main" entry point for manually creating users.
// * Purely for testing, should NOT be in AndroidManifest.xml
// */
//public class AuthDebugActivity extends AppCompatActivity {
//
//    private static final String TAG = "AuthTestActivity";
//
//    private static final String USER1_EMAIL = "user1@test.com";
//    private static final String USER1_PASSWORD = "Password1";
//    private static final boolean USER1_IS_TUTOR = true;
//    private static final boolean USER1_IS_STUDENT = false;
//
//    private static final String USER2_EMAIL = "user2@test.com";
//    private static final String USER2_PASSWORD = "Password2";
//    private static final boolean USER2_IS_TUTOR = false;
//    private static final boolean USER2_IS_STUDENT = true;
//
//    private static final String USER3_EMAIL = "user3@test.com";
//    private static final String USER3_PASSWORD = "Password3";
//    private static final boolean USER3_IS_TUTOR = true;
//    private static final boolean USER3_IS_STUDENT = true;
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        FirebaseAuthRepository authRepository =
//                new FirebaseAuthRepository(
//                        FirebaseAuth.getInstance(),
//                        FirebaseDatabase.getInstance(),
//                        this
//                );
//
//        createUser(authRepository,
//                USER1_EMAIL,
//                USER1_PASSWORD,
//                USER1_IS_TUTOR,
//                USER1_IS_STUDENT,
//                "User 1");
//
//        createUser(authRepository,
//                USER2_EMAIL,
//                USER2_PASSWORD,
//                USER2_IS_TUTOR,
//                USER2_IS_STUDENT,
//                "User 2");
//
//        createUser(authRepository,
//                USER3_EMAIL,
//                USER3_PASSWORD,
//                USER3_IS_TUTOR,
//                USER3_IS_STUDENT,
//                "User 3");
//    }
//
//    private void createUser(FirebaseAuthRepository repo,
//                            String email,
//                            String password,
//                            boolean isTutor,
//                            boolean isStudent,
//                            String label) {
//
//        repo.createUser(email, password, isTutor, isStudent, new AuthRepository.AuthCallback() {
//            @Override
//            public void onSuccess(String userId) {
//                Log.d(TAG, label + " created successfully. UID = " + userId);
//            }
//
//            @Override
//            public void onFailure(String errorMessage) {
//                Log.e(TAG, label + " creation failed: " + errorMessage);
//            }
//        });
//    }
//}