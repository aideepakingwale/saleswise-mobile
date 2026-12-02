package com.logicowise.lwsaleswise.salesman_activities.record_activity;

import android.location.Location;
import android.location.LocationManager;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.utills.SettingsMain;


import java.util.ArrayList;

public class RecordActivity extends AppCompatActivity  {

    //layout elemets
    TextView closeActivity;
    SettingsMain settingsMain;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION = 99;

    //get gps staus
    LocationManager locationManager;

    //map elements
    private GoogleMap mMap;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    private Marker currLocationMarker;
    private LatLng curr_latLng;

    boolean isStarted = false;

    //tracking location elements
    ArrayList<Location> trackLocations = new ArrayList();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record);

        initview();
    }

    private void initview() {
        proceedAfterPermission();
    }

    private void startFragment(Fragment someFragment, String tag) {
        FragmentManager fm = getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);

        if(fragment == null){
            fragment = someFragment;
            fm.beginTransaction().add(R.id.frameContainer, fragment, tag).commit();   //add first fragment
        }
    }

    private void proceedAfterPermission(){
        try {
            startFragment(new RecordActivityFragment(), "RecordActivityFragment");
        }catch (Exception e){
            e.printStackTrace();
        }
    }



}
