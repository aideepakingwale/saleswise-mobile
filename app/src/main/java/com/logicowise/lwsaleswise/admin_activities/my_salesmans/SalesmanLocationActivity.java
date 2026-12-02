package com.logicowise.lwsaleswise.admin_activities.my_salesmans;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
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
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.pojo.SalesmansCurrLocation;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONObject;

import java.io.Serializable;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

public class SalesmanLocationActivity extends AppCompatActivity implements OnMapReadyCallback,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener{

    private GoogleMap mMap;
    GoogleApiClient mGoogleApiClient;
    SettingsMain settingsMain;

    Intent intent;
    Salesmans salesmanData = null;
    SalesmansCurrLocation salesmanCurrLocation = null;
    ImageView btnRefreshActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salesman_location);
        setTitle("Salesman Location");

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        initView();

        btnRefreshActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(salesmanData != null) {
                    getSalesmanCurrentLocation(salesmanData);
                }
            }
        });

    }

    private void initView() {

        settingsMain = new SettingsMain(SalesmanLocationActivity.this);

        btnRefreshActivity = findViewById(R.id.btnRefreshActivity);

        Intent intent = getIntent();
        salesmanData = (Salesmans) intent.getSerializableExtra("salesmansData");
        Log.d("salesmans id " , "" +  salesmanData.getSalesmanName() +  salesmanData.getId() );
        salesmanCurrLocation = (SalesmansCurrLocation) intent.getSerializableExtra("salesmansCurrLocation");
        Log.d("salesmanCurrLocation" , "" +  salesmanCurrLocation.getSalesmanId() +  salesmanCurrLocation.getId() );

        getSalesmanCurrentLocation(salesmanData);



    }

    private void initiateMap() {

        try {
            if (mMap == null) {
                SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
                mapFragment.getMapAsync(SalesmanLocationActivity.this);   //call onMapReady
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        if (ActivityCompat.checkSelfPermission(SalesmanLocationActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(SalesmanLocationActivity.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        mMap.setMyLocationEnabled(true);

        buildGoogleApiClient();

        mGoogleApiClient.connect();
    }

    protected synchronized void buildGoogleApiClient() {
        // Toast.makeText(this, "buildGoogleApiClient", Toast.LENGTH_SHORT).show();
        mGoogleApiClient = new GoogleApiClient.Builder(SalesmanLocationActivity.this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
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

    @Override
    public void onConnected(@Nullable Bundle bundle) {
       // Toast.makeText(SalesmanLocationActivity.this, "onConnected", Toast.LENGTH_SHORT).show();

        if (ActivityCompat.checkSelfPermission(SalesmanLocationActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(SalesmanLocationActivity.this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        if(mMap !=null && salesmanCurrLocation != null){
            LatLng latLng = new LatLng(salesmanCurrLocation.getLat(), salesmanCurrLocation.getLng() );
            String title = salesmanData.getSalesmanName() +
                    "\n" + salesmanData.getEmail() + "\n" + salesmanData.getLoginStatus();

            mMap.clear();

            addMarkerToMap(mMap, latLng, title);
            Log.d("latLng" , latLng.toString());

            CameraPosition cameraPosition = new CameraPosition.Builder()
                    .target(latLng).zoom(17).build();

            mMap.animateCamera(CameraUpdateFactory
                    .newCameraPosition(cameraPosition));
        }


    }

    @Override
    public void onConnectionSuspended(int i) {
        Toast.makeText(SalesmanLocationActivity.this, "GPS Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    private void addMarkerToMap(GoogleMap googleMap, LatLng latLng, String title) {

        MarkerOptions markerOptions = new MarkerOptions();
        markerOptions.position(latLng);
        markerOptions.title(title);
        markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));
        googleMap.addMarker(markerOptions);

    }

    private void getSalesmanCurrentLocation(final Salesmans salesmans) {

        if (SettingsMain.isConnectingToInternet(SalesmanLocationActivity.this)) {
            SettingsMain.showDilog(SalesmanLocationActivity.this);
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("salesman_id", salesmans.getId());

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(SalesmanLocationActivity.this, UrlController.GET_SALESMANS_CURR_LOCATION, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_SALESMANS_CURR_LOCA", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    //0 for not logged in
                                    //1 for lgged in
                                    JSONObject salesmanCurrObj = response.getJSONObject("data").getJSONObject("salesmans");
                                    Log.d("salesmanCurrArray", salesmanCurrObj.toString());

                                    SalesmansCurrLocation salesmansCurrLocation = null;

                                    if(salesmanCurrObj != null){
                                        salesmansCurrLocation = new SalesmansCurrLocation();

                                        salesmansCurrLocation.setId(salesmanCurrObj.getInt("id"));
                                        salesmansCurrLocation.setSalesmanId(salesmanCurrObj.getInt("salesman_id"));
                                        salesmansCurrLocation.setDate(salesmanCurrObj.getString("date"));
                                        salesmansCurrLocation.setLat(salesmanCurrObj.getDouble("latitude"));
                                        salesmansCurrLocation.setLng(salesmanCurrObj.getDouble("longitude"));

                                        if(salesmanCurrObj.getInt("status") == 0){
                                            salesmansCurrLocation.setStatus("Logged In");
                                        }else{
                                            salesmansCurrLocation.setStatus("Logged Out");
                                        }
                                    }

                                    salesmanCurrLocation = salesmansCurrLocation;

                                    initiateMap();

                                    //Intent intent= new Intent(SalesmanLocationActivity.this, SalesmanLocationActivity.class);
                                    //intent.putExtra("salesmansCurrLocation", (Serializable) salesmansCurrLocation);
                                    //intent.putExtra("salesmansData", (Serializable) salesmans);
                                    //(intent);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                                Toast.makeText(SalesmanLocationActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable
                        throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("GET_SALESMANS_CURR_LO", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(SalesmanLocationActivity.this, String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("GET_SALESMANS_CURR_LO", String.valueOf(throwable instanceof ConnectTimeoutException));
                }
            });
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(SalesmanLocationActivity.this, "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


}
