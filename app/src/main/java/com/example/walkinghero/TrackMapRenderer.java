package com.example.walkinghero;

import android.graphics.Color;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.RoundCap;

import java.util.ArrayList;
import java.util.List;

public class TrackMapRenderer {
    private final GoogleMap googleMap;
    private Polyline trackPolyline;
    private Circle currentDot;
    private static final int PURPLE = Color.rgb(138, 43, 226);
    private static final int BLUE = Color.rgb(66, 133, 244);
    public TrackMapRenderer(GoogleMap googleMap) {
        this.googleMap = googleMap;
    }
    public void updateTrack(List<LatLng> points) {
        if (points == null || points.isEmpty()) {
            return;
        }
        LatLng currentPosition = points.get(points.size() - 1);
        if (points.size() >= 2) {
            if (trackPolyline == null) {
                trackPolyline = googleMap.addPolyline(
                        new PolylineOptions()
                                .addAll(points)
                                .color(PURPLE)
                                .width(12f)
                                .geodesic(true)
                                .startCap(new RoundCap())
                                .endCap(new RoundCap())
                                .jointType(JointType.ROUND)
                                .zIndex(1f)
                );
            } else {
                trackPolyline.setPoints(points);
            }
        }
        if (currentDot == null) {
            currentDot = googleMap.addCircle(
                    new CircleOptions()
                            .center(currentPosition)
                            .radius(3.0)
                            .fillColor(BLUE)
                            .strokeColor(Color.WHITE)
                            .strokeWidth(3f)
                            .zIndex(2f)
            );
        } else {
            currentDot.setCenter(currentPosition);
        }
    }
    public void clearTrack() {
        if (trackPolyline != null) {
            trackPolyline.remove();
            trackPolyline = null;
        }
        if (currentDot != null) {
            currentDot.remove();
            currentDot = null;
        }
    }
}