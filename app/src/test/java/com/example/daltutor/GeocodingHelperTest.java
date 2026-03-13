package com.example.daltutor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import com.google.android.gms.maps.model.LatLng;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Collections;

import com.example.daltutor.core.GeocodingHelper;

@RunWith(MockitoJUnitRunner.class)
public class GeocodingHelperTest {

    @Mock private Context mockContext;

    private static final double DELTA = 0.0001;

    @Test
    @Ignore("Implementation pending")
    public void geocode_nullName_returnsNull() {
        assertNull(GeocodingHelper.geocode(mockContext, null));
    }

    @Test
    @Ignore("Implementation pending")
    public void geocode_emptyName_returnsNull() {
        assertNull(GeocodingHelper.geocode(mockContext, "  "));
    }

    @Test
    @Ignore("Implementation pending")
    public void geocode_geocoderAbsent_returnsNull() {
        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class)) {
            gs.when(Geocoder::isPresent).thenReturn(false);
            assertNull(GeocodingHelper.geocode(mockContext, "Halifax"));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    @Ignore("Implementation pending")
    public void geocode_validLocation_returnsCoordinates() {
        Address addr = mock(Address.class);
        when(addr.getLatitude()).thenReturn(44.6);
        when(addr.getLongitude()).thenReturn(-63.5);

        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class);
             MockedConstruction<Geocoder> gc = mockConstruction(Geocoder.class,
                     (m, ctx) -> when(m.getFromLocationName(anyString(), anyInt()))
                             .thenReturn(Collections.singletonList(addr)))) {

            gs.when(Geocoder::isPresent).thenReturn(true);

            LatLng result = GeocodingHelper.geocode(mockContext, "Halifax");
            assertNotNull(result);
            assertEquals(44.6,  result.latitude,  DELTA);
            assertEquals(-63.5, result.longitude, DELTA);
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    @Ignore("Implementation pending")
    public void geocode_noResults_returnsNull() throws IOException {
        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class);
             MockedConstruction<Geocoder> gc = mockConstruction(Geocoder.class,
                     (m, ctx) -> when(m.getFromLocationName(anyString(), anyInt()))
                             .thenReturn(Collections.emptyList()))) {

            gs.when(Geocoder::isPresent).thenReturn(true);
            assertNull(GeocodingHelper.geocode(mockContext, "Halifax"));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    @Ignore("Implementation pending")
    public void geocode_ioException_returnsNull() {
        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class);
             MockedConstruction<Geocoder> gc = mockConstruction(Geocoder.class,
                     (m, ctx) -> when(m.getFromLocationName(anyString(), anyInt()))
                             .thenThrow(new IOException()))) {

            gs.when(Geocoder::isPresent).thenReturn(true);
            assertNull(GeocodingHelper.geocode(mockContext, "Halifax"));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    @Ignore("Implementation pending")
    public void geocodeInto_success_writesArrayAndReturnsTrue() {
        Address addr = mock(Address.class);
        when(addr.getLatitude()).thenReturn(44.6);
        when(addr.getLongitude()).thenReturn(-63.5);

        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class);
             MockedConstruction<Geocoder> gc = mockConstruction(Geocoder.class,
                     (m, ctx) -> when(m.getFromLocationName(anyString(), anyInt()))
                             .thenReturn(Collections.singletonList(addr)))) {

            gs.when(Geocoder::isPresent).thenReturn(true);

            double[] out = new double[2];
            assertTrue(GeocodingHelper.geocodeInto(mockContext, "Halifax", out));
            assertEquals(44.6,  out[0], DELTA);
            assertEquals(-63.5, out[1], DELTA);
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    @Ignore("Implementation pending")
    public void geocodeInto_failure_returnsFalseAndLeavesArrayUnchanged() {
        try (MockedStatic<Geocoder> gs = mockStatic(Geocoder.class);
             MockedConstruction<Geocoder> gc = mockConstruction(Geocoder.class,
                     (m, ctx) -> when(m.getFromLocationName(anyString(), anyInt()))
                             .thenReturn(Collections.emptyList()))) {

            gs.when(Geocoder::isPresent).thenReturn(true);

            double[] out = { 99.0, 99.0 };
            assertFalse(GeocodingHelper.geocodeInto(mockContext, "Halifax", out));
            assertEquals(99.0, out[0], DELTA);
            assertEquals(99.0, out[1], DELTA);
        }
    }
}