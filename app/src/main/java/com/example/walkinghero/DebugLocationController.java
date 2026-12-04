package com.example.walkinghero;

import com.google.android.gms.maps.model.LatLng;

public class DebugLocationController {
    public enum Direction {NORTH, SOUTH, EAST, WEST}
    public LatLng move(
            LatLng current,
            Direction direction,
            double meters) {
        double latitude = current.latitude;
        double longitude = current.longitude;
        double latitudeChange = meters / 111320.0;
        double cosLatitude = Math.cos(Math.toRadians(latitude));
        double longitudeChange =
                meters / (111320.0 * Math.max(Math.abs(cosLatitude), 0.01));
        switch (direction) {
            case NORTH:
                latitude += latitudeChange;
                break;
            case SOUTH:
                latitude -= latitudeChange;
                break;
            case EAST:
                longitude += longitudeChange;
                break;
            case WEST:
                longitude -= longitudeChange;
                break;
        }
        return new LatLng(latitude, longitude);
    }
}
