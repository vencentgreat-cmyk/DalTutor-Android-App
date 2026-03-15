package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.daltutor.R;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.model.Session;
import com.example.daltutor.model.Tutorial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SessionListActivity extends AppCompatActivity {

    private static final String TUTORIAL_ID = "tutorial_id";

    public TutorialRepository repository;
    public String currentUid;

    /** package-private constructor for instrumented tests to inject a fake repository. */
    SessionListActivity(TutorialRepository repository, String uid) {
        this.repository = repository;
        this.currentUid = uid;
    }

    public SessionListActivity() { }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_session_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(SessionListActivity.this, TutorDashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        if (this.currentUid == null) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                // no user signed in — nothing to load, show empty view and bail
                findViewById(R.id.no_sessions_view).setVisibility(View.VISIBLE);
                return;
            }
            this.currentUid = user.getUid();
        }
        if (this.repository == null) {
            this.repository = new FirebaseTutorialRepository();
        }

        loadSessions();
    }

    /** package-private so instrumented tests can re-trigger after injecting a fake repository. */
    public void loadSessions() {
        ListView listView  = findViewById(R.id.session_list);
        TextView emptyView = findViewById(R.id.no_sessions_view);

        listView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        repository.fetchTutorialsByTutor(currentUid, new TutorialRepository.TutorialCallback() {
            @Override
            public void onSuccess(List<Tutorial> tutorials) {
                ArrayList<Session> sessions    = new ArrayList<>();
                ArrayList<String>  tutorialIds = new ArrayList<>();

                for (Tutorial tutorial : tutorials) {
                    String date = "";
                    String time = "";
                    if (tutorial.getDateTime() != null) {
                        OffsetDateTime odt = OffsetDateTime.parse(tutorial.getDateTime());
                        date = odt.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
                        time = odt.format(DateTimeFormatter.ofPattern("h:mm a"));
                    }

                    int registeredCount = tutorial.getRegisteredUsers() != null
                            ? tutorial.getRegisteredUsers().size()
                            : 0;

                    sessions.add(new Session(
                            tutorial.getTitle()        != null ? tutorial.getTitle()        : "Untitled",
                            date,
                            time,
                            tutorial.getLocationName() != null ? tutorial.getLocationName() : "",
                            registeredCount,
                            tutorial.getMaxCapacity()
                    ));
                    tutorialIds.add(tutorial.getId());
                }

                if (sessions.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    return;
                }

                listView.setVisibility(View.VISIBLE);
                ArrayAdapter<Session> adapter = new ArrayAdapter<>(
                        SessionListActivity.this,
                        android.R.layout.simple_list_item_1,
                        sessions
                );
                listView.setAdapter(adapter);

                listView.setOnItemClickListener((parent, view, position, id) -> {
                    Intent intent = new Intent(
                            SessionListActivity.this,
                            ViewTutorSessionActivity.class
                    );
                    intent.putExtra(TUTORIAL_ID, tutorialIds.get(position));
                    startActivity(intent);
                });
            }

            @Override
            public void onFailure(Exception e) {
                emptyView.setVisibility(View.VISIBLE);
            }
        });
    }
}