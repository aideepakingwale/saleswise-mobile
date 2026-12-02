package com.logicowise.lwsaleswise.home;


import android.Manifest;
import android.app.ActivityManager;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;

import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.RecoverySystem;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.NavigationView;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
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
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.InvoiceAdapter;
import com.logicowise.lwsaleswise.adapter.ItemCustomersAdapter;
import com.logicowise.lwsaleswise.adapter.OfflinePlacedOrderAdapter;
import com.logicowise.lwsaleswise.adapter.OfflineProductListAdapter;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.LocationDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflineOrderTransactionsDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflinePlaceOrderDAO;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.helper.OfflinePlaceOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.OfflineOrderTransaction;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.pojo.Bits;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.RecordActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.logicowise.lwsaleswise.utills.Words;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class FragmentHome extends Fragment implements OnMapReadyCallback,
        LocationListener,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {


    public FragmentHome() {
        // Required empty public constructor
    }

    //layout elements
    private SettingsMain settingsMain;
    private Context context;
    Menu menu;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION = 99;
    View view;

    //map elements
    private GoogleMap mMap;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    private Marker currLocationMarker;
    private LatLng curr_latLng;
    final String markerTypeCustomer = "Customer";
    final String markerTypeSalesMan = "Salesman";
    LatLng latLngOnLocationChanged;

    //customer list layout
    RecyclerView recyclerView;
    ArrayList<Customers> listitems = new ArrayList<>();    //all customer list main
    ArrayList<Customers> customersListItems = new ArrayList<>();   //filter data from this list
    ItemCustomersAdapter itemCustomersAdapter;

    //get gps staus
    LocationManager locationManager;

    //route map
    Polyline routeMapLine = null;
    Bits todaysBitId = null;
    TextView noCustomersFound;
    TextView selectedBit;

    private boolean shouldRefreshFragment = false;

    //search customers automcompltertextview
    AutoCompleteTextView searchCustomers;
    List<String> customersNamesList = new ArrayList<>();

    //bluetoth elements
    BluetoothAdapter mBluetoothAdapter;
    public static int BT_REQUEST_CODE = 01;
    Spinner spinnerPairedBTDeviceList;
    List<String> pairedDeviceList = new ArrayList<>();

    List<OfflinePlaceOrder> offlinePlaceOrdersList;
    OfflinePlacedOrderAdapter offlinePlacedOrderAdapter = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //initiate setting and context
        context = getActivity();

        settingsMain = new SettingsMain(getActivity());
        String recordingMsg=settingsMain.getRecodingMsg();

        if(recordingMsg.equals("started")){
            startFragment(new FragmentHome(),"FragmentHome");
        }else{
            Intent intent=new Intent(getActivity(), RecordActivity.class);
            startActivity(intent);
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_home, container, false);
        getActivity().setTitle("Home");


        //get navigation menu for assigning menu names
        NavigationView navigation = getActivity().findViewById(R.id.nav_view);
        menu = navigation.getMenu();

        checkLocationPermission();   //check for the permission pf gps
        //initiate all ids
        initview();

        //getAllData();   // get data menus and others

        // Loading map fragments
        initiateMap();
        //getCustomersData();

        //check for offline orders if available upload to server
        try{
            //get sale orders list from database   // upload it on server
            offlinePlaceOrdersList = OfflinePlaceOrderDAO.open(getActivity()).getAllSaleRecords(settingsMain.getUserLogin(), "");
            Log.d("offlinePlaceOrdersi siz", "" + offlinePlaceOrdersList.size());

            if(offlinePlaceOrdersList.size() != 0){
                Utils.uploadOfflineOrdersToServer(getActivity(), offlinePlaceOrdersList, Utils.CREATE_INVOICE_VALUE);
            }else{
                Log.d("offline orders ", "not found");
            }
        }catch (Exception e){
            e.printStackTrace();
        }


        //check for routes are available in data base or not
        checkForOfflineRoutes();


        //onclik listner of autocomplete textview
        searchCustomers.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                try {
                    final int index = customersNamesList.indexOf(searchCustomers.getText().toString());
                    Customers getCustomers = listitems.get(index);
                    customersListItems.clear();
                    customersListItems.add(getCustomers);
                    showCustomerList(customersListItems);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        //add on text chnaged listner of textview
        searchCustomers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                customersListItems.clear();

                for(int i=0;i< listitems.size();i++){
                    customersListItems.add(listitems.get(i));
                }
                showCustomerList(customersListItems);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        return view;
    }


    private void startFragment(Fragment someFragment, String tag) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);

        if(fragment == null){
            fragment = someFragment;
            fm.beginTransaction().add(R.id.frameContainer, fragment, tag).commitAllowingStateLoss();   //add first fragment
        }
    }

    private void initview() {

        //enable gps first
        if(checkGPSStatus()){
            Log.d("checkGPSStatus" , "true");
        }else{
            Log.d("checkGPSStatus" , "false");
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

        recyclerView = view.findViewById(R.id.recyclerView);
        searchCustomers = view.findViewById(R.id.searchCustomers);
        recyclerView.setHasFixedSize(true);

        setTodaysBit();

        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(MyLayoutManager);

        //upload customer to server
        if(SettingsMain.isConnectingToInternet(getActivity())){
            Utils.syncCustomers(getActivity(), Utils.HOME_FRAGMENT);
           // getCustomersData();
        }
    }

    //get previous bit from shared preference and set todays bit to textview
    public void setTodaysBit(){
        todaysBitId = settingsMain.getTodaysBits();
        noCustomersFound = view.findViewById(R.id.noCustomersFound);
        selectedBit = view.findViewById(R.id.selectedBit);
        if(todaysBitId != null){
            selectedBit.setText("" + todaysBitId.getArea() +", " + todaysBitId.getCity() );    //set todays bit
        }else{
            selectedBit.setText("Please Select Todays Beat");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if(!checkGPSStatus()){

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

        if(shouldRefreshFragment){
            shouldRefreshFragment = false;
            setTodaysBit();
            getCustomersData();
        }
    }

    private void getCustomersData() {

        //get offline customers

        try{
            listitems.clear();
            String bitId;
            if(todaysBitId != null){
               bitId= String.valueOf(todaysBitId.getBitId());
            }else{
                bitId = "0";
            }
            listitems = (ArrayList<Customers>) CustomersDAO.open(getActivity()).getAllCustomersByBitID(settingsMain.getSalesPersonCompnyId(), settingsMain.getUserLogin(), bitId,"");   //get all customer to main list
            Log.d("offline customer size ", "" + listitems.size());
            if(listitems.size() != 0){

                if(settingsMain.getTodaysBits()!= null){    // if bit is selected then only show customer list
                    recyclerView.setVisibility(View.VISIBLE);
                    noCustomersFound.setVisibility(View.GONE);
                    // listitems.clear();
                    customersListItems.clear();
                    customersNamesList.clear();
                    mMap.clear();

                    for(int i=0;i<listitems.size();i++){
                        customersNamesList.add(listitems.get(i).getId() + " " + listitems.get(i).getBusinessName());


                        if(mMap != null){
                            LatLng latLng = new LatLng(listitems.get(i).getLatitude(), listitems.get(i).getLongitude());
                            addMarkerToMap(mMap, latLng, listitems.get(i).getBusinessName(), markerTypeCustomer);
                            listitems.get(i).setLatLng(latLng);

                            //calculate distance form current location
                            // Log.d("current lat ", curr_latLng.toString());
                            // Log.d("cust lat ", latLng.toString());
                            // distanceBetweenTwoLatLng(curr_latLng.latitude, curr_latLng.longitude, latLng.latitude, latLng.longitude);
                        }

                        customersListItems.add(listitems.get(i));
                    }

                    showCustomerList(customersListItems);
                }

            }else{
                if(SettingsMain.isConnectingToInternet(getActivity())){
                    //  SettingsMain.showDilog(getActivity());

                    RequestParams params = new RequestParams();
                    try{

                        params.put("company_id", settingsMain.getSalesPersonCompnyId());
                        params.put("email", settingsMain.getUserName());
                        params.put("password", settingsMain.getUserPassword());
                        if(todaysBitId != null){
                            params.put("salesman_todays_bit_id", todaysBitId.getBitId());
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
                                        recyclerView.setVisibility(View.VISIBLE);
                                        noCustomersFound.setVisibility(View.GONE);

                                        JSONArray custArray = response.getJSONArray("data");
                                        Customers cust;
                                        JSONObject jObj = null;
                                        listitems.clear();
                                        customersListItems.clear();
                                        customersNamesList.clear();
                                        mMap.clear();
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

                                            customersNamesList.add(jObj.getInt("id") + " " +jObj.getString("business_name"));

                                            if(mMap != null){
                                                LatLng latLng = new LatLng(jObj.getDouble("latitude"), jObj.getDouble("longitude"));
                                                addMarkerToMap(mMap, latLng, jObj.getString("name"), markerTypeCustomer);
                                                cust.setLatLng(latLng);

                                                //calculate distance form current location
                                                // Log.d("current lat ", curr_latLng.toString());
                                                // Log.d("cust lat ", latLng.toString());
                                                // distanceBetweenTwoLatLng(curr_latLng.latitude, curr_latLng.longitude, latLng.latitude, latLng.longitude);
                                            }

                                            listitems.add(cust);
                                            customersListItems.add(cust);

                                            Log.d("","cust added");
                                        }
                                        // addMarkerToMap(mMap, curr_latLng, "Currrent Location",markerTypeSalesMan );

                                        //show customer lists
                                        showCustomerList(customersListItems);

                                    }else{    //if success is false
                                        recyclerView.setVisibility(View.GONE);
                                        noCustomersFound.setVisibility(View.VISIBLE);
                                    }
                                }

                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                            super.onFailure(statusCode, headers, throwable, errorResponse);
                            // SettingsMain.hideDilog();
                            Log.d("Info", errorResponse.toString() + throwable);
                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                            super.onFailure(statusCode, headers, throwable, errorResponse);
                            Log.d("Info", errorResponse.toString() + throwable);
                            // SettingsMain.hideDilog();
                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                            super.onFailure(statusCode, headers, responseString, throwable);
                            Log.d("Info", responseString.toString() + throwable);
                            // SettingsMain.hideDilog();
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

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void showCustomerList(ArrayList<Customers> data){
        //show and set lists to adapter

        if(SettingsMain.isConnectingToInternet(getActivity())){
            itemCustomersAdapter = new ItemCustomersAdapter(getActivity(), data, Utils.ONLINE_VALUE);
        }else{
            itemCustomersAdapter = new ItemCustomersAdapter(getActivity(), data,Utils.OFFLINE_VALUE);
        }

        if (data.size() > 0 & recyclerView != null) {
            Log.d("customer list size " , ""+ data.size());
            recyclerView.setAdapter(itemCustomersAdapter);
        }

        itemCustomersAdapter.setOnItemClickListner(new CustomerItemClickListner() {
            @Override
            public void onItemClick(Customers customers, String clickOnType) {
                Log.d("clickOnType" , clickOnType);
                if(clickOnType.equals("direction")){
                    //for direction

                    /*if(mMap!=null){
                        if(routeMapLine != null){
                            routeMapLine.remove();   //remove previous polyline from map
                        }
                    }

                    ArrayList markerPoints= new ArrayList();
                    markerPoints.add(curr_latLng);
                    markerPoints.add(customers.getLatLng());

                    // Checks, whether start and end locations are captured
                    if (markerPoints.size() >= 2) {
                        LatLng origin = (LatLng) markerPoints.get(0);
                        LatLng dest = (LatLng) markerPoints.get(1);

                        // Getting URL to the Google Directions API
                        String url = getDirectionsUrl(origin, dest);
                        Log.d("getDirectionsUrl", url);

                        DownloadTask downloadTask = new DownloadTask();

                        // Start downloading json data from Google Directions API
                        downloadTask.execute(url);
                    }*/


                    try{

                        double latitude = customers.getLatLng().latitude;
                        double longitude = customers.getLatLng().longitude;


                        String label = customers.getBusinessName();
                        String uriBegin = "geo:" + latitude + "," + longitude;
                        String query = latitude + "," + longitude + "(" + label + ")";
                        String encodedQuery = Uri.encode(query);
                        String uriString = uriBegin + "?q=" + encodedQuery + "&z=16";
                        Uri uri = Uri.parse(uriString);
                        Intent mapIntent = new Intent(android.content.Intent.ACTION_VIEW, uri);
                        startActivity(mapIntent);

                    }catch (Exception e) {
                        e.printStackTrace();
                    }

                }else if(clickOnType.equals("takeOrder")){
                    //for orders
                    Log.d("clicked on " , customers.getName());
                    Intent intent = new Intent(getActivity(), PlaceOrdersActivity.class);
                    intent.putExtra(Utils.CUSTOMER_ID ,customers.getId());
                    intent.putExtra(Utils.INVOICE_KEY,Utils.CREATE_INVOICE_VALUE);    //call from create invoice
                    startActivity(intent);
                }
            }
        });


        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, customersNamesList);
        searchCustomers.setAdapter(adapter);
    }

    private void initiateMap() {

        try {
            if (mMap == null) {
                SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
                mapFragment.getMapAsync(this);   //call onMapReady
            }else{
                getCustomersData();   //get customers data after getting current location
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        mMap.setMyLocationEnabled(true);

        buildGoogleApiClient();

        mGoogleApiClient.connect();
        /*// Add a marker in Sydney, Australia, and move the camera.
        LatLng sydney = new LatLng(-34, 151);
        mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));*/

    }

    protected synchronized void buildGoogleApiClient() {
        // Toast.makeText(this, "buildGoogleApiClient", Toast.LENGTH_SHORT).show();
        mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
       // Toast.makeText(getActivity(), "onConnected", Toast.LENGTH_SHORT).show();

        if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Location mLastLocation = LocationServices.FusedLocationApi.getLastLocation(
                mGoogleApiClient);
        if (mLastLocation != null) {
            //place marker at current position
            //mGoogleMap.clear();
            curr_latLng = new LatLng(mLastLocation.getLatitude(), mLastLocation.getLongitude());
            addMarkerToMap(mMap, curr_latLng,"Current Location", markerTypeSalesMan);

            getCustomersData();   //get customers data after getting current location
        }

        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(0); //0 seconds
        mLocationRequest.setFastestInterval(0); //0 seconds
        mLocationRequest.setPriority(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY);
        //mLocationRequest.setSmallestDisplacement(0.1F); //1/10 meter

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

        if (currLocationMarker != null) {
            currLocationMarker.remove();
        }

        // Creating a LatLng object for the current location
        latLngOnLocationChanged = new LatLng(location.getLatitude(), location.getLongitude());

        //zoom to current position:
        CameraPosition cameraPosition = new CameraPosition.Builder()
                .target(latLngOnLocationChanged).zoom(15).build();
        curr_latLng = latLngOnLocationChanged;   //change current lat long
        mMap.animateCamera(CameraUpdateFactory
                .newCameraPosition(cameraPosition));

        //mMap.animateCamera(CameraUpdateFactory.zoomTo(15));
        mMap.getUiSettings().setZoomControlsEnabled(true);

        addMarkerToMap(mMap, latLngOnLocationChanged, "Currrent Location",markerTypeSalesMan );
        Log.d("locationchanged", "location changd");
        // Toast.makeText(context, "Location Changed", Toast.LENGTH_SHORT).show();
        Location targetLocation = new Location("");
        targetLocation.setLatitude(latLngOnLocationChanged.latitude);
        targetLocation.setLongitude(latLngOnLocationChanged.longitude);
        updateLocation(targetLocation);
    }

    //add marker to given latlong
    private void addMarkerToMap( GoogleMap googleMap, LatLng latLng, String title, String markerType) {

        MarkerOptions markerOptions = new MarkerOptions();
        markerOptions.position(latLng);
        markerOptions.title(title);

        Log.d("title", title);

        if(markerType.equals(markerTypeCustomer)){
            markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET));
            googleMap.addMarker(markerOptions);
        }else{
            markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            currLocationMarker = googleMap.addMarker(markerOptions);
        }
    }

    /*private void getAllData() {
        if (SettingsMain.isConnectingToInternet(getActivity())) {

            SettingsMain.showDilog(getActivity());

            UrlController.saleswise_get(getActivity(), settingsMain.getUserName(), settingsMain.getUserPassword(), UrlController.HOME, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            if (response.getBoolean("success")) {
                                Log.d("Info home object", response.toString());

                                getActivity().setTitle(response.getJSONObject("data").getString("page_title"));

                                menu.findItem(R.id.nav_home).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("home"));
                                menu.findItem(R.id.nav_profile).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("profile"));
                                menu.findItem(R.id.nav_my_orders).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("my_orders"));
                                menu.findItem(R.id.nav_record_activity).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("record_activity"));
                                menu.findItem(R.id.nav_my_routes).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("my_routes"));
                                menu.findItem(R.id.nav_about_company).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("about_company"));
                                menu.findItem(R.id.nav_about_lwsaleswise).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("about_saleswise"));
                                menu.findItem(R.id.nav_logout).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("logout"));

                            } else {
                                Toast.makeText(getActivity(), "" + response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFinish() {
                    super.onFinish();
                    SettingsMain.hideDilog();
                }

                @Override
                public void onCancel() {
                    super.onCancel();
                    SettingsMain.hideDilog();
                }
            });

        } else {
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
           // SettingsMain.hideDilog();
        }
    }*/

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
                        .setTitle("Locaton permission")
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
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_LOCATION: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    // permission was granted, yay! Do the
                    // location-related task you need to do.
                    if (ContextCompat.checkSelfPermission(getActivity(),
                            Manifest.permission.ACCESS_FINE_LOCATION)
                            == PackageManager.PERMISSION_GRANTED) {

                        //Request location updates:
                        // locationManager.requestLocationUpdates(provider, 400, 1, this);
                    }

                } else {

                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.

                }
                return;
            }

        }
    }



/*
    private void drawMarker(Location location) {
        if (mMap != null) {
            mMap.clear();
            LatLng gps = new LatLng(location.getLatitude(), location.getLongitude());
            mMap.addMarker(new MarkerOptions()
                    .position(gps)
                    .title("Current Position"));
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(gps, 12));
        }

    }
*/

    /*public static float distanceBetweenTwoLatLng(final LatLng latLng1, final LatLng latLng2) {
        double earthRadius = 6371000; //meters
        double dLat = Math.toRadians(latLng2.latitude - latLng1.latitude);
        double dLng = Math.toRadians(latLng2.longitude - latLng1.longitude)
                ;
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(latLng1.latitude)) * Math.cos(Math.toRadians(latLng2.longitude)) *
                        Math.sin(dLng/2) * Math.sin(dLng/2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        float dist = (float) (earthRadius * c);
        Log.d("distance Between" + latLng1.toString() + latLng2.toString(), "" + dist);
        return Math.round(dist);
    }*/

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

    //check gps is on or off
    public boolean checkGPSStatus(){
        boolean gpsStatus = false;
        try {
            locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            gpsStatus = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        }catch (Exception e){
            e.printStackTrace();
        }

        return gpsStatus;
    }


    //map route for two locations
    private class DownloadTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... url) {

            String data = "";

            try {
                data = downloadUrl(url[0]);
            } catch (Exception e) {
                Log.d("Background Task", e.toString());
            }
            return data;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            ParserTask parserTask = new ParserTask();

            parserTask.execute(result);

        }
    }

    /**
     * A class to parse the Google Places in JSON format
     */
    private class ParserTask extends AsyncTask<String, Integer, List<List<HashMap<String, String>>>> {

        // Parsing the data in non-ui thread
        @Override
        protected List<List<HashMap<String, String>>> doInBackground(String... jsonData) {

            JSONObject jObject;
            List<List<HashMap<String, String>>> routes = null;

            try {
                jObject = new JSONObject(jsonData[0]);
                DirectionsJSONParser parser = new DirectionsJSONParser();

                routes = parser.parse(jObject);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return routes;
        }

        @Override
        protected void onPostExecute(List<List<HashMap<String, String>>> result) {
            try{
                ArrayList points = null;
                PolylineOptions lineOptions = null;
                MarkerOptions markerOptions = new MarkerOptions();

                for (int i = 0; i < result.size(); i++) {
                    points = new ArrayList();
                    lineOptions = new PolylineOptions();

                    List<HashMap<String, String>> path = result.get(i);

                    for (int j = 0; j < path.size(); j++) {
                        HashMap<String, String> point = path.get(j);

                        double lat = Double.parseDouble(point.get("lat"));
                        double lng = Double.parseDouble(point.get("lng"));
                        LatLng position = new LatLng(lat, lng);

                        points.add(position);
                    }

                    lineOptions.addAll(points);
                    lineOptions.width(12);
                    lineOptions.color(Color.RED);
                    lineOptions.geodesic(true);

                }

                // Drawing polyline in the Google Map for the i-th route
                if(lineOptions != null){
                    routeMapLine = mMap.addPolyline(lineOptions);
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    private String getDirectionsUrl(LatLng origin, LatLng dest) {

        // Origin of route
        String str_origin = "origin=" + origin.latitude + "," + origin.longitude;

        // Destination of route
        String str_dest = "destination=" + dest.latitude + "," + dest.longitude;

        // Sensor enabled
        String sensor = "sensor=false";
        String mode = "mode=driving";
        // Building the parameters to the web service
        String parameters = str_origin + "&" + str_dest + "&" + sensor + "&" + mode;

        // Output format
        String output = "json";

        // Building the url to the web service
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters;


        return url;
    }

    /**
     * A method to download json data from url
     */
    private String downloadUrl(String strUrl) throws IOException {
        String data = "";
        InputStream iStream = null;
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(strUrl);

            urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.connect();

            iStream = urlConnection.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(iStream));

            StringBuffer sb = new StringBuffer();

            String line = "";
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            data = sb.toString();

            br.close();

        } catch (Exception e) {
            Log.d("Exception", e.toString());
        } finally {
            iStream.close();
            urlConnection.disconnect();
        }
        return data;
    }

    @Override
    public void onPause() {
        super.onPause();
        //LocationServices.FusedLocationApi.removeLocationUpdates(mGoogleApiClient, this);
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("on stop","in onstop of fragmentome");
        shouldRefreshFragment = true;
    }

    private void uploadOfflineOrdersToServer(List<OfflinePlaceOrder> offlinePlaceOrdersList){

        try{
            final android.app.AlertDialog alert = new android.app.AlertDialog.Builder(getActivity()).create();
            LayoutInflater lf = LayoutInflater.from(getActivity());
            View ordersView = lf.inflate(R.layout.alert_offline_orders_found, null);
            alert.setView(ordersView);
            alert.setCancelable(false);

            // Listview Adapter
            RecyclerView ordersList = ordersView.findViewById(R.id.ordersList);
            Button btnCancel = ordersView.findViewById(R.id.btnCancel);
            TextView txtHeading = ordersView.findViewById(R.id.txtHeading);

            ordersList.setHasFixedSize(true);
            final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            ordersList.setLayoutManager(MyLayoutManager);


            if(offlinePlaceOrdersList.size() != 0){
                offlinePlacedOrderAdapter  = new OfflinePlacedOrderAdapter(getActivity(), offlinePlaceOrdersList);
                ordersList.setAdapter(offlinePlacedOrderAdapter);

                offlinePlacedOrderAdapter.setOnItemClickListner(new OfflinePlaceOrderItemClickListner() {
                    @Override
                    public void onItemClick(OfflinePlaceOrder offlinePlaceOrder) {
                        // Toast.makeText(context, "clicked on " + offlinePlaceOrder.getCustId(), Toast.LENGTH_SHORT).show();
                        try{
                            Log.d("upload oder id ", "" + offlinePlaceOrder.getOrderId());

                            List<Products> ordersTransactionsProductsList = OfflineOrderTransactionsDAO.open(getActivity()).getOrdersTransactions(offlinePlaceOrder.getOrderId());

                            JSONArray productsArray = getProductArray(ordersTransactionsProductsList);

                            if (productsArray != null) {   // if not null
                                saveInvoiceDetails(productsArray, offlinePlaceOrder);
                            }

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });

            }else{
            }

            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alert.dismiss();
                }
            });

            alert.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //get jsonArray of products
    private JSONArray getProductArray(List<Products> ordersTransactionsProductsList) throws Exception{
        JSONArray jArray = null;
        jArray = new JSONArray();

        //products:  [
        // {"id":"6","qty":"1","product_discount":"10"},
        //{"id":"7","qty":"1","product_discount":""}]

        if(!ordersTransactionsProductsList.isEmpty()){
            JSONObject jObj;
            for(int i=0;i<ordersTransactionsProductsList.size();i++){
                jObj = new JSONObject();
                jObj.put("id", ordersTransactionsProductsList.get(i).getId());
                jObj.put("qty", ordersTransactionsProductsList.get(i).getNoOfProducts());
                jObj.put("product_discount", "");
                jObj.put("qty_unit", ordersTransactionsProductsList.get(i).getProdQtyUnit());
                jArray.put(jObj);
            }
        }
        Log.d("Products JSONArray", jArray.toString());
        return jArray;
    }


    private void saveInvoiceDetails(JSONArray prodJsnArray, final OfflinePlaceOrder offlinePlaceOrder) {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try{
                params.put("products", prodJsnArray);     //products array
                params.put("customer_id", offlinePlaceOrder.getCustId());   //customer id
                params.put("biller", offlinePlaceOrder.getSalesmanId());   // salesman id
                params.put("discount", "");   //overall discount
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

                //add callfromvalues
                params.put("callFrom", Utils.CREATE_INVOICE_VALUE);   //0 for create invoice

               /* String latitude= String.valueOf(latLngOnLocationChanged.latitude);
                String longitude= String.valueOf(latLngOnLocationChanged.longitude);

                Log.d("my lat",latitude);
                Log.d("my longi",longitude);*/


            }catch (Exception e){
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post(getActivity(), UrlController.PLACE_ORDER, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try{
                        if(response.toString().length() > 0){

                            if(response.getBoolean("success")){
                                Log.d("INFO PLACE_ORDER", response.toString());
                                JSONObject invoiceData = response.getJSONObject("data");
                                Log.d("InvoiceData", invoiceData.toString());

                                //delete transaction of offline orders
                                OfflineOrderTransactionsDAO.open(getActivity()).deleteOrdersTransaction(offlinePlaceOrder.getOrderId());

                                //delete order from sale table
                                OfflinePlaceOrderDAO.open(getActivity()).deleteOrders(offlinePlaceOrder.getOrderId());

                                //remove order from list
                                for(int i=0;i<offlinePlaceOrdersList.size();i++){
                                    if(offlinePlaceOrdersList.get(i).getOrderId() == offlinePlaceOrder.getOrderId()){
                                        offlinePlaceOrdersList.remove(i);
                                        Log.d("Object remove at " , "" + i);
                                        break;
                                    }
                                }

                                if(offlinePlacedOrderAdapter != null){
                                    offlinePlacedOrderAdapter.notifyDataSetChanged();
                                }


                                showPrintAlertDailog(invoiceData);
                            }else{
                                Toast.makeText(getActivity(), "", Toast.LENGTH_SHORT).show();
                            }

                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO PLACE_ORDER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO PLACE_ORDER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO PLACE_ORDER", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFinish() {
                    super.onFinish();
                }

                @Override
                public void onCancel() {
                    super.onCancel();
                }
            });

        }else{
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }

    //show printing invoice after sabing invoice deatils to server
    private void showPrintAlertDailog(final JSONObject invoiceData){

        try {

            //enable bluetooth
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (!mBluetoothAdapter.isEnabled()) {   // check bt is enabled or disabled     if no
                Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBluetooth, BT_REQUEST_CODE);
            }else{
                pairedDeviceList = getBTPairedDeviceList();
            }

            //sale details object
            JSONObject saleDetailsObj = invoiceData.getJSONObject("sale_details");
            Log.d("saleDetailsObj", saleDetailsObj.toString());

            //create product cart list
            JSONArray cartListArray = invoiceData.getJSONArray("Product");
            Log.d("cartList", cartListArray.toString());

            Products products = null;
            final ArrayList<Products> invoiceCartList = new ArrayList<>();

            for(int i=0; i<cartListArray.length();i++){
                JSONObject jObj = cartListArray.getJSONObject(i);  //get prod json object
                products = new Products();
                products.setProdName(jObj.getString("Product_name"));
                products.setNoOfProducts(jObj.getInt("Qty"));
                products.setProdQtyUnit(jObj.getString("qty_unit"));
                products.setPurchaseRate(Utils.round((float) jObj.getDouble("price"),2));
                products.setProdMRP(Utils.round((float) jObj.getDouble("mrp"),2));
                products.setTotal_amt(Utils.round((float) jObj.getDouble("total"),2));

                //igst rate and amount
                products.setIGSTTaxAmount(Utils.round((float) jObj.getDouble("igst_amt"),2));
                products.setIGSTTaxRate(Utils.round((float) jObj.getDouble("igst_rate"),2));
                //cgst rate and amount
                products.setCGSTTaxAmount(Utils.round((float) jObj.getDouble("cgst_amt"),2));
                products.setCGSTTaxRATE(Utils.round((float) jObj.getDouble("cgst_rate"),2));
                //sgst rate and amount
                products.setSGSTTaxRATE(Utils.round((float) jObj.getDouble("sgst_rate"),2));
                products.setSGSTTaxAmount(Utils.round((float) jObj.getDouble("sgst_amt"),2));
                //cess rate and getDouble
                products.setCESSTaxRate(Utils.round((float) jObj.getDouble("cess_rate"),2));
                products.setCESSTaxAmount(Utils.round((float) jObj.getDouble("cess_amt"),2));

                products.setTAXCode(jObj.getString("gst_code"));
                products.setNoOfProductsInCase(jObj.getInt("unit_size"));
                products.setNoOfProductsInDozen(jObj.getInt("unit_size"));
                products.setTaxMethod(jObj.getInt("tax_method"));

                invoiceCartList.add(products);
            }

            Log.d("invoiceCartList size", "" + invoiceCartList.size());

            //show invoice to salesman
            final Dialog alertDialog = new Dialog(getActivity());
            alertDialog.setCancelable(false);
            alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            alertDialog.setContentView(R.layout.layout_print_invoice);

            //initialize all ids
            TextView txtCustomerName = alertDialog.findViewById(R.id.txtCustomerName);   //customer name
            TextView txtDate = alertDialog.findViewById(R.id.txtDate);  // invoice po date
            TextView txtInvoiceNumber = alertDialog.findViewById(R.id.txtInvoiceNumber);   // inbvoice number
            ListView invoiceProductList = alertDialog.findViewById(R.id.invoiceProductList);   // cart product list
            TextView txtGrandTotal = alertDialog.findViewById(R.id.txtGrandTotal);   //grand total
            TextView txtTotalInWords = alertDialog.findViewById(R.id.txtTotalInWords);   //total in words
            Button btn_cancel = alertDialog.findViewById(R.id.btn_cancel); //cancel btn
            Button btn_PrintInvoice = alertDialog.findViewById(R.id.btn_PrintInvoice);   //print invoice to printer
            spinnerPairedBTDeviceList = alertDialog.findViewById(R.id.pairedBTDeviceList);

            //load spinner BT devcie list in spinner

            if(pairedDeviceList.isEmpty()){
                pairedDeviceList = getBTPairedDeviceList();
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, pairedDeviceList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            spinnerPairedBTDeviceList.setAdapter(dataAdapter);

            //is same state
            final boolean isSameState = invoiceData.getBoolean("isSameState");


            //invoice adapter
            InvoiceAdapter adapter = new InvoiceAdapter(getActivity(), R.layout.row_invoice, invoiceCartList, isSameState);
            invoiceProductList.setAdapter(adapter);

            //set data to views
            txtCustomerName.setText(invoiceData.getString("Customer"));
            txtDate.setText("" + invoiceData.getString("invoice_date"));
            // txtInvoiceNumber.setText("" + invoiceData.getString("invoice_number"));
            txtInvoiceNumber.setText("" + saleDetailsObj.getString("invoice_number"));

            //txtGrandTotal.setText("" + invoiceData.getString("subtotal"));
            txtGrandTotal.setText("" + Utils.round((float) invoiceData.getDouble("subtotal"),2));
            txtTotalInWords.setText(""+ Words.convertNumberToWords(Math.round(Float.parseFloat(invoiceData.getString("subtotal")))) + " Only");

            btn_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertDialog.dismiss();

                }
            });

            btn_PrintInvoice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(spinnerPairedBTDeviceList.getSelectedItemPosition() != 0){
                        Utils.findBT(printInvoiceInTwoInch(invoiceData, invoiceCartList, isSameState), getActivity(), spinnerPairedBTDeviceList.getSelectedItem().toString());
                    }else{
                        Toast.makeText(getActivity(), "Select Printer", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            alertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    dialog.dismiss();
                    //finish();
                }
            });

            alertDialog.show();

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public List<String> getBTPairedDeviceList() {
        List<String> pairedBTDeviceList = new ArrayList<>();
        pairedBTDeviceList.add("Select Printer");
        try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

            for (BluetoothDevice device : pairedDevices) {
                pairedBTDeviceList.add(device.getName());
            }
            Log.d("pairedDeviceList", pairedBTDeviceList.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pairedBTDeviceList;
    }


    private String printInvoiceInTwoInch(JSONObject invoiceData, ArrayList<Products> invoiceCartList, boolean isSameState) {
        StringBuffer invoiceInString = null;
        try {

            //printing invoice
            invoiceInString = new StringBuffer();

            //appendEmptyChars date and bill number
            invoiceInString.append("Name : " + invoiceData.getString("Customer"));
            invoiceInString.append("\n");
            invoiceInString.append("Invoice Number : " + invoiceData.getString("invoice_number"));
            invoiceInString.append("\n");

            invoiceInString.append("Date : " + invoiceData.getString("invoice_date"));
            invoiceInString.append("\n");

            //  invoiceInString.appendEmptyChars("Name : " + CartListFragment.txtcustname.getText().toString());
            // invoiceInString.appendEmptyChars("\n");

            invoiceInString.append("--------------------------------");
            invoiceInString.append("\n");
            invoiceInString.append(appendEmptyChars(8, "Prod", 1));
            invoiceInString.append(appendEmptyChars(4, "Qty", 0));
            invoiceInString.append(appendEmptyChars(6, "MRP", 0));
            invoiceInString.append(appendEmptyChars(7, "Rate", 0));
            invoiceInString.append(appendEmptyChars(7, "Amt", 0));
            invoiceInString.append("\n");
            invoiceInString.append("--------------------------------");
            invoiceInString.append("\n");


            for (int i = 0; i < invoiceCartList.size(); i++) {
                invoiceInString.append(appendEmptyChars(8, invoiceCartList.get(i).getProdName().toUpperCase(), 1));
                invoiceInString.append(appendEmptyChars(4, String.valueOf(invoiceCartList.get(i).getNoOfProducts()), 0));

                /*if(invoiceCartList.get(i).getProdQtyUnit().equals("unit")){
                    invoiceInString.append(appendEmptyChars(4, String.valueOf(invoiceCartList.get(i).getUnitSellPrice()), 0));
                }else if(invoiceCartList.get(i).getProdQtyUnit().equals("dozen")){
                    invoiceInString.append(appendEmptyChars(4, String.valueOf(invoiceCartList.get(i).getDozenSellPrice()), 0));
                }else if(invoiceCartList.get(i).getProdQtyUnit().equals("case")){
                    invoiceInString.append(appendEmptyChars(4, String.valueOf(invoiceCartList.get(i).getCaseSellPrice()), 0));
                }*/
                invoiceInString.append(appendEmptyChars(6, String.valueOf(invoiceCartList.get(i).getProdMRP()), 0));
                invoiceInString.append(appendEmptyChars(7, String.valueOf(invoiceCartList.get(i).getPurchaseRate()), 0));
                invoiceInString.append(appendEmptyChars(7, String.valueOf(invoiceCartList.get(i).getTotal_amt()), 0));
                invoiceInString.append("\n");

                //string buffer for gst entries
                StringBuffer strGSTTaxTypeAndValue = new StringBuffer();

                //items size in case and dozen
                if(invoiceCartList.get(i).getProdQtyUnit().equals("case")){   //for case
                    strGSTTaxTypeAndValue.append(appendEmptyChars(24, "  Products in case " + invoiceCartList.get(i).getNoOfProductsInCase(),1));
                    strGSTTaxTypeAndValue.append("\n");
                }else if(invoiceCartList.get(i).getProdQtyUnit().equals("dozen")){    //for dozem
                    strGSTTaxTypeAndValue.append(appendEmptyChars(24, "  Products in dozen " + invoiceCartList.get(i).getNoOfProductsInDozen(),1));
                    strGSTTaxTypeAndValue.append("\n");
                }

                String taxMethodName = "Incl.";
                if(invoiceCartList.get(i).getTaxMethod() == 0){   //inclusive tax method
                    taxMethodName = "Incl.";
                }else{    // for exclusive
                    taxMethodName = "Excl.";
                }

                if(isSameState){    //check for same state if true make cgst and sgst
                    strGSTTaxTypeAndValue.append(appendEmptyChars(23, " " + invoiceCartList.get(i).getTAXCode() + taxMethodName + "CGST @" + invoiceCartList.get(i).getCGSTTaxRATE() + "%",0));
                    strGSTTaxTypeAndValue.append(appendEmptyChars(7, "" + Utils.round((float) invoiceCartList.get(i).getCGSTTaxAmount(),2),0));
                    strGSTTaxTypeAndValue.append("\n");
                    strGSTTaxTypeAndValue.append(appendEmptyChars(23, " " + invoiceCartList.get(i).getTAXCode() + taxMethodName + "SGST @" + invoiceCartList.get(i).getSGSTTaxRATE() + "%",0));
                    strGSTTaxTypeAndValue.append(appendEmptyChars(7, "" + Utils.round((float) invoiceCartList.get(i).getSGSTTaxAmount(),2),0));
                    strGSTTaxTypeAndValue.append("\n");
                }else{   //make igst
                    strGSTTaxTypeAndValue.append(appendEmptyChars(23, " " + invoiceCartList.get(i).getTAXCode() + taxMethodName + "IGST @" + invoiceCartList.get(i).getIGSTTaxRate() + "%",0));
                    strGSTTaxTypeAndValue.append(appendEmptyChars(7, "" + Utils.round((float) invoiceCartList.get(i).getIGSTTaxAmount(),2),0));
                    strGSTTaxTypeAndValue.append("\n");
                }

                if(invoiceCartList.get(i).getCESSTaxRate() != 0){
                    strGSTTaxTypeAndValue.append(appendEmptyChars(23, "CESS @" + invoiceCartList.get(i).getCESSTaxRate() + "%",0));
                    strGSTTaxTypeAndValue.append(appendEmptyChars(7, "" + Utils.round((float) invoiceCartList.get(i).getCESSTaxAmount(),2),0));
                    strGSTTaxTypeAndValue.append("\n");
                }

                invoiceInString.append(strGSTTaxTypeAndValue);

            }

            invoiceInString.append("--------------------------------");
            invoiceInString.append("\n");

            invoiceInString.append(appendEmptyChars(24, "Total Amount ", 1) + "" + appendEmptyChars(8, invoiceData.getString("subtotal"), 0));
            invoiceInString.append("\n");

            invoiceInString.append("--------------------------------");
            invoiceInString.append("\n");

            invoiceInString.append("In Words : " + Words.convertNumberToWords(Math.round(Float.parseFloat(invoiceData.getString("subtotal")))));
            invoiceInString.append("\n");

            // MainActivity.findBT(invoiceInString.toString(), PlaceOrdersActivity.this, sp);

            //clearAllText();   // clear all list

        } catch (Exception e) {
            e.printStackTrace();
        }
        return invoiceInString.toString();
    }


    private StringBuffer appendEmptyChars(int maxLen, String s, int aligntype){

        StringBuffer str = new StringBuffer();

        if(s.toString().trim().length() > maxLen){
            str.append(s.substring(0,maxLen));
            System.out.println("return string in if case"+ str);

            return str;

        }else{
            //int actLen = s.toString().trim().length();
            /*int reqLen = maxLen - actLen;

            str.appendEmptyChars(s);

            */
            StringBuffer spaceStr = new StringBuffer();
            for(int i=0; i<maxLen;i++){
                spaceStr.append(" ");
                System.out.println("Space appended");
            }

            if(aligntype==0) {    // for left align
                str = new StringBuffer((spaceStr.toString() + s).substring(s.length()));
            }
            else{  //for right align
                str = new StringBuffer((s+spaceStr.toString()).substring(0,maxLen));
            }

            System.out.println("return string in else case"+ str);
            return str;
        }
    }

    //check for offline routes if avalabel upload to server
    private void checkForOfflineRoutes() {

        if(SettingsMain.isConnectingToInternet(getActivity())){

            if(!Utils.isRouteLocationServicesRunning(getActivity())){    //if service is not running
                //check for unsync gpx data from local to server
                //get list of unsynced data
                List<SalesmanRoutes> unsyncedSalesmanRoutesList = LocationDAO.open(getActivity()).getAllUnSyncedRoutes(settingsMain.getUserLogin(),"");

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
                                    Utils.storeLocationFile(getActivity(), newDistance,  salesmanRoutes.getRouteId(),
                                            settingsMain.getUserLogin(), salesmanRoutes.getRouteDate(),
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
                //check for routes are available offline

            }

        }
    }


    private void updateLocation(Location location) {

        if(SettingsMain.isConnectingToInternet(getContext())){
            //  SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(getContext());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("latitude", location.getLatitude());
                params.put("longitude", location.getLongitude());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());

                if(isForeground("com.logicowise.lwsaleswise")){
                    params.put("status", "1");
                    Log.d("package running", "package running in foreground");
                }else{
                    params.put("status", "1");
                    Log.d("package running", "package running in foreground");
                }

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getContext(), UrlController.UPDATE_LOCATION, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    // SettingsMain.hideDilog();
                    Log.d("Info UPDATE_LOCATION", response.toString());

                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                            }
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    // SettingsMain.hideDilog();
                    Log.d("Info", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", errorResponse.toString() + throwable);
                    // SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", responseString.toString() + throwable);
                    // SettingsMain.hideDilog();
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
            Log.d(TAG, "no internet connection");
            //SettingsMain.hideDilog();
        }
    }
    private static final String TAG = "AndroidLocationServices";
    public boolean isForeground(String myPackage) {
        ActivityManager manager = (ActivityManager) getContext(). getSystemService("activity");
        List<ActivityManager.RunningTaskInfo> runningTaskInfo = manager.getRunningTasks(1);
        ComponentName componentInfo = runningTaskInfo.get(0).topActivity;
        return componentInfo.getPackageName().equals(myPackage);
    }
}
