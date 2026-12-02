package com.logicowise.lwsaleswise.admin_activities.my_salesmans;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.logicowise.lwsaleswise.R;

import java.util.ArrayList;

public class MyRouteActivity extends AppCompatActivity implements OnMapReadyCallback,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {

    private GoogleMap mMap;
    GoogleApiClient mGoogleApiClient;
    ArrayList<LatLng> approxLatLong = new ArrayList();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_route);
        setTitle("My Route");

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        initView();

        initiateMap();
    }

    private void initView() {
        approxLatLong.clear();
        Intent intent = getIntent();
        approxLatLong = intent.getParcelableArrayListExtra("locations");
        Log.d("locations points size ", "" + approxLatLong.size());
    }


    private void initiateMap() {

        try {
            if (mMap == null) {
                SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
                mapFragment.getMapAsync(this);   //call onMapReady
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        if (ActivityCompat.checkSelfPermission(MyRouteActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(MyRouteActivity.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        mMap.setMyLocationEnabled(true);

        buildGoogleApiClient();

        mGoogleApiClient.connect();
    }

    protected synchronized void buildGoogleApiClient() {
        // Toast.makeText(this, "buildGoogleApiClient", Toast.LENGTH_SHORT).show();
        mGoogleApiClient = new GoogleApiClient.Builder(MyRouteActivity.this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
       // Toast.makeText(MyRouteActivity.this, "onConnected", Toast.LENGTH_SHORT).show();

        if (ActivityCompat.checkSelfPermission(MyRouteActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(MyRouteActivity.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        if(approxLatLong.size() != 0){
            drawLine(approxLatLong);
        }else{
            Toast.makeText(this, "No Route Found", Toast.LENGTH_SHORT).show();
        }
        
    }

    @Override
    public void onConnectionSuspended(int i) {
        Toast.makeText(MyRouteActivity.this, "GPS Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    //draw line on map
    private void drawLine(ArrayList<LatLng> points){

        //   googleMap.clear();  //clears all Markers and Polylines
        System.out.println("point :: " + points);
        PolylineOptions options = new PolylineOptions().width(10).color(Color.BLUE).geodesic(true);
        LatLng firstPoint = null;
        LatLng lastPoint = null;
        for (int i = 0; i < points.size(); i++) {
            LatLng point = points.get(i);
            options.add(point);
            if (i == 0) {
                firstPoint = point;
            }
            if(i == points.size()-1){
                lastPoint = point;
            }
        }
        boolean cameraFlag = false;

        //add first marker to map  and zoom
        if(firstPoint != null){
            addMarkerToMap(firstPoint, "start");
            if(!cameraFlag) {    // for first time only zoom camera
                CameraPosition cameraPosition = new CameraPosition.Builder()
                        .target(firstPoint).zoom(17).build();

                mMap.animateCamera(CameraUpdateFactory
                        .newCameraPosition(cameraPosition));
                cameraFlag = true;
            }
        }

        //add last marker to map
        if(lastPoint != null){
            addMarkerToMap(lastPoint, "end");
        }

        mMap.addPolyline(options); //add Polyline
    }

    //add marker to given latlong
    private void addMarkerToMap(LatLng latLng, String startOEnd) {
        MarkerOptions markerOptions = new MarkerOptions();
        markerOptions.position(latLng);
        markerOptions.title(startOEnd);

        if(startOEnd.toUpperCase().equals("START")){
            markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
        }else{
            markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        }

        mMap.addMarker(markerOptions);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                //Write your logic here
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }



}
