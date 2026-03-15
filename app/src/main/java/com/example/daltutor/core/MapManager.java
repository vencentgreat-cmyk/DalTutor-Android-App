package com.example.daltutor.core;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.content.ContextCompat;

import com.example.daltutor.model.SearchResult;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

/**
 * Handles map business logic: placing markers and resolving the user's location.
 * No lifecycle dependency — can be unit-tested independently of the activity.
 */
public class MapManager {

    /** Delivers the resolved device location after a getUserLocation call. */
    public interface LocationCallback {
        /**
         * @param latLng the device's last known position, or null if unavailable
         */
        void onLocationResolved(LatLng latLng);
    }

    private final Context context;
    private final FusedLocationProviderClient fusedLocationClient;

    /**
     * @param context             application or activity context
     * @param fusedLocationClient the location provider client to query
     */
    public MapManager(Context context, FusedLocationProviderClient fusedLocationClient) {
        this.context = context.getApplicationContext();
        this.fusedLocationClient = fusedLocationClient;
    }

    /**
     * Adds a marker on the map for each search result and attaches the result as the marker's tag.
     *
     * @param map     the GoogleMap to add markers to
     * @param results the list of search results to place
     */
    public void placeMarkers(GoogleMap map, List<SearchResult> results) {
        if (results == null) return;
        for (SearchResult result : results) {
            LatLng position = new LatLng(result.getLatitude(), result.getLongitude());
            Marker marker = map.addMarker(new MarkerOptions()
                    .position(position)
                    .title(result.getSessionName())
                    .snippet(result.getDescription()));
            if (marker != null) {
                marker.setTag(result);
            }
        }
    }

    /**
     * Moves the map camera to the given location at a default zoom level.
     *
     * @param map      the GoogleMap to move
     * @param location the position to center on
     */
    public void centerMap(GoogleMap map, LatLng location) {
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 10.0f));
    }

    /**
     * Resolves the device's last known location and delivers it via callback.
     * Falls back to getCurrentLocation() if no cached location exists.
     * Delivers null if permission is not granted or location is unavailable.
     * The caller is responsible for requesting permissions beforehand.
     *
     * @param activity the activity used as the task listener context
     * @param callback receives the resolved LatLng, or null
     */
    public void getUserLocation(Activity activity, LocationCallback callback) {
        if (!hasLocationPermission()) {
            callback.onLocationResolved(null);
            return;
        }
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(activity, location -> {
                        if (location != null) {
                            callback.onLocationResolved(
                                    new LatLng(location.getLatitude(), location.getLongitude()));
                        } else {
                            // No cached location — request a fresh one
                            fetchCurrentLocation(activity, callback);
                        }
                    })
                    .addOnFailureListener(activity, e -> callback.onLocationResolved(null));
        } catch (SecurityException e) {
            callback.onLocationResolved(null);
        }
    }

    /**
     * Requests a fresh location fix when no cached location is available.
     *
     * @param activity the activity used as the task listener context
     * @param callback receives the resolved LatLng, or null
     */
    private void fetchCurrentLocation(Activity activity, LocationCallback callback) {
        com.google.android.gms.location.CurrentLocationRequest request =
                new com.google.android.gms.location.CurrentLocationRequest.Builder()
                        .setDurationMillis(3000)
                        .setMaxUpdateAgeMillis(0)
                        .build();
        try {
            fusedLocationClient.getCurrentLocation(request, null)
                    .addOnSuccessListener(activity, location -> callback.onLocationResolved(
                            location != null
                                    ? new LatLng(location.getLatitude(), location.getLongitude())
                                    : null))
                    .addOnFailureListener(activity, e -> callback.onLocationResolved(null));
        } catch (SecurityException e) {
            callback.onLocationResolved(null);
        }
    }


    /**
     * @return true if either fine or coarse location permission is granted
     */
    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }
}