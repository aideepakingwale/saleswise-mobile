package com.logicowise.lwsaleswise.salesman_activities.record_activity;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.R;

import com.logicowise.lwsaleswise.dbmodel.LocationDAO;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class RouteLocationServices extends Service{

    private static final String TAG = "RouteLocationServices";
    private LocationManager mLocationManager = null;
    private static final int LOCATION_INTERVAL = 100;
    private static final float LOCATION_DISTANCE = 0;
    public static ArrayList<Location> trackLocations = new ArrayList();
    public static double totalDistance = 0;

    //notification elemenys
    private NotificationManager mNotificationManager;
    private NotificationCompat.Builder mBuilder;
    public static final String NOTIFICATION_CHANNEL_ID = "10001";
    public static final String NOTIFICATION_CHANNEL_NAME = "RouteLocationServices";
    Notification notification;


    private class LocationListener implements android.location.LocationListener {
        Location mLastLocation;

        public LocationListener(String provider) {
            mLastLocation = new Location(provider);
        }

        @Override
        public void onLocationChanged(Location location) {
            Log.e(TAG, "onLocationChanged: " + location);
            mLastLocation.set(location);
            try {
                trackLocations.add(location);
                Log.d("location time ", "" + location.getTime());
                Log.d("trackLocations size : " , "" + trackLocations.size());

                if(trackLocations.size() >= 2){
                    //calculate distance of last two lat lng
                    /*double distance = distanceBetweenTwoLatLng(location.getLatitude(), location.getLongitude(),
                            trackLocations.get(trackLocations.size()-1).getLatitude(),
                            trackLocations.get(trackLocations.size()-1).getLongitude());
                    Log.d("distance from service ", "" + distance);
                    Log.d("totalDistance from ser1", "" + totalDistance);
                    totalDistance= totalDistance + distance;
                    Log.d("totalDistance from ser2", "" + totalDistance);*/

                    LatLng latLng = null;
                    latLng = new LatLng(location.getLatitude(), location.getLongitude());

                    Log.d(TAG, "Location Changed ::: " + latLng);

                    double distance = CalculationByDistance(location.getLatitude(), location.getLongitude(),
                            trackLocations.get(trackLocations.size()-2).getLatitude(),
                            trackLocations.get(trackLocations.size()-2).getLongitude());

                    Log.d("distance from service ", "" + distance);
                    totalDistance= totalDistance + distance;

                }
                SettingsMain settingsMain = new SettingsMain(getApplicationContext());
                Log.d("route location sales id", settingsMain.getUserLogin());
                LocationDAO.open(getApplicationContext()).addLocationPoint(location, totalDistance);

                Log.d("DISTANCE", String.valueOf(totalDistance));

                //calculateDistance(trackLocations);

                sendMessageToActivity(trackLocations, "location_changed from service");
            }catch (Exception e){
                e.printStackTrace();
            }
        }

        @Override
        public void onProviderDisabled(String provider) {
        }

        @Override
        public void onProviderEnabled(String provider) {}

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }
    }

    LocationListener[] mLocationListeners = new LocationListener[] {
            new LocationListener(LocationManager.GPS_PROVIDER),
           // new LocationListener(LocationManager.NETWORK_PROVIDER)
    };

    @Override
    public IBinder onBind(Intent arg0)
    {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        Log.e(TAG, "onStartCommand");

        SettingsMain settingsMain = new SettingsMain(getApplicationContext());
        settingsMain.setServiceStartTime();

        //NotificationHelper notificationHelper = new NotificationHelper(getApplicationContext());
        //notificationHelper.createNotification("LwSaleswise","Service Running");


        Intent resultIntent = new Intent(getApplicationContext() , RecordActivity.class);
        resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        PendingIntent resultPendingIntent = PendingIntent.getActivity(getApplicationContext(),
                0 /* Request code */, resultIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);


        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID,
                    NOTIFICATION_CHANNEL_NAME,NotificationManager.IMPORTANCE_NONE);
            ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(channel);

            notification = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                    .setContentIntent(resultPendingIntent)
                    .setContentTitle("LwSaleswise")
                    .setContentText("Service Running 2")
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setPriority(Notification.PRIORITY_HIGH).build();

            startForeground(101, notification);
        }else {
            notification = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                    .setContentIntent(resultPendingIntent)
                    .setContentTitle("LwSaleswise")
                    .setContentText("Service Running 2")
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setPriority(Notification.PRIORITY_HIGH).build();

            // Gets an instance of the NotificationManager service//
            NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            mNotificationManager.notify(101, notification);

            startForeground(101, notification);


        }

        return START_STICKY;
    }

    @Override
    public void onCreate() {
       // ContextCompat.startForegroundService(getApplicationContext(), new Intent(getApplicationContext(), RouteLocationServices.class));

        initializeLocationManager();


       /* try {
            mLocationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, LOCATION_INTERVAL, LOCATION_DISTANCE,
                    mLocationListeners[1]);
        } catch (SecurityException ex) {
            Log.i(TAG, "fail to request location update, ignore", ex);
        } catch (IllegalArgumentException ex) {
            Log.d(TAG, "network provider does not exist, " + ex.getMessage());
        }*/
        try {
            mLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, LOCATION_INTERVAL, LOCATION_DISTANCE,
                    mLocationListeners[0]);
        } catch (SecurityException ex) {
            Log.i(TAG, "fail to request location update, ignore", ex);
        } catch (IllegalArgumentException ex) {
            Log.d(TAG, "gps provider does not exist " + ex.getMessage());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try{
            trackLocations.clear();
            if (mLocationManager != null) {
                for (int i = 0; i < mLocationListeners.length; i++) {
                    try {
                        mLocationManager.removeUpdates(mLocationListeners[i]);
                       // LocationDAO.open(getApplicationContext()).deleteAllData();
                    } catch (Exception ex) {
                        Log.i(TAG, "fail to remove location listners, ignore", ex);
                    }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                stopForeground(true); //true will remove notification
            }

            totalDistance = 0;
        }catch (Exception e){
            e.printStackTrace();
        }
    }



    private void initializeLocationManager() {
        Log.e(TAG, "initializeLocationManager");
        if (mLocationManager == null) {
            mLocationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
        }
    }

    private void sendMessageToActivity(ArrayList<Location> l, String msg) {
        Intent intent = new Intent("GPSLocationUpdates");
        // You can also include some extra data.
        intent.putExtra("Status", msg);
       // Bundle b = new Bundle();
       // b.putParcelable("Location", (Parcelable) l);
        intent.putExtra("Location", l);
        intent.putExtra("Distance", totalDistance);
        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent);
    }


    private void calculateDistance(ArrayList<Location> locations) {

        double distance = 0;

        for(int i=0;i<locations.size();i++){
            Log.d("locations.get(i)", "" +  locations.get(i));
            Log.d("locations.get((i+1)", "" + locations.get((i+1)% locations.size()));
        }

//        distance += distanceBetweenTwoLatLng()

    }

   // public double CalculationByDistance(LatLng StartP, LatLng EndP) {
    public double CalculationByDistance(double lat1, double lon1, double lat2,  double lon2) {
        int Radius = 6371;// radius of earth in Km
        /*double lat1 = StartP.latitude;
        double lat2 = EndP.latitude;
        double lon1 = StartP.longitude;
        double lon2 = EndP.longitude;*/

        Log.d("lat1",""+ lat1);
        Log.d("lon1",""+ lon1);
        Log.d("lat2",""+ lat2);
        Log.d("lon2",""+ lon2);

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        double valueResult = Radius * c;
        double km = valueResult / 1;
        DecimalFormat newFormat = new DecimalFormat("####");
        int kmInDec = Integer.valueOf(newFormat.format(km));
        double meter = valueResult % 1000;
        int meterInDec = Integer.valueOf(newFormat.format(meter));
        Log.i("Radius Value", "" + valueResult + "   KM  " + kmInDec
                + " Meter   " + meterInDec);

        return Radius * c;
    }



    //calculate distance between two lat lang in km
    private double distanceBetweenTwoLatLng(double lat1, double lon1, double lat2, double lon2) {
        double theta = lon1 - lon2;
        double dist = Math.sin(deg2rad(lat1))
                * Math.sin(deg2rad(lat2))
                + Math.cos(deg2rad(lat1))
                * Math.cos(deg2rad(lat2))
                * Math.cos(deg2rad(theta));
        dist = Math.acos(dist);
        dist = rad2deg(dist);
        dist = dist * 60 * 1.1515;
        Log.d("calculated distance", "" + dist);
        return (dist);
    }

    private double deg2rad(double deg) {
        return (deg * Math.PI / 180.0);
    }

    private double rad2deg(double rad) {
        return (rad * 180.0 / Math.PI);
    }
}