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

public class UserPreferencesActivity extends AppCompatActivity {

    private FirebasePreferenceRepository repository;
    private EditText subjectInput;
    private EditText skillLevelInput;
    private EditText tutorInput;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences); // Make sure this matches your XML file name!

        // Link to your UI elements
        subjectInput = findViewById(R.id.edit_text_subject);
        skillLevelInput = findViewById(R.id.edit_text_skill_level);
        tutorInput = findViewById(R.id.edit_text_tutor);
        saveButton = findViewById(R.id.btn_save_preferences);

        // Link to the new 'Clear' X buttons
        Button clearSubjectBtn = findViewById(R.id.btn_clear_subject);
        Button clearSkillBtn = findViewById(R.id.btn_clear_skill);
        Button clearTutorBtn = findViewById(R.id.btn_clear_tutor);

        // Initialize the repository
        repository = new FirebasePreferenceRepository();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // --- ET5: Clear Buttons Logic ---

        clearSubjectBtn.setOnClickListener(v -> {
            subjectInput.setText(""); // Clear the UI instantly
            if (currentUser != null) {
                repository.removePreferenceField(currentUser.getUid(), "preferredSubject", new FirebasePreferenceRepository.PreferenceCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserPreferencesActivity.this, "Subject removed", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(UserPreferencesActivity.this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        clearSkillBtn.setOnClickListener(v -> {
            skillLevelInput.setText(""); // Clear the UI instantly
            if (currentUser != null) {
                repository.removePreferenceField(currentUser.getUid(), "preferredSkillLevel", new FirebasePreferenceRepository.PreferenceCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserPreferencesActivity.this, "Course level removed", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(UserPreferencesActivity.this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        clearTutorBtn.setOnClickListener(v -> {
            tutorInput.setText(""); // Clear the UI instantly
            if (currentUser != null) {
                repository.removePreferenceField(currentUser.getUid(), "preferredTutor", new FirebasePreferenceRepository.PreferenceCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserPreferencesActivity.this, "Tutor removed", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(UserPreferencesActivity.this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });


        // --- ET6/7/8: Save Button Logic ---

        saveButton.setOnClickListener(v -> {
            String subject = subjectInput.getText().toString().trim();
            String skillLevel = skillLevelInput.getText().toString().trim();
            String tutor = tutorInput.getText().toString().trim();

            if (subject.isEmpty() && skillLevel.isEmpty() && tutor.isEmpty()) {
                Toast.makeText(this, "Please enter at least one preference", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentUser != null) {
                repository.savePreferences(currentUser.getUid(), subject, skillLevel, tutor, new FirebasePreferenceRepository.PreferenceCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserPreferencesActivity.this, "Preferences Saved Successfully!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(UserPreferencesActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            }
        });


        // --- ET9: Load Existing Data Logic ---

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
                    Toast.makeText(UserPreferencesActivity.this, "Failed to load previous preferences.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}