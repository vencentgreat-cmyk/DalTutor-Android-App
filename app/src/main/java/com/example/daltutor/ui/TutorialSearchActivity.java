package com.example.daltutor.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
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
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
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
     * Requests location permission if not already granted, then sorts by distance.
     * If permission is already granted, sorts immediately.
     */
    private void requestLocationAndSort() {
        MapManager mapManager = new MapManager(this,
                LocationServices.getFusedLocationProviderClient(this));

        if (mapManager.hasLocationPermission()) {
            mapManager.getUserLocation(this, latLng -> {
                if (latLng == null) {
                    Toast.makeText(this, "Could not get location.", Toast.LENGTH_SHORT).show();
                    return;
                }
                adapter.setUserLocation(latLng.latitude, latLng.longitude);
                viewModel.sortByDistance(currentTutorials, latLng.latitude, latLng.longitude);
            });
            return;
        }

        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Location Permission Needed")
                    .setMessage("Location is required to sort tutorials by distance.")
                    .setPositiveButton("Grant", (d, w) -> requestPermissions())
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        requestPermissions();
    }

    /**
     * Prompts the user for fine and coarse location permissions.
     */
    private void requestPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                LOCATION_PERMISSION_REQUEST_CODE);
    }

    /**
     * Handles the result of the location permission request.
     * Proceeds with distance sort if granted, shows a message if denied.
     * @param requestCode the request code passed to requestPermissions
     * @param permissions the requested permissions
     * @param grantResults the grant results for each permission
     * @deprecated
     */
    @Override
    @Deprecated(since="2", forRemoval = false)
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                requestLocationAndSort();
            } else {
                Toast.makeText(this,
                        "Location permission is required to sort by distance.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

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
            intent.putExtra("PRICE", tutorial.getPriceCAD());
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

        btnSortDistance.setOnClickListener(v -> requestLocationAndSort());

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