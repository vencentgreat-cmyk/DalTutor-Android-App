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

/**
 * Displays a list of tutorial sessions for students
 */
public class SessionListActivity extends AppCompatActivity {

    private static final String TUTORIAL_ID = "tutorial_id";

    private TutorialRepository repository;   // fix: S1104
    private String currentUid;               // fix: S1104

    /** Package-private constructor for instrumented tests to inject a fake repository. */
    SessionListActivity(TutorialRepository repository, String uid) {
        this.repository = repository;
        this.currentUid = uid;
    }

    public SessionListActivity() { }

    // Accessors for test visibility
    TutorialRepository getRepository() { return repository; }
    String getCurrentUid() { return currentUid; }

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

    /** Package-private so instrumented tests can re-trigger after injecting a fake repository. */
    public void loadSessions() {
        ListView listView  = findViewById(R.id.session_list);
        TextView emptyView = findViewById(R.id.no_sessions_view);

        listView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        repository.fetchTutorialsByTutor(currentUid, new TutorialRepository.TutorialCallback() {
            @Override
            public void onSuccess(List<Tutorial> tutorials) {
                handleTutorialsLoaded(tutorials, listView, emptyView); // fix: S3776
            }

            @Override
            public void onFailure(Exception e) {
                emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    /**
     * Converts a list of tutorials into sessions and binds them to the list view,
     * or shows the empty view if there are no tutorials.
     *
     * @param tutorials the tutorials fetched for the current tutor
     * @param listView the list view to populate
     * @param emptyView the view to show when there are no sessions
     */
    private void handleTutorialsLoaded(List<Tutorial> tutorials, ListView listView, TextView emptyView) {
        ArrayList<Session> sessions    = new ArrayList<>();
        ArrayList<String>  tutorialIds = new ArrayList<>();

        for (Tutorial tutorial : tutorials) {
            sessions.add(buildSession(tutorial));
            tutorialIds.add(tutorial.getId());
        }

        if (sessions.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            return;
        }

        bindSessionList(sessions, tutorialIds, listView);
    }

    /**
     * Builds a Session display model from a Tutorial.
     *
     * @param tutorial the source tutorial
     * @return a Session populated with formatted date, time, location, and capacity info
     */
    private Session buildSession(Tutorial tutorial) {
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

        return new Session(
                tutorial.getTitle()        != null ? tutorial.getTitle()        : "Untitled",
                date,
                time,
                tutorial.getLocationName() != null ? tutorial.getLocationName() : "",
                registeredCount,
                tutorial.getMaxCapacity()
        );
    }

    /**
     * Attaches a session adapter to the list view and sets up item click navigation.
     *
     * @param sessions the sessions to display
     * @param tutorialIds the corresponding tutorial IDs used for navigation
     * @param listView the list view to bind
     */
    private void bindSessionList(ArrayList<Session> sessions, ArrayList<String> tutorialIds, ListView listView) {
        listView.setVisibility(View.VISIBLE);
        ArrayAdapter<Session> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                sessions
        );
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ViewTutorSessionActivity.class);
            intent.putExtra(TUTORIAL_ID, tutorialIds.get(position));
            startActivity(intent);
        });
    }

    /**
     * Set the repository - testing purposes
     *
     * @param repository repository
     */
    public void setRepository(TutorialRepository repository) { this.repository = repository; }

    /**
     * Set the current uid - testing purposes
     *
     * @param uid uid
     */
    public void setCurrentUid(String uid) { this.currentUid = uid; }
}