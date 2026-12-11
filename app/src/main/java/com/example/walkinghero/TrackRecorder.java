package com.example.walkinghero;

import android.location.Location;
import com.google.android.gms.maps.model.LatLng;
import java.util.ArrayList;
import java.util.List;

public class TrackRecorder {
    private final List<LatLng> points = new ArrayList<>();
    private boolean recording = false;
    private double distanceMeters = 0;
    public void start() {
        points.clear();
        distanceMeters = 0;
        recording = true;
    }
    public void stop() {
        recording = false;
    }
    public void reset() {
        recording = false;
        points.clear();
        distanceMeters = 0;
    }
    public boolean isRecording() {
        return recording;
    }
    public boolean addLocation(Location location) {
        if (location == null || !recording) {
            return false;
        }
        if (location.hasAccuracy() && location.getAccuracy() > 25) {
            return false;
        }
        LatLng point = new LatLng(location.getLatitude(), location.getLongitude());
        return addPoint(point);
    }
    public boolean addPoint(LatLng point) {
        if (!recording || point == null) {
            return false;
        }
        if (!points.isEmpty()) {
            LatLng previous = points.get(points.size() - 1);
            float[] results = new float[1];
            Location.distanceBetween(
                    previous.latitude,
                    previous.longitude,
                    point.latitude,
                    point.longitude,
                    results
            );
            float segmentDistance = results[0];
            if (segmentDistance < 2f) {
                return false;
            }
            distanceMeters += segmentDistance;
        }
        points.add(point);
        return true;
    }
    public List<LatLng> getPoints() {
        return new ArrayList<>(points);
    }
    public double getDistanceMeters() {
        return distanceMeters;
    }
    public double getDistanceKm() {
        return distanceMeters / 1000.0;
    }

    public double getDistanceMiles() {
        return distanceMeters / 1609.34;
    }
    public boolean addGpsLocation(Location location) {
        if (location == null || !recording) {
            return false;
        }
        if (location.hasAccuracy() && location.getAccuracy() > 25) {
            return false;
        }
        LatLng point = new LatLng(location.getLatitude(), location.getLongitude());
        return addPoint(point);
    }
}