package com.logicowise.lwsaleswise.locations;

import android.location.Location;

import com.google.android.gms.maps.model.LatLng;

/**
 * Utility class used for transforming between various representations for locations. 
 *
 * @author vasile
 */
public class LocationUtilities {

    private static final String TAG = LocationUtilities.class.getName();

    private static final double METER_IN_FEET = 3.2808399;
    private static final String FEET_UNIT = " ft";
    private static final String METERS_UNIT = " m";

    public static LatLng locationToLatLng(Location location) {
        return coordinatesToGeoPoint(location.getLatitude(),
                location.getLongitude());
    }

    public static ApproximateLocation latLngToLocation(LatLng geoPoint) {
        return coordinatesToLocation(geoPoint.latitude,
                geoPoint.longitude);
    }

    /**
     * @param latitude  in decimal degrees 
     * @param longitude in decimal degrees 
     * @return a GeoPoint with the coordinates 
     */
    public static LatLng coordinatesToGeoPoint(double latitude,
                                               double longitude) {
        return new LatLng(latitude, longitude);
    }

    /**
     * @param latitude  in decimal degrees 
     * @param longitude in decimal degrees 
     * @return a ApproximateLocation with the coordinates 
     */
    public static ApproximateLocation coordinatesToLocation(double latitude,
                                                            double longitude) {
        ApproximateLocation location = new ApproximateLocation("Translator");
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        return location;
    }

    /**
     * @param latitudeE6  in microdegrees 
     * @param longitudeE6 in microdegrees 
     * @return a ApproximateLocation with the coordinates 
     */
    @Deprecated
    public static ApproximateLocation coordinatesToLocation(int latitudeE6,
                                                            int longitudeE6) {
        ApproximateLocation location = new ApproximateLocation("Translator");
        location.setLatitude(latitudeE6 / 1e6);
        location.setLongitude(longitudeE6 / 1e6);
        return location;

    }



      /*@param latitude in decimal degrees
      @param longitude in decimal degrees
      @return a ApproximateLocation with the coordinates */

    public static ApproximateLocation coordinatesToLocation(LatLng latLng) {
        ApproximateLocation location = new ApproximateLocation("Translator");
        location.setLatitude(latLng.latitude);
        location.setLongitude(latLng.longitude);
        return location;

    }


    /**
     * Gets the distance in the unit for the current settings. The measure value is false for metric 
     * and true for imperial. 
     *
     * @param meters   the distance in meters 
     * @param imperial metric or imperial system. 
     * @return
     */
    public static String getFormattedDistance(double meters, boolean imperial) {
        if (imperial) {
            return Math.round(meters * METER_IN_FEET) + FEET_UNIT;
        }
        return Math.round(meters) + METERS_UNIT;
    }

    private static final double EARTH_RADIUS = 6317d;

    public static double haversineDistance(Location first, Location second) {
        double lat1 = first.getLatitude();
        double lat2 = second.getLatitude();
        double lon1 = first.getLongitude();
        double lon2 = second.getLongitude();
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        return EARTH_RADIUS * c * 1000;
    }
}