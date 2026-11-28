package com.example.walkinghero;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import android.os.Looper;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;

public class LocationHelper {
    public interface LocationCallback {
        void onLocationResult(double latitude, double longitude);
        void onLocationError(String message);
    }
    private final Context appContext;
    private final FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource cancellationTokenSource;
    private com.google.android.gms.location.LocationCallback liveUpdatesCallback;

    public LocationHelper(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(this.appContext);
    }

    public boolean hasLocationPermission() {
        boolean hasFine = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        return hasFine || hasCoarse;
    }

    @SuppressWarnings("MissingPermission")
    public void getCurrentLocation(@NonNull LocationCallback callback) {
        if (!hasLocationPermission()) {
            callback.onLocationError("Location permission not granted");
            return;
        }

        cancel();
        cancellationTokenSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationTokenSource.getToken()
        ).addOnSuccessListener(location -> {
            if (location != null) {
                callback.onLocationResult(location.getLatitude(), location.getLongitude());
            } else {
                callback.onLocationError("Unable to get location. Check GPS/Location settings.");
            }
        }).addOnFailureListener(e ->
                callback.onLocationError("Location error: " + e.getMessage())
        );
    }
    @SuppressWarnings("MissingPermission")
    public void startLocationUpdates(@NonNull LocationCallback callback) {
        if (!hasLocationPermission()) {
            callback.onLocationError("Location permission not granted");
            return;
        }
        stopLocationUpdates();
        LocationRequest request = new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY, 5000L)
                        .setMinUpdateIntervalMillis(2000L).build();
        liveUpdatesCallback =
                new com.google.android.gms.location.LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult result) {
                        Location location = result.getLastLocation();
                        if (location != null) {
                            callback.onLocationResult(location.getLatitude(),
                                    location.getLongitude());
                        }
                    }
                };

        fusedLocationClient.requestLocationUpdates(request,liveUpdatesCallback,
                Looper.getMainLooper()).addOnFailureListener(e ->
                callback.onLocationError("Location update error: " + e.getMessage())
        );
    }
    public void stopLocationUpdates() {
        if (liveUpdatesCallback != null) {
            fusedLocationClient.removeLocationUpdates(liveUpdatesCallback);
            liveUpdatesCallback = null;
        }
    }

    public void cancel() {
        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
            cancellationTokenSource = null;
        }
        stopLocationUpdates();
    }
}