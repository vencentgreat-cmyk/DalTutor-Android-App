package com.example.daltutor.ui;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import com.example.daltutor.R;
import com.example.daltutor.core.MapManager;
import com.example.daltutor.model.SearchResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Marker;
import com.example.daltutor.databinding.ActivityMapsBinding;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Displays a Google Map with markers for each tutor session search result.
 * Centers the map on the user's current location if location permission is granted.
 * Tapping a marker's info window opens the session details.
 */
public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, GoogleMap.OnInfoWindowClickListener {

    /** Intent extra key for passing the list of search results to this activity. */
    public static final String EXTRA_SEARCH_RESULTS = "search_results";

    /** Request code for the location permission prompt. */
    private static final int PERMISSIONS_REQUEST_CODE = 15863;

    /** Handles map business logic: marker placement and location resolution. */
    private MapManager mapManager;

    /** The Google Map instance used to display markers and handle camera movement. */
    private GoogleMap mMap;

    /** The list of search results to display as markers on the map. */
    private ArrayList<SearchResult> results;

    /**
     * Initialises the activity, sets up the map fragment, and reads
     * search results from the incoming intent.
     *
     * @param savedInstanceState the previously saved instance state, if any
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityMapsBinding binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mapManager = new MapManager(this, LocationServices.getFusedLocationProviderClient(this));

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        Serializable extras = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras = getIntent().getSerializableExtra(EXTRA_SEARCH_RESULTS, ArrayList.class);
        }
        if (extras != null) {
            results = (ArrayList<SearchResult>) extras;
        }
    }

    /**
     * Called when the map is ready. Places markers for all search results
     * and centers the map on the user's current location.
     *
     * @param googleMap the initialized GoogleMap instance
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnInfoWindowClickListener(this);
        mapManager.placeMarkers(mMap, results);
        centerMapOnUser();
    }

    /**
     * Centers the map on the user's current location.
     * Requests location permission if it has not already been granted.
     */
    private void centerMapOnUser() {
        if (!mapManager.hasLocationPermission()) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    PERMISSIONS_REQUEST_CODE);
            return;
        }
        mapManager.getUserLocation(this, latLng -> {
            if (latLng != null) mapManager.centerMap(mMap, latLng);
        });
    }

    /**
     * Called when a marker info window is tapped. Opens the session details
     * sheet for the tapped tutor session.
     *
     * @param marker the marker whose info window was clicked
     */
    @Override
    public void onInfoWindowClick(Marker marker) {
        SearchResult result = (SearchResult) marker.getTag();
        TutorSessionInfo session = TutorSessionInfo.newInstance(result);
        session.show(getSupportFragmentManager(), "TutorSessionInfo");
    }

    /**
     * Handles the result of the location permission request.
     * If permission is granted, centers the map on the user's location.
     *
     * @param requestCode  the request code passed to requestPermissions
     * @param permissions  the requested permissions
     * @param grantResults the grant results for each permission
     *
     * @deprecated Use the Activity Result API with
     * ActivityResultContracts.RequestMultiplePermissions instead.
     */
    @Override
    @Deprecated(since = "13+", forRemoval = false)
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            mapManager.getUserLocation(this, latLng -> {
                if (latLng != null) mapManager.centerMap(mMap, latLng);
            });
        }
    }
}