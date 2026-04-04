package com.example.daltutor.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.daltutor.R;
import com.example.daltutor.data.FirebasePreferenceRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Activity for students to manage their tutoring preferences.
 * Adheres to ET5-ET9 requirements for CSCI3130.
 */
public class UserPreferencesActivity extends AppCompatActivity {

    private FirebasePreferenceRepository repository;
    private EditText subjectInput;
    private EditText skillLevelInput;
    private EditText tutorInput;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);

        initializeUI();
        repository = new FirebasePreferenceRepository();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        setupClearButtons();
        setupSaveButton();
        loadExistingData();
    }

    private void initializeUI() {
        subjectInput = findViewById(R.id.edit_text_subject);
        skillLevelInput = findViewById(R.id.edit_text_skill_level);
        tutorInput = findViewById(R.id.edit_text_tutor);
    }

    /**
     * Configures the ET5 clear buttons by refactoring repetitive logic
     * into a single helper to satisfy SonarQube DRY standards.
     */
    private void setupClearButtons() {
        setupSingleClearButton(R.id.btn_clear_subject, subjectInput, "preferredSubject", getString(R.string.label_subject));
        setupSingleClearButton(R.id.btn_clear_skill, skillLevelInput, "preferredSkillLevel", getString(R.string.label_course));
        setupSingleClearButton(R.id.btn_clear_tutor, tutorInput, "preferredTutor", getString(R.string.label_tutor));
    }

    private void setupSingleClearButton(int buttonId, EditText input, String dbKey, String label) {
        Button btn = findViewById(buttonId);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                input.setText("");
                if (currentUser != null) {
                    repository.removePreferenceField(currentUser.getUid(), dbKey, new FirebasePreferenceRepository.PreferenceCallback() {
                        @Override
                        public void onSuccess() {
                            showToast(getString(R.string.msg_remove_success, label));
                        }

                        @Override
                        public void onFailure(Exception e) {
                            showToast(getString(R.string.msg_remove_failed, e.getMessage()));
                        }
                    });
                }
            });
        }
    }

    private void setupSaveButton() {
        Button saveButton = findViewById(R.id.btn_save_preferences);
        saveButton.setOnClickListener(v -> {
            String subject = subjectInput.getText().toString().trim();
            String skillLevel = skillLevelInput.getText().toString().trim();
            String tutor = tutorInput.getText().toString().trim();

            if (subject.isEmpty() && skillLevel.isEmpty() && tutor.isEmpty()) {
                showToast(getString(R.string.error_no_selection));
                return;
            }

            if (currentUser != null) {
                repository.savePreferences(currentUser.getUid(), subject, skillLevel, tutor, new FirebasePreferenceRepository.PreferenceCallback() {
                    @Override
                    public void onSuccess() {
                        showToast(getString(R.string.msg_save_success));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        showToast("Error: " + e.getMessage());
                    }
                });
            } else {
                showToast(getString(R.string.error_not_logged_in));
            }
        });
    }

    private void loadExistingData() {
        if (currentUser != null) {
            repository.loadPreferences(currentUser.getUid(), new FirebasePreferenceRepository.LoadPreferenceCallback() {
                @Override
                public void onLoaded(String subject, String skillLevel, String tutor) {
                    subjectInput.setText(subject);
                    skillLevelInput.setText(skillLevel);
                    tutorInput.setText(tutor);
                }

                @Override
                public void onFailure(Exception e) {
                    showToast(getString(R.string.error_load_failed));
                }
            });
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}