package com.example.daltutor.core;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.util.Log;

import com.google.android.gms.maps.model.LatLng;

import java.util.List;
import java.util.Locale;

/** Converts a location name into latitude/longitude using the Android Geocoder. */
public final class GeocodingHelper {

    private GeocodingHelper() { }

    /**
     * Looks up a location name and returns its coordinates.
     * Must be called from a background thread.
     *
     * @param context      any Android context
     * @param locationName the location to look up, e.g. "Goldberg CS Building, Halifax"
     * @return the coordinates, or null if the location could not be found
     */
    @SuppressWarnings("deprecation")
    public static LatLng geocode(Context context, String locationName) {
        if (locationName == null || locationName.trim().isEmpty()) return null;
        if (!Geocoder.isPresent()) return null;

        try {
            List<Address> addresses = new Geocoder(context, Locale.getDefault())
                    .getFromLocationName(locationName, 1);
            if (addresses == null || addresses.isEmpty()) return null;
            Address addr = addresses.get(0);
            return new LatLng(addr.getLatitude(), addr.getLongitude());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Looks up a location name and writes the result into an output array.
     * Must be called from a background thread.
     *
     * @param context      any Android context
     * @param locationName the location to look up
     * @param out          double[2] output array; out[0] = latitude, out[1] = longitude
     * @return true if successful, false otherwise
     */
    public static boolean geocodeInto(Context context, String locationName, double[] out) {
        LatLng result = geocode(context, locationName);
        if (result == null) return false;
        out[0] = result.latitude;
        out[1] = result.longitude;
        return true;
    }
}