package com.logicowise.lwsaleswise.salesman_activities.record_activity;


import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.FileProvider;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;
import com.logicowise.lwsaleswise.GPXio.GpxExporter;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.app.AppConfig;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.DatabaseHandler;
import com.logicowise.lwsaleswise.dbmodel.LocationDAO;
import com.logicowise.lwsaleswise.pojo.Bits;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.CustomSearchableSpinner;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.RouteLocationServices;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

/**
 * A simple {@link Fragment} subclass.
 */
public class RecordActivityFragment extends Fragment implements OnMapReadyCallback,
        LocationListener,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener{

    //layout elemets
    TextView closeActivity;
    SettingsMain settingsMain;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION = 99;
    String TAG = "RecordActivityFragment";

    //get gps staus
    LocationManager locationManager;

    //map elements
    private GoogleMap mMap;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    //private Marker currLocationMarker;
    private LatLng curr_latLng;

    String isStarted = "false";

    View view;

    //tracking location elements
    //ArrayList<Location> trackLocations = new ArrayList();

    //GPX file implementation
    //floating point button
    public static  Button recordRoute;
    //GPX FILE NAME
    //File exportedFile = null;

    public RecordActivityFragment() {
        // Required empty public constructor
    }

    BroadcastReceiver mMessageReceiver;

    //service intent
    Intent routeLocationServiceIntent;

    ArrayList<Location> trackLocations;
    public static boolean isActive = false;
    private static ArrayList<Location> locations = new ArrayList();

    //beats layout elemets
    CustomSearchableSpinner selectBeatsSpinner;

    Button bckDB;
    double totalRecordedDistance = 0;

    @Override
    public void onStart() {
        super.onStart();
        isActive = true;
        Log.d("isActive in start" , "" +  isActive);
    }

    @Override
    public void onStop() {
        super.onStop();
        isActive = false;
    }

    ArrayList<Bits> bitsList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_record_activity, container, false);

        //initialize bradcast receiver  and get tracking points detailss
        mMessageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Get extra data included in the Intent
                try {
                    String message = intent.getStringExtra("Status");
                    Log.d(TAG, message);
                    trackLocations = (ArrayList<Location>) intent.getSerializableExtra("Location");
                    totalRecordedDistance = intent.getDoubleExtra("Distance", 0);
                    locations.clear();
                    locations.addAll(trackLocations);
                    if (isActive) {
                        if (isStarted.equals("true") && mMap != null) {    // check for record btn
                            drawLine(locations, mMap);    //draw polylone on map
                        }
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        };

        bckDB = view.findViewById(R.id.bckDB);
        bckDB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try{
                    String backupDBPath = "lwsaleswise.bck";
                    File backupDB = null;
                    try {
                        File sd = Environment.getExternalStorageDirectory();
                        File sd1 = new File(Environment.getExternalStorageDirectory()+"/Database/");

                        if (!sd1.exists()) {
                            sd1.mkdirs();
                        }

                        if (sd1.canWrite()) {
                            //  databasePath = getActivity().getDatabasePath("lwsaleswise").getAbsolutePath();
                            String currentDBPath = getActivity().getDatabasePath("lwsaleswise").getAbsolutePath();;

                            File currentDB = new File(currentDBPath);
                            backupDB = new File(sd1, backupDBPath);

                            if (!currentDB.exists()) {

                            } else {
                                FileChannel src = new FileInputStream(currentDB).getChannel();
                                FileChannel dst = new FileOutputStream(backupDB).getChannel();
                                dst.transferFrom(src, 0, src.size());
                                src.close();
                                dst.close();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                    Uri uri= null;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        uri = FileProvider.getUriForFile(
                                getActivity(), getActivity()
                                        .getPackageName() + ".provider", backupDB);
                    }else{
                        uri = Uri.fromFile(backupDB);
                    }

                    if(uri != null){
                            //Uri uri = Uri.fromFile(backupDB);
                        Intent share = new Intent(Intent.ACTION_SEND);
                        //                share.setPackage("com.google.android.apps.docs");
                        share.setDataAndType(uri,"*/*");
                        share.putExtra(Intent.EXTRA_STREAM, uri);
                        startActivity(Intent.createChooser(share, "share db file"));

                    }

                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        initView();

        // Loading map fragments
        initiateMap();

        //get service state
        if(Utils.isRouteLocationServicesRunning(getActivity())) {    //service is in running state
            Log.d("In running service",".");
            try{
                isStarted = "true";
                Log.d(TAG, "service running");
               // recordRoute.setImageResource(R.drawable.ic_pause_black_24dp);
                recordRoute.setText("Stop My Route");
                settingsMain.setRecordingMessage("started");
                if (isActive) {
                    System.out.println("isActive :: " + isActive);
                    locations.clear();
                    locations.addAll(RouteLocationServices.trackLocations);
                    if (isStarted.equals("true") && mMap != null) {    // check for record btn
                         drawLine(locations, mMap);    //draw polylone on map
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{   //if service is not running but previous route is not closed frm salesman then ask salesman to add existring rout to old route
                // or mark it as complteted

            Log.d("In service not running",".");
            //check for previous route is alive or not
            final SalesmanRoutes getAliveRoute = LocationDAO.open(getActivity()).getAliveRoute(settingsMain.getUserLogin());

            if(getAliveRoute != null){  //if route is present

                Log.d(" In getAliveRouteSize",".");

                AlertDialog.Builder routeAvailDialog = new AlertDialog.Builder(getActivity());
                routeAvailDialog.setTitle("Route Available");
                routeAvailDialog.setCancelable(false);

               // routeAvailDialog.setMessage("Select Action");

                String[] pictureDialogItems = {
                        "Start from previous route",
                        "Save previous and start new route" };

                routeAvailDialog.setItems(pictureDialogItems,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                switch (which) {
                                    case 0:    //start from previous route

                                        try{
                                            List<String> previousLocationsList = Arrays.asList(getAliveRoute.getAppededLatLng().split("\\s*,\\s*"));

                                            Log.d("previousLocationsList", "" + previousLocationsList.size());
                                            ArrayList<Location> previousLocations = new ArrayList();

                                            Location locObj = null;

                                            for(int i=0;i<previousLocationsList.size();i++){
                                                locObj = new Location("");

                                                String locationObjString = previousLocationsList.get(i);
                                                Log.d("locationObjString", locationObjString);
                                                String[] separatedValue = locationObjString.split("#");

                                                Double lat = Double.valueOf(separatedValue[0]);
                                                Double lng = Double.valueOf(separatedValue[1]);
                                                Long time = Long.valueOf(separatedValue[2]);

                                                Log.d("lat", "" + lat);

                                                locObj.setLatitude(lat);
                                                locObj.setLongitude(lng);
                                                locObj.setTime(time);
                                                previousLocations.add(locObj);
                                            }

                                            Log.d("previousLocations size ", "" + previousLocations.size());

                                            //start service
                                            RouteLocationServices.trackLocations.addAll(previousLocations);
                                            RouteLocationServices.totalDistance = getAliveRoute.getTotalDistance();

                                            isStarted = "true";
                                            //recordRoute.setImageResource(R.drawable.ic_pause_black_24dp);
                                            recordRoute.setText("Stop My Route");
                                            Toast.makeText(getActivity(), "Recording started", Toast.LENGTH_SHORT).show();
                                            settingsMain.setRecordingMessage("started");
                                            //getActivity().finish();


                                            //Start our own service
                                            LocalBroadcastManager.getInstance(getActivity()).registerReceiver(
                                                    mMessageReceiver, new IntentFilter("GPSLocationUpdates"));
                                            Log.d(TAG, "receiver register with service");
                                            getActivity().startService(routeLocationServiceIntent);

                                            if (isActive) {
                                                System.out.println("isActive :: " + isActive);
                                                locations.clear();
                                                locations.addAll(RouteLocationServices.trackLocations);
                                                if (isStarted=="true" && mMap != null) {    // check for record btn
                                                    drawLine(locations, mMap);    //draw polylone on map
                                                }
                                            }


                                        }catch (Exception e){
                                            e.printStackTrace();
                                        }
                                        break;
                                    case 1:  //save previuos and start new route

                                        //mark route is closed... update status as alive = 0
                                        LocationDAO.open(getActivity()).closePreviousRoute(Utils.getDate("yyyy-MM-dd HH:mm:ss"), settingsMain.getUserLogin());

                                        //start service
                                        isStarted = "true";
                                       // recordRoute.setImageResource(R.drawable.ic_pause_black_24dp);
                                        recordRoute.setText("Stop My Route");
                                        Toast.makeText(getActivity(), "Recording started", Toast.LENGTH_SHORT).show();
                                        settingsMain.setRecordingMessage("started");
                                       // getActivity().finish();

                                        //Start our own service
                                        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(
                                                mMessageReceiver, new IntentFilter("GPSLocationUpdates"));
                                        Log.d(TAG, "receiver register with service");
                                        getActivity().startService(routeLocationServiceIntent);

                                        break;
                                }
                            }
                        });
                routeAvailDialog.show();

            }

        }

        //start tracking of salesman
        recordRoute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Log.d("value of is started",isStarted);
                try{
                    if(isStarted.equals("true")){   //if already start tracking stop the tracking
                        // recordRoute.setImageResource(R.drawable.ic_play_arrow_black_24dp);

                        Log.d("button disabled",".");

                        recordRoute.setEnabled(false);

                        recordRoute.setText("Start My Route");
                        isStarted = "false";
                        settingsMain.setRecordingMessage("stopped");
                        Log.d("my recording msg",settingsMain.getRecodingMsg());
                        Toast.makeText(getActivity(), "Recording Stopped", Toast.LENGTH_SHORT).show();
                        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(mMessageReceiver);
                        Log.d(TAG, "receiver unregister with service");
                        getActivity().stopService(routeLocationServiceIntent);   //stop service

                        //update route end status in local database
                        LocationDAO.open(getActivity()).updateEndStatus(Utils.getDate("yyyy-MM-dd HH:mm:ss"), settingsMain.getUserLogin());


                        locations.clear();   //clear all location entries\
                        if (mMap!= null){
                            mMap.clear();
                        }


                    }else{///  start tracking

                        isStarted = "true";
                        recordRoute.setText("Stop My Route");
                        settingsMain.setRecordingMessage("started");
                        Toast.makeText(getActivity(), "Recording started", Toast.LENGTH_SHORT).show();

                        //Start our own service
                        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(
                                mMessageReceiver, new IntentFilter("GPSLocationUpdates"));
                        Log.d(TAG, "receiver register with service");
                        getActivity().startService(routeLocationServiceIntent);
                    }


                    //perform ony if network is available
                    if(SettingsMain.isConnectingToInternet(getActivity())){

                        try{

                            //if service is not running then perform to save gpx data to server
                            if(isStarted.equals("false")){
                                //check for unsync gpx data from local to server
                                //get list of unsynced data
                                List<SalesmanRoutes> unsyncedSalesmanRoutesList = LocationDAO.open(getActivity()).getAllUnSyncedRoutes( settingsMain.getUserLogin(), "");

                                if(unsyncedSalesmanRoutesList.size() != 0){   // check for size greater than zero
                                    Log.d("unsyncedSalesmanRoutesL", " " + unsyncedSalesmanRoutesList.size());
                                    SalesmanRoutes salesmanRoutes = null;
                                    double newDistance=0;

                                    //parse list
                                    for(int i=0;i<unsyncedSalesmanRoutesList.size();i++){

                                        salesmanRoutes = unsyncedSalesmanRoutesList.get(i);

                                        //split string get location ponts
                                        List<String> previousLocationsList = Arrays.asList(salesmanRoutes.getAppededLatLng().split("\\s*,\\s*"));

                                        Log.d("previousLocationsList", "" + previousLocationsList.size());
                                        ArrayList<Location> previousLocations = new ArrayList();

                                        Location locObj = null;

                                        for(int j=0;j<previousLocationsList.size();j++){
                                            locObj = new Location("");

                                            String locationObjString = previousLocationsList.get(j);
                                            Log.d("locationObjString", locationObjString);
                                            String[] separatedValue = locationObjString.split("#");

                                            Double lat = Double.valueOf(separatedValue[0]);
                                            Double lng = Double.valueOf(separatedValue[1]);
                                            Long time = Long.valueOf(separatedValue[2]);

                                            Log.d("lat", "" + lat);

                                            locObj.setLatitude(lat);
                                            locObj.setLongitude(lng);
                                            locObj.setTime(time);
                                            previousLocations.add(locObj);    //add location to location list
                                        }

                                        Log.d("previousLocations size ", "" + previousLocations.size());

                                        //after getting locationst create gpx file

                                        //get last and start latlng to get address
                                        Location startLatLng = null;
                                        Location LastLatLng = null;
                                        if(previousLocations.size() != 0){
                                            startLatLng = previousLocations.get(0);   //start latlng
                                            LastLatLng = previousLocations.get(previousLocations.size()-1);   //end latlng
                                        }

                                        Log.d("startLatLng ", startLatLng.toString());
                                        Log.d("LastLatLng ", LastLatLng.toString());

                                        //double newDistance=Utils.CalculationByDistance(startLatLng.getLatitude(),startLatLng.getLongitude(),LastLatLng.getLatitude(),LastLatLng.getLongitude());

                                        File gpxFile = Utils.getGpxFile(previousLocations);   //get gpx file data

                                        if(gpxFile != null){    //id file is not null
                                            try {    // upload gpx file to server

                                                String content = Utils.convertStreamToString(gpxFile);

                                                System.out.println(" exported file content :: " + content);

                                                if(SettingsMain.isConnectingToInternet(getActivity())){

                                                    String fileName = gpxFile.getName();
                                                    String[] arr = fileName.split("_");

                                                    for(int k=0;k<previousLocations.size()-1;k++) {
                                                        Location start = previousLocations.get(k);
                                                        Location end = previousLocations.get(k+1);
                                                        newDistance=newDistance+Utils.CalculationByDistance(start.getLatitude(),start.getLongitude(),end.getLatitude(),end.getLongitude());
                                                        Log.d("NewDistance", String.valueOf(newDistance));
                                                    }

                                                    Log.d("outside NewDistance", String.valueOf(newDistance));
                                                    LocationDAO.open(getActivity()).updateLocationPoint(newDistance);

                                                    //upload
                                                    // storeLocationFile(settingsMain.getUserLogin(), arr[1], content, startLatLng, LastLatLng);
                                                    Utils.storeLocationFile(getActivity(), newDistance, salesmanRoutes.getRouteId()  ,settingsMain.getUserLogin(), salesmanRoutes.getRouteDate(),
                                                            salesmanRoutes.getStartDate(), content, startLatLng, LastLatLng);
                                                }  //check for network availaibity

                                            } catch (FileNotFoundException e) {
                                                e.printStackTrace();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }

                                    }

                                }

                            }

                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }else{
                        Log.d("RecordActivityFragment", " no internet");
                        recordRoute.setEnabled(true);
                    }



                    /*//save gpx file to server
                    if(!isStarted){
                        //create location gpx file with latlang

                        Log.d("locations list size " , "" + locations.size());

                        Location startLatLng = null;
                        Location LastLatLng = null;
                        if(locations.size() != 0){
                            startLatLng = locations.get(0);
                            LastLatLng = locations.get(locations.size()-1);
                        }

                        Log.d("startLatLng ", startLatLng.toString());
                        Log.d("LastLatLng ", LastLatLng.toString());

                        saveLocationToGPXFile(locations);   //create GPX file and store to local db

                       *//* //update route end status in local database
                        LocationDAO.open(getActivity()).updateEndStatus(Utils.getDate("yyyy-MM-dd HH:mm:ss"));*//*

                        try {    // upload gpx file to server

                            String content = convertStreamToString(exportedFile);

                            System.out.println(" exported file content :: " + content);

                            if(SettingsMain.isConnectingToInternet(getActivity())){

                                String fileName = exportedFile.getName();
                                String[] arr = fileName.split("_");

                                //upload
                               // storeLocationFile(settingsMain.getUserLogin(), arr[1], content, startLatLng, LastLatLng);
                                storeLocationFile(settingsMain.getUserLogin(), Utils.getDate("yyyy-MM-dd HH:mm:ss"), content, startLatLng, LastLatLng);
                            }  //check for network availaibity

                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }*/
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });

        //close activity btn
        closeActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
            }
        });

        selectBeatsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    //selectBeatsSpinner.isSpinnerDialogOpen = false;
                    Log.d("bit position ", "" + position);
                    if(position!= 0){
                        Bits bits = bitsList.get(position);
                        settingsMain.setTodaysBits(bits);

                        //on slecting bit load save customers offline
                        getCustomersData(bits);
                    }

                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (checkGPSStatus()) {
            Log.d("checkGPSStatus", "true");
        } else {
            Log.d("checkGPSStatus", "false");
            new AlertDialog.Builder(getActivity())
                    .setTitle("Location permission")
                    .setMessage("Location services are disabled. Would you like to enable them?")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                            startActivity(intent);
                        }
                    })
                    /*.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    })*/
                    .setCancelable(false)
                    .create()
                    .show();
        }
        //checkLocationPermission();
    }


    private void initView() {
        try {
            settingsMain = new SettingsMain(getActivity());
            recordRoute = view.findViewById(R.id.floatingActionButton);
            closeActivity = view.findViewById(R.id.close_activity);
           // recordRoute.setImageResource(R.drawable.ic_play_arrow_black_24dp);
            recordRoute.setText("Start My Route");
            isActive = true;
            //initialize service intent
            routeLocationServiceIntent = new Intent(getActivity(), RouteLocationServices.class);


            // trackLocations = new ArrayList<>();

            //spinner elemests id
            selectBeatsSpinner = view.findViewById(R.id.selectBeatsSpinner);
            selectBeatsSpinner.setTitle("Select Beat");

            loadBeatsData();

            //enable gps first
            if (checkGPSStatus()) {
                Log.d("checkGPSStatus", "true");
            } else {
                Log.d("checkGPSStatus", "false");
                new AlertDialog.Builder(getActivity())
                        .setTitle("Location permission")
                        .setMessage("Location services are disabled. Would you like to enable them?")
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivity(intent);
                            }
                        })
                       /* .setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        })*/
                        .setCancelable(false)
                        .create()
                        .show();
            }
            checkLocationPermission();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //load beats data to spinner
    private void loadBeatsData(){
        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_BEATS, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_BEATS ", "" + response.toString());

                            if (response.getBoolean("success")) {

                                JSONArray jsonArray = response.getJSONArray("data");

                                final ArrayList<String> SpinnerOptions;
                                SpinnerOptions = new ArrayList<>();
                                Bits bits = null;
                                Log.d("jArray size " , ""+ jsonArray.length());

                                //get previous bit selected
                                Bits previousBit = settingsMain.getTodaysBits();
                                int bitIdPosition = 0;

                                SpinnerOptions.add("Select Beat");
                                bitsList.add(null);

                                for(int i=0;i<jsonArray.length();i++){
                                    JSONObject jObj = jsonArray.getJSONObject(i);
                                    SpinnerOptions.add(jObj.getString("bit") + ", " + jObj.getString("city"));
                                    bits = new Bits();
                                    bits.setBitId(jObj.getInt("id"));
                                    bits.setArea(jObj.getString("bit"));
                                    bits.setCity(jObj.getString("city"));
                                    bitsList.add(bits);

                                    if(previousBit != null){
                                        if(previousBit.getBitId() == jObj.getInt("id")){
                                            bitIdPosition = i+1;
                                        }
                                    }
                                }

                                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, SpinnerOptions);
                                dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
                                // attaching data adapter
                                selectBeatsSpinner.setAdapter(dataAdapter);
                                Log.d("bitIdPosition", "" + bitIdPosition);
                                selectBeatsSpinner.setSelection(bitIdPosition);

                            }else {
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        }catch (Exception e){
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
                    Log.d("bapp_getMessageText", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("bapp_getMessageText", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Log.d("bapp_getMessageText", responseString);
                }

                @Override
                public void onFinish() {
                    super.onFinish();
                    //SettingsMain.hideDilog();
                }

                @Override
                public void onCancel() {
                    super.onCancel();
                    //SettingsMain.hideDilog();
                }
            });


        }else {
            //SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


    //map functions
    private void initiateMap() {

        try {
            if (mMap == null) {
                SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_fragment);
                mapFragment.getMapAsync(this);   //call onMapReady
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //check gps is on or off
    public boolean checkGPSStatus(){
        boolean gpsStatus = false;
        try {
            locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
            gpsStatus = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        }catch (Exception e){
            e.printStackTrace();
        }

        return gpsStatus;
    }

    public boolean checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(getActivity(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(),
                    Manifest.permission.ACCESS_FINE_LOCATION)) {

                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                new AlertDialog.Builder(getActivity())
                        .setTitle("Location permission")
                        .setMessage("Allow Location permission")
                        .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                //Prompt the user once explanation has been shown
                                ActivityCompat.requestPermissions(getActivity(),
                                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                        MY_PERMISSIONS_REQUEST_LOCATION);
                            }
                        })
                        .create()
                        .show();


            } else {
                // No explanation needed, we can request the permission.
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        MY_PERMISSIONS_REQUEST_LOCATION);
            }
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        try {
            mMap = googleMap;
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

            if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            mMap.setMyLocationEnabled(true);

            buildGoogleApiClient();

            mGoogleApiClient.connect();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        Log.d(TAG, "onConnected");

        if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Location mLastLocation = LocationServices.FusedLocationApi.getLastLocation(
                mGoogleApiClient);

        if (mLastLocation != null) {
            //place marker at current position
            curr_latLng = new LatLng(mLastLocation.getLatitude(), mLastLocation.getLongitude());
        }

//get service state
        if(Utils.isRouteLocationServicesRunning(getActivity())) {    //service is in running state

            try{
               // isStarted = true;
              //  Log.d(TAG, "service running");
              //  recordRoute.setImageResource(R.drawable.ic_pause_black_24dp);
                if (isActive) {
                    System.out.println("isActive :: " + isActive);
                    locations.clear();
                    locations.addAll(RouteLocationServices.trackLocations);
                    totalRecordedDistance = RouteLocationServices.totalDistance;
                    if (isStarted=="true" && mMap != null) {    // check for record btn
                        drawLine(locations, mMap);    //draw polylone on map
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }


        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(0); //0 seconds
        mLocationRequest.setFastestInterval(0); //0 seconds
        mLocationRequest.setPriority(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY);

        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);

    }

    @Override
    public void onConnectionSuspended(int i) {
        Toast.makeText(getActivity(), "GPS Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onLocationChanged(Location location) {

        // Creating a LatLng object for the current location
       // LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        int accuracy= (int) location.getAccuracy();

        Log.d("Accuracy:", String.valueOf(accuracy));


        LatLng latLng = null;
        // if(accuracy<12) {
        // Creating a LatLng object for the current location
        latLng = new LatLng(location.getLatitude(), location.getLongitude());
        //  }


        // Showing the current location in Google Map
       // mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));

        //zoom to current position:
        CameraPosition cameraPosition = new CameraPosition.Builder()
                .target(latLng).zoom(19).build();

        mMap.animateCamera(CameraUpdateFactory
                .newCameraPosition(cameraPosition));

        mMap.getUiSettings().setZoomControlsEnabled(true);

        Log.d(TAG, "Location Changed :: " + latLng);
    }

    //draw line on map
    private void drawLine(ArrayList<Location> points, GoogleMap googleMap){

        //   googleMap.clear();  //clears all Markers and Polylines
       // System.out.println("point :: " + points);
        PolylineOptions line = new PolylineOptions().width(5).color(Color.BLUE).zIndex(30).visible(true);
        for (int i = 0; i < points.size(); i++) {
            LatLng point = new LatLng(points.get(i).getLatitude(), points.get(i).getLongitude());   // get lat and lang from location
            line.add(point);   //add to polyline options
            System.out.println("point latlng at " + i + " :: " + point.toString());
            Log.d("point latlng ", point.toString());
        }
        Log.d("points size : " , "" + points.size());

        googleMap.addPolyline(line); //add Polyline
    }

    //save location lines to gpx file
   /* private void saveLocationToGPXFile(ArrayList<Location> locations){

        //initialize all elemets
        GpxExporter exporter = new GpxExporter();

        int noOfLocations = locations.size();

        try {
            //create directory in file systems
            String dirPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + AppConfig.ROOTFOLDERNAME;
            String fileDirPath = dirPath + "/GPXFiles";

            File file  = new File(dirPath);
            File childfolder  = new File(fileDirPath);

            //check for root directory
            if(!file.exists()){
                file.mkdir();
                childfolder.mkdir();
            }else{   // if present create child directory
                if(!childfolder.exists()){
                    childfolder.mkdir();
                }
            }

            exportedFile = new File(fileDirPath, "location_" + Utils.getDate("ddMMyyyyHHmmss") + ".gpx");
            exportedFile.createNewFile();

            System.out.println("File stored at " + exportedFile.getAbsolutePath() + " name :: " + exportedFile.getName());

            exporter.prepare(new FileOutputStream(exportedFile));
        } catch (FileNotFoundException e) {
            Log.d("Activity", "Error opening stream for output file");
        } catch (IOException e) {
            Log.d("Activity", "Error creating export file.");
        }

        exporter.writeHeader();
        if (noOfLocations > 0) {
            exporter.writeBeginTrack(locations.get(0));
            exporter.writeOpenSegment();
            int written = 0;
            int debug = Integer.MAX_VALUE;
            for (Location location : locations) {
                exporter.writeLocation(location);
                if (written % 5 == 0) {
                    //    publishProgress();
                }
                written++;

                if (written > debug) {
                    break;
                }
            }
            exporter.writeCloseSegment();
            exporter.writeEndTrack(locations.get(noOfLocations - 1));
        }
        exporter.writeFooter();
        exporter.close();
    }*/


    //sync data to local database
    private void getCustomersData(Bits selectedBits) {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                if(selectedBits != null){
                    params.put("salesman_todays_bit_id", selectedBits.getBitId());
                }else{
                    params.put("salesman_todays_bit_id", 0);
                }


            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_CUSTOMERS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    // SettingsMain.hideDilog();
                    Log.d("Info getCustomers", response.toString());

                    try{
                        if(response.length() > 0){

                            if(response.getBoolean("success")){

                                JSONArray custArray = response.getJSONArray("data");
                                Customers cust;
                                JSONObject jObj = null;

                                //delete all customers list first

                                //begin database opertions
                                SQLiteDatabase sqLiteDatabase = DatabaseHandler.getHelper(getActivity()).getWritableDatabase();
                                sqLiteDatabase.beginTransaction();    //begin trasactions

                                CustomersDAO.open(getActivity()).deleteCustomers(settingsMain.getUserLogin());    //delete all customers

                                try{
                                    for(int i=0;i<custArray.length();i++){
                                        jObj = custArray.getJSONObject(i);

                                        Log.d("cust obj at " + i, jObj.toString());
                                        cust = new Customers();

                                        cust.setName(jObj.getString("name"));
                                        cust.setBusinessName(jObj.getString("business_name"));
                                        cust.setAddress(jObj.getString("address"));
                                        cust.setEmail(jObj.getString("email"));
                                        cust.setPhone(jObj.getString("phone"));
                                        cust.setId(jObj.getInt("id"));
                                        cust.setLongitude(jObj.getDouble("longitude"));
                                        cust.setLatitude(jObj.getDouble("latitude"));
                                        cust.setPostal_code(jObj.getString("postal_code"));
                                        cust.setCity(jObj.getString("city"));

                                        //extra fields
                                        cust.setGSTNo(jObj.getString("vat_no"));
                                        cust.setFSSAINumber(jObj.getString("fssai_no"));
                                        cust.setBitId(jObj.getInt("bit_id"));
                                        cust.setStateTinNo(jObj.getInt("state"));
                                        cust.setCompanyId(jObj.getInt("company_id"));
                                        cust.setSalesmanId(settingsMain.getUserLogin());
                                        cust.setIsSynced(1);   //1 -> synced      //0 -> unsynced


                                        Log.d("","cust added");

                                        CustomersDAO.open(getActivity()).insertCustomer(cust);    //sav customer
                                    }

                                    sqLiteDatabase.setTransactionSuccessful();   //set successfully transactions
                                    sqLiteDatabase.endTransaction(); //end

                                    Toast.makeText(getActivity(), "Successfully synced all customers", Toast.LENGTH_SHORT).show();


                                }catch (Exception e){
                                    Toast.makeText(getActivity(), "Something Went wrong.. Please Update Product Again", Toast.LENGTH_SHORT).show();
                                    e.printStackTrace();
                                }

                            }else{    //if success is false
                                Toast.makeText(getActivity(), response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        }

                        SettingsMain.hideDilog();

                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("GET_CUSTOMERS", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_CUSTOMERS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("GET_CUSTOMERS", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFinish() {
                    super.onFinish();
                    // SettingsMain.hideDilog();
                }

                @Override
                public void onCancel() {
                    super.onCancel();
                    // SettingsMain.hideDilog();
                }


            });
            // SettingsMain.hideDilog();

        }else{
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
            //SettingsMain.hideDilog();
        }
    }





}
