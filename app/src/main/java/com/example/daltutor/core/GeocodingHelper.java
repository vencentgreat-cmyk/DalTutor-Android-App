package com.example.daltutor.core;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.util.Log;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

// TODO
public final class GeocodingHelper {

    private GeocodingHelper() { }

    public static final class LatLng {
        public final double latitude;
        public final double longitude;

        public LatLng(double latitude, double longitude) {
            this.latitude  = latitude;
            this.longitude = longitude;
        }
    }

    public static LatLng geocode(Context context, String locationName) {
        return null;
    }

    public static boolean geocodeInto(Context context, String locationName, double[] out) {
        return false;
    }
}
