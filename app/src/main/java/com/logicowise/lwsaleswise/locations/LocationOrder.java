package com.logicowise.lwsaleswise.locations;

import android.location.Location;

import java.io.Serializable;
import java.util.Comparator;

public class LocationOrder implements Comparator<Location>, Serializable {

    /**
     * Generated serial ID.
     */
    private static final long serialVersionUID = 400346177869141960L;
    /**
     * The distance in meters to which we consider something explored.
     * <p/>
     * <pre>
     * At equator:
     * decimal places  degrees          distance
     * 0                1.0             111 km
     * 1                0.1             11.1 km
     * 2                0.01            1.11 km
     * 3                0.001           111 m
     * 4                0.0001          11.1 m
     * 5                0.00001         1.11 m
     * 6                0.000001        0.111 m
     * 7                0.0000001       1.11 cm
     * 8                0.00000001      1.11 mm
     * </pre>
     */
    public static final double DEGREES_RADIUS = 0.0002;
    public static final double METERS_RADIUS = 22.2;

    @Override
    public int compare(Location firstLocation, Location secondLocation) {

        // if (firstLocation.distanceTo(secondLocation) < METERS_RADIUS) {
        // return 0;
        // }

        // check if inside the same area

        // compare by longitude
        if (LocationUtilities.haversineDistance(firstLocation, secondLocation) <= METERS_RADIUS) {
            return 0;

        }

        // compare by longitude
        if (firstLocation.getLongitude() > secondLocation.getLongitude()
                + DEGREES_RADIUS) {
            return 1;

        }

        if (firstLocation.getLongitude() < secondLocation.getLongitude()
                - DEGREES_RADIUS) {
            return -1;
        }
        // compare by latitude

        if (firstLocation.getLatitude() > secondLocation.getLatitude()
                + DEGREES_RADIUS) {
            return 1;

        }

        // if (firstLocation.getLatitude() < secondLocation.getLatitude() -
        // DEGREES_RADIUS) {
        return -1;
        // }

    }

}