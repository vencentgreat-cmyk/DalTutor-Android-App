package com.example.daltutor.ui;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;

import com.example.daltutor.R;
import com.example.daltutor.model.SearchResult;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.daltutor.databinding.ActivityMapsBinding;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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

    /** The Google Map instance used to display markers and handle camera movement. */
    private GoogleMap mMap;

    /** Provides access to the device's last known location. */
    private FusedLocationProviderClient fusedLocationClient;

    /** The list of search results to display as markers on the map. */
    ArrayList<SearchResult> results;

    /**
     * Initialises the activity, sets up the map fragment, and reads
     * search results from the incoming intent.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityMapsBinding binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Intent intent = getIntent();
        Serializable extras = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras = intent.getSerializableExtra(EXTRA_SEARCH_RESULTS, ArrayList.class);
        }
        if (extras != null)
            results = (ArrayList<SearchResult>) extras;
    }

    /**
     * Called when the map is ready. Adds a marker for each search result
     * and centers the map on the user's current location.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnInfoWindowClickListener(this);

        if (results != null) {
            for (SearchResult result : results) {
                LatLng location = new LatLng(result.getLatitude(), result.getLongitude());
                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(location)
                        .title(result.getSessionName())
                        .snippet(result.getDescription()));
                if (marker != null)
                    marker.setTag(result);
            }
        }

        centerMapLocation();
    }

    /**
     * Moves the map camera to the device's last known location.
     * Requests location permission if it has not already been granted.
     */
    private void centerMapLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    PERMISSIONS_REQUEST_CODE);
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
                    }
                });
    }

    /**
     * Called when a marker info window is tapped. Opens the session details sheet
     * for the selected tutor session.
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
     * @deprecated This method is deprecated in Android 13+. Location permission
     * results should be handled using the Activity Result API with
     * ActivityResultContracts.RequestMultiplePermissions instead.
     */
    @Override
    @Deprecated(since="13+", forRemoval = false)
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_CODE && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            centerMapLocation();
        }
    }

    /**
     * Launches this activity with a list of search results to display on the map.
     */
    public void startActivity(Context context, List<SearchResult> results) {
        Intent intent = new Intent(context, MapsActivity.class);
        intent.putExtra(MapsActivity.EXTRA_SEARCH_RESULTS, (Parcelable) results);
        startActivity(intent);
    }
}