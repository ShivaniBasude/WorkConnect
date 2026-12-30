package com.workconnect.app.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Real-time device GPS / Network location helper using Android's LocationManager,
 * reverse Geocoder, and Haversine distance calculation.
 */
public class LocationHelper {

    public interface LocationCallback {
        void onLocationResult(double latitude, double longitude, String resolvedAddress);
        void onLocationError(String errorMessage);
    }

    private static final long TIMEOUT_MS = 6000L;
    private static final ExecutorService GEOCODE_EXECUTOR = Executors.newSingleThreadExecutor();

    public static boolean hasLocationPermission(Context context) {
        if (context == null) return false;
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public static void fetchCurrentLocation(Context context, LocationCallback callback) {
        if (context == null || callback == null) return;
        Context appContext = context.getApplicationContext();

        if (!hasLocationPermission(appContext)) {
            callback.onLocationError("Location permission is required.");
            return;
        }

        LocationManager lm = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) {
            callback.onLocationError("Location service unavailable on this device.");
            return;
        }

        boolean gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean networkEnabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!gpsEnabled && !networkEnabled) {
            callback.onLocationError("Please turn on Location / GPS in your phone settings.");
            return;
        }

        Location bestLastKnown = getBestLastKnownLocation(lm);
        final boolean[] delivered = {false};
        Handler mainHandler = new Handler(Looper.getMainLooper());

        LocationListener[] holder = new LocationListener[1];
        Runnable timeoutTask = () -> {
            if (!delivered[0]) {
                delivered[0] = true;
                if (holder[0] != null) {
                    lm.removeUpdates(holder[0]);
                }
                if (bestLastKnown != null) {
                    resolveAddressAndDeliver(appContext, bestLastKnown.getLatitude(), bestLastKnown.getLongitude(), callback);
                } else {
                    callback.onLocationError("Could not get GPS fix yet. Try stepping near a window or enabling Wi-Fi location.");
                }
            }
        };

        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (!delivered[0]) {
                    delivered[0] = true;
                    mainHandler.removeCallbacks(timeoutTask);
                    lm.removeUpdates(this);
                    resolveAddressAndDeliver(appContext, location.getLatitude(), location.getLongitude(), callback);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}
            @Override
            public void onProviderEnabled(@NonNull String provider) {}
            @Override
            public void onProviderDisabled(@NonNull String provider) {}
        };
        holder[0] = listener;

        try {
            if (gpsEnabled) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener, Looper.getMainLooper());
            }
            if (networkEnabled) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener, Looper.getMainLooper());
            }
            mainHandler.postDelayed(timeoutTask, TIMEOUT_MS);
        } catch (Exception e) {
            mainHandler.removeCallbacks(timeoutTask);
            if (bestLastKnown != null) {
                resolveAddressAndDeliver(appContext, bestLastKnown.getLatitude(), bestLastKnown.getLongitude(), callback);
            } else {
                callback.onLocationError("Unable to read device location: " + e.getMessage());
            }
        }
    }

    @SuppressLint("MissingPermission")
    private static Location getBestLastKnownLocation(LocationManager lm) {
        Location best = null;
        for (String provider : lm.getProviders(true)) {
            try {
                Location loc = lm.getLastKnownLocation(provider);
                if (loc != null && (best == null || loc.getTime() > best.getTime())) {
                    best = loc;
                }
            } catch (Exception ignored) {}
        }
        return best;
    }

    @SuppressWarnings("deprecation")
    private static void resolveAddressAndDeliver(Context context, double lat, double lng, LocationCallback callback) {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        GEOCODE_EXECUTOR.execute(() -> {
            String resolved = String.format(Locale.getDefault(), "%.4f° N, %.4f° E", lat, lng);
            try {
                if (Geocoder.isPresent()) {
                    Geocoder geocoder = new Geocoder(context, Locale.getDefault());
                    List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address addr = addresses.get(0);
                        StringBuilder sb = new StringBuilder();
                        if (addr.getSubLocality() != null && !addr.getSubLocality().isEmpty()) {
                            sb.append(addr.getSubLocality());
                        } else if (addr.getThoroughfare() != null && !addr.getThoroughfare().isEmpty()) {
                            sb.append(addr.getThoroughfare());
                        }
                        if (addr.getLocality() != null && !addr.getLocality().isEmpty()) {
                            if (sb.length() > 0) sb.append(", ");
                            sb.append(addr.getLocality());
                        }
                        if (sb.length() > 0) {
                            resolved = sb.toString();
                        } else if (addr.getAddressLine(0) != null) {
                            resolved = addr.getAddressLine(0);
                        }
                    }
                }
            } catch (Exception ignored) {}

            final String finalAddress = resolved;
            mainHandler.post(() -> callback.onLocationResult(lat, lng, finalAddress));
        });
    }

    /**
     * Calculates real-world distance in kilometers between two GPS coordinates using Haversine formula.
     */
    public static double calculateDistanceKm(double lat1, double lng1, double lat2, double lng2) {
        final double EARTH_RADIUS_KM = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double km = EARTH_RADIUS_KM * c;
        return Math.round(km * 10.0) / 10.0;
    }
}
