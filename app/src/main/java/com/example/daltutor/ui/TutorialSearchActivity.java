package com.example.daltutor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.daltutor.R;
import com.example.daltutor.core.MapManager;
import com.example.daltutor.core.TutorialSearchFilter;
import com.example.daltutor.data.FirebaseTutorialRepository;
import com.example.daltutor.data.TutorialRepository;
import com.example.daltutor.model.SearchResult;
import com.example.daltutor.model.Tutorial;
import com.google.android.gms.location.LocationServices;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Interface for searching and sorting available tutorials.
 * Handles user interactions for Story 1.
 */
public class TutorialSearchActivity extends AppCompatActivity {

    EditText etSubjectCode;
    EditText etNumericCode;
    EditText etKeyword;
    Button btnSearch;
    Button btnSortDate;
    Button btnSortDistance;
    Button btnShowMap;
    RecyclerView rvTutorials;

    private TutorialSearchViewModel viewModel;
    private TutorialAdapter adapter;

    // Cached list so sort buttons have something to work with
    private List<Tutorial> currentTutorials = new ArrayList<>();

    /**
     * Initializes the activity, binds UI elements, wires the ViewModel, and sets listeners.
     * @param savedInstanceState the previous state of the activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_search);

        etSubjectCode   = findViewById(R.id.etSubjectCode);
        etNumericCode   = findViewById(R.id.etNumericCode);
        etKeyword       = findViewById(R.id.etKeyword);
        btnSearch       = findViewById(R.id.btnSearch);
        btnSortDate     = findViewById(R.id.btnSortDate);
        btnSortDistance = findViewById(R.id.btnSortDistance);
        btnShowMap      = findViewById(R.id.btnShowMap);
        rvTutorials     = findViewById(R.id.rvTutorials);

        setupRecyclerView();
        setupViewModel();
        setupListeners();

        viewModel.loadTutorials();
    }

    private void setupRecyclerView() {
        adapter = new TutorialAdapter(new ArrayList<>());
        rvTutorials.setLayoutManager(new LinearLayoutManager(this));
        rvTutorials.setAdapter(adapter);

        // when a user clicks on a session, send them to the session details
        // pass it on to story 2
        adapter.setOnTutorialClickListener(tutorial -> {
            Intent intent = new Intent(this, TutorialDetailActivity.class);
            intent.putExtra("SESSION_ID", tutorial.getId());
            intent.putExtra("TITLE", tutorial.getTitle());
            intent.putExtra("COURSE_CODE", tutorial.getClassSubjectCode() + " " + tutorial.getClassNumericCode());
            intent.putExtra("DESCRIPTION", tutorial.getDescription());
            intent.putExtra("DATE_TIME", tutorial.getDateTime());
            intent.putExtra("LOCATION_NAME", tutorial.getLocationName());
            startActivity(intent);
        });
    }

    private void setupViewModel() {
        TutorialRepository repository = new FirebaseTutorialRepository();
        TutorialSearchFilter filter   = new TutorialSearchFilter();

        viewModel = new ViewModelProvider(this,
                new TutorialSearchViewModelFactory(repository, filter))
                .get(TutorialSearchViewModel.class);

        viewModel.getTutorials().observe(this, tutorials -> {
            currentTutorials = tutorials;
            adapter.setTutorials(tutorials);
        });

        viewModel.getError().observe(this, error ->
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show());
    }

    private void setupListeners() {
        btnSearch.setOnClickListener(v -> {
            String subject = etSubjectCode.getText().toString().trim();
            String numeric = etNumericCode.getText().toString().trim();
            String keyword = etKeyword.getText().toString().trim();

            if (!subject.isEmpty() || !numeric.isEmpty()) {
                viewModel.searchByCourseCode(currentTutorials, subject, numeric);
            } else if (!keyword.isEmpty()) {
                viewModel.searchBySubjectMatter(currentTutorials, keyword);
            }
        });

        btnSortDate.setOnClickListener(v ->
                viewModel.sortByDateTime(currentTutorials));

        btnSortDistance.setOnClickListener(v -> {
            MapManager mapManager = new MapManager(this,
                    LocationServices.getFusedLocationProviderClient(this));
            mapManager.getUserLocation(this, latLng -> {
                double lat = latLng != null ? latLng.latitude : 0.0;
                double lng = latLng != null ? latLng.longitude : 0.0;
                viewModel.sortByDistance(currentTutorials, lat, lng);
            });
        });

        btnShowMap.setOnClickListener(v -> {
            List<SearchResult> results = new ArrayList<>();

            for (Tutorial t : currentTutorials) {
                SearchResult sr = new SearchResult(
                        t.getId(),
                        t.getTitle(),
                        t.getLocationName(),
                        t.getDescription(),
                        t.getLatitude(),
                        t.getLongitude()
                );
                results.add(sr);
            }

            Intent intent = new Intent(TutorialSearchActivity.this, MapsActivity.class);
            intent.putExtra(MapsActivity.EXTRA_SEARCH_RESULTS, (Serializable) results);
            startActivity(intent);
        });
    }
}