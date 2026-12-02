package com.logicowise.lwsaleswise.salesman_activities.add_customers;


import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.places.AutocompleteFilter;
import com.google.android.gms.location.places.Place;
import com.google.android.gms.location.places.PlaceBuffer;
import com.google.android.gms.location.places.Places;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.PlaceArrayAdapter;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.StateCodeDAO;
import com.logicowise.lwsaleswise.helper.WorkaroundMapFragment;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.StateCode;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cz.msebera.android.httpclient.Header;

import static com.google.android.gms.location.places.AutocompleteFilter.TYPE_FILTER_ADDRESS;

/**
 * A simple {@link Fragment} subclass.
 */
public class AddCustomersFragment extends Fragment implements OnMapReadyCallback
        , GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {


    public AddCustomersFragment() {
        // Required empty public constructor
    }

    View view;

    //layout elements
    EditText txtBusinessName, txtPersonName, txtGSTINNumber, txtFSSAINumber, txtEmailId, txtMobileNumber, txtAddress,
            txtCity, txtPostalCode, latET, longET;

    Spinner spinnerBits, spinnerState;

    Button btnAddCustomer;

    //google api client

    protected GoogleMap mMap;
    private GoogleApiClient mGoogleMapApiClient;
    private PlaceArrayAdapter mPlaceArrayAdapter;
    AutoCompleteTextView mAutocompleteTextView;

    TextView txtError;

    private LocationManager mLocationManager;

    //other elements
    SettingsMain settingsMain;

    ArrayList<Integer> tinNumberList = new ArrayList<>();
    ArrayList<String> stateNamesList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_add_customers, container, false);
        mLocationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

        getActivity().setTitle("Add Customer");

        initView();

        WorkaroundMapFragment mapFragment = (WorkaroundMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.setListener(new WorkaroundMapFragment.OnTouchListener() {
            @Override
            public void onTouch() {

                //   mScrollView.requestDisallowInterceptTouchEvent(true);
            }
        });

        mapFragment.getMapAsync(this);

        if (mGoogleMapApiClient == null) {
            mGoogleMapApiClient = new GoogleApiClient
                    .Builder(getActivity())
                    .addApi(Places.GEO_DATA_API)
                    .addApi(LocationServices.API)
                    .addApi(Places.PLACE_DETECTION_API)
                    .enableAutoManage(getActivity(), this)
                    .addConnectionCallbacks(this)
                    .build();
        }

        mAutocompleteTextView = view.findViewById(R.id
                .autoCompleteTextView);

        // editTextUserLat = view.findViewById(R.id.latET);
        // editTextuserLong = view.findViewById(R.id.longET);

        mAutocompleteTextView.setOnItemClickListener(mAutocompleteClickListener);
        AutocompleteFilter typeFilter = null;

        typeFilter = new AutocompleteFilter.Builder()
                .setTypeFilter(TYPE_FILTER_ADDRESS)
                .setCountry("IN")
                .build();
        // }
        mPlaceArrayAdapter = new PlaceArrayAdapter(getActivity(), android.R.layout.simple_list_item_1, typeFilter);
        mAutocompleteTextView.setAdapter(mPlaceArrayAdapter);
        //end


        btnAddCustomer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bapp_checkValidation();
            }
        });

        return view;
    }

    //check validations
    private void bapp_checkValidation() {

        // Get all edittext texts
        String getBusinessName = txtBusinessName.getText().toString();
        String getPersonName = txtPersonName.getText().toString();
        String getGstInNumber = txtGSTINNumber.getText().toString();
        String getFssaiNumber = txtFSSAINumber.getText().toString();
        String getEmailId = txtEmailId.getText().toString();
        String getMobileNumber = txtMobileNumber.getText().toString();
        String getAddress = txtAddress.getText().toString();
        String getCity = txtCity.getText().toString();
        String getPostalCode = txtPostalCode.getText().toString();
        String getLat = latET.getText().toString();
        String getLong = longET.getText().toString();

        int stateTinNumber = tinNumberList.get(spinnerState.getSelectedItemPosition());


        // Pattern match for email id
        Pattern p = Pattern.compile(Utils.regEx);
        Matcher m = p.matcher(getEmailId);

        // Pattern match for phone
        Pattern con = Pattern.compile(Utils.phoneEx);
        Matcher mat = con.matcher(getMobileNumber);

        // Check if all strings are null or not
        if (getBusinessName.equals("") || getBusinessName.length() == 0
              //  || getPersonName.equals("") || getPersonName.length() == 0
               // || getEmailId.equals("") || getEmailId.length() == 0
                || getMobileNumber.equals("") || getMobileNumber.length() == 0
              //  || getMobileNumber.equals("") || getMobileNumber.length() == 0
                || getAddress.equals("") || getAddress.length() == 0
                || getPostalCode.equals("") || getPostalCode.length() == 0
                || getLat.equals("") || getLat.length() == 0
                || getLong.equals("") || getLong.length() == 0
                )

        {
            Toast.makeText(getActivity(), "Please Fill all values", Toast.LENGTH_SHORT).show();

        }
        // Check if email id valid or not
       /* else if (!m.find())
            txtEmailId.setError("!");*/

            //check phone validation phoneEx
        else if (!mat.find())
            txtMobileNumber.setError("!");

        else {

            if(settingsMain.getTodaysBits() != null){
                txtError.setVisibility(View.GONE);

                Customers getCustomer = CustomersDAO.open(getActivity()).getCustomerByEmail(getEmailId);

                if(!txtEmailId.getText().toString().equals("")){
                if(getCustomer != null){
                    Toast.makeText(getActivity(), "Customer email alrady exists", Toast.LENGTH_SHORT).show();
                }else{

                        addCustomerOffline(getBusinessName, getPersonName, getGstInNumber, getFssaiNumber, getEmailId,
                                getMobileNumber, getAddress, getCity, stateTinNumber, getPostalCode, Double.parseDouble(getLat)
                                , Double.parseDouble(getLong), settingsMain.getTodaysBits().getBitId());

                }

                }else{
                    addCustomerOffline(getBusinessName, getPersonName, getGstInNumber, getFssaiNumber, getEmailId,
                            getMobileNumber, getAddress, getCity, stateTinNumber, getPostalCode, Double.parseDouble(getLat)
                            , Double.parseDouble(getLong), settingsMain.getTodaysBits().getBitId());
                }
            }else{
                txtError.setVisibility(View.VISIBLE);
            }

        }
    }

    private void addCustomerOffline(String getBusinessName, String getPersonName, String getGstInNumber, String getFssaiNumber,
                                    String getEmailId, String getMobileNumber, String getAddress, String getCity, int stateTinNumber,
                                    String getPostalCode, double lat, double lng, int bitId) {

        try{
            Customers cust = new Customers();

            cust.setName(getPersonName);
            cust.setBusinessName(getBusinessName);
            cust.setAddress(getAddress);
            cust.setEmail(getEmailId);
            cust.setPhone(getMobileNumber);
            cust.setId(CustomersDAO.open(getActivity()).getLastCustomerId() + 1 );   // get last id and store its id
            cust.setLongitude(lng);
            cust.setLatitude(lat);
            cust.setPostal_code(getPostalCode);
            cust.setCity(getCity);

            //extra fields
            cust.setGSTNo(getGstInNumber);
            cust.setFSSAINumber(getFssaiNumber);
            cust.setBitId(bitId);
            cust.setStateTinNo(stateTinNumber);
            cust.setCompanyId(Integer.parseInt(settingsMain.getSalesPersonCompnyId()));
            cust.setSalesmanId(settingsMain.getUserLogin());
            cust.setIsSynced(0);   //1 -> synced      //0 -> unsynced


            Log.d("","cust added");

            CustomersDAO.open(getActivity()).insertCustomer(cust);    //sav customer
            Toast.makeText(getActivity(), "Offline customer Added successfully", Toast.LENGTH_SHORT).show();

            /*if(SettingsMain.isConnectingToInternet(getActivity())){
                List<Customers> offlineUnsyncCustList = CustomersDAO.open(getActivity()).getAllUnSyncedCustomers(settingsMain.getSalesPersonCompnyId(), "");

                if(offlineUnsyncCustList.size() != 0){
                    Log.d("offlineUnsyncCustList", "" + offlineUnsyncCustList.size());
                    for(int i=0;i<offlineUnsyncCustList.size();i++){
                        Utils.addCustomerToServer(getActivity(), offlineUnsyncCustList.get(i));
                    }

                }else{
                    Log.d("offlineUnsyncCustList", "" + offlineUnsyncCustList.size());
                }

            }else{

            }*/

            if(SettingsMain.isConnectingToInternet(getActivity())){
                Utils.syncCustomers(getActivity(), Utils.ADD_CUSTOMER_FRAGMENT);
            }else{
                SettingsMain.reload(getActivity(), "AddCustomersFragment" );
            }
            clearText();

        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private AdapterView.OnItemClickListener mAutocompleteClickListener
            = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            final PlaceArrayAdapter.PlaceAutocomplete item = mPlaceArrayAdapter.getItem(position);
            String placeId = null;
            if (item != null) {
                placeId = String.valueOf(item.placeId);
            }
            if (item != null) {
                Log.i("sdfsdf", "Selected: " + item.description);
            }
            PendingResult<PlaceBuffer> placeResult = Places.GeoDataApi
                    .getPlaceById(mGoogleMapApiClient, placeId);
            placeResult.setResultCallback(mUpdatePlaceDetailsCallback);
        }
    };

    private ResultCallback<PlaceBuffer> mUpdatePlaceDetailsCallback
            = new ResultCallback<PlaceBuffer>() {
        @Override
        public void onResult(@NonNull PlaceBuffer places) {
            if (!places.getStatus().isSuccess()) {
                Log.e("addfadsfa", "Place query did not complete. Error: " +
                        places.getStatus().toString());
                return;
            }
            // Selecting the first object buffer.
            final Place place = places.get(0);

            if (mMap != null) {
                //mMap.addMarker(new MarkerOptions().position(place.getLatLng()).title(place.getName().toString()));
                drawMarker(place.getLatLng(), place.getName().toString());
                mMap.moveCamera(CameraUpdateFactory.newLatLng(place.getLatLng()));

                longET.setText(String.format("%s", place.getLatLng().longitude));
                latET.setText(String.format("%s", place.getLatLng().latitude));

            }
            //Log.e("addfadsfa", "Place query did not complete. Error: " +
            //   place.getLatLng().toString());

            //release the place object buffer
            places.release();
        }
    };

    private void drawMarker(LatLng location, String title) {
        if (mMap != null) {
            mMap.clear();
            LatLng gps = location;
            System.out.println("gps :: " + gps);
            mMap.addMarker(new MarkerOptions()
                    .position(gps)
                    .title("" + title));
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(gps, 12));
            CameraPosition cameraPosition = new CameraPosition.Builder()
                    .target(location).zoom(16).build();
            mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition),
                    2000, null);
        }

    }

    @Override
    public void onMapReady(GoogleMap Map) {
        mMap = Map;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }


        // mMap.addMarker(marker);
      //  CameraPosition cameraPosition = new CameraPosition.Builder()
              //  .target(new LatLng(18.520430299999, 73.867437)).zoom(16).build();
        //mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition),
                //2000, null);

        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                mMap.clear();
                mMap.addMarker(new MarkerOptions().position(latLng));
                mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));

                longET.setText(String.format("%s", latLng.longitude));
                latET.setText(String.format("%s", latLng.latitude));
            }
        });
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        Toast.makeText(getActivity(),
                "Google Places API connection failed with error code:" +
                        connectionResult.getErrorCode(),
                Toast.LENGTH_LONG).show();
    }


    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mPlaceArrayAdapter.setGoogleApiClient(mGoogleMapApiClient);

        if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Location mLastLocation = LocationServices.FusedLocationApi.getLastLocation(
                mGoogleMapApiClient);
        if (mLastLocation != null) {
            //place marker at current position
            //mGoogleMap.clear();
            LatLng latLng = new LatLng(mLastLocation.getLatitude(), mLastLocation.getLongitude());
            longET.setText(String.format("%s", latLng.longitude));
            latET.setText(String.format("%s", latLng.latitude));
            drawMarker(latLng, "Current Location");
        }
    }


    @Override
    public void onConnectionSuspended(int i) {
        mPlaceArrayAdapter.setGoogleApiClient(null);
    }

    @Override
    public void onStart() {

        super.onStart();
        if (this.mGoogleMapApiClient != null) {
            this.mGoogleMapApiClient.connect();
        }

    }

    @Override
    public void onStop() {
        super.onStop();
        if (this.mGoogleMapApiClient != null) {
            this.mGoogleMapApiClient.disconnect();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        mGoogleMapApiClient.stopAutoManage(getActivity());
        mGoogleMapApiClient.disconnect();
    }

    @Override
    public void onLocationChanged(Location location) {

        if (location != null) {
            Log.v("Location Changed", location.getLatitude() + " and " + location.getLongitude());
            mLocationManager.removeUpdates(this);
        }

        mMap.clear();
        // Creating a LatLng object for the current location
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());

        // Showing the current location in Google Map
        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));

        // Zoom in the Google Map
        mMap.animateCamera(CameraUpdateFactory.zoomTo(15));
        mMap.getUiSettings().setZoomControlsEnabled(true);

        System.out.println("Location Changed :: " + latLng);
        drawMarker(latLng, "Current Location");
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }


    private void initView() {

        settingsMain = new SettingsMain(getActivity());

        txtBusinessName = view.findViewById(R.id.txtBusinessName);
        txtPersonName = view.findViewById(R.id.txtPersonName);
        txtGSTINNumber = view.findViewById(R.id.txtGSTINNumber);
        txtFSSAINumber = view.findViewById(R.id.txtFSSAINumber);
        txtEmailId = view.findViewById(R.id.txtEmailId);
        txtMobileNumber = view.findViewById(R.id.txtMobileNumber);
        txtAddress = view.findViewById(R.id.txtAddress);
        txtCity = view.findViewById(R.id.txtCity);
        txtPostalCode = view.findViewById(R.id.txtPostalCode);
        latET = view.findViewById(R.id.latET);
        longET = view.findViewById(R.id.longET);

        btnAddCustomer = view.findViewById(R.id.btnAddCustomer);
        txtError = view.findViewById(R.id.txtError);

        makeFieldsMandatory();

        if(settingsMain.getTodaysBits() != null){
            txtError.setVisibility(View.GONE);
        }else{
            txtError.setVisibility(View.VISIBLE);
        }

        // spinnerBits = view.findViewById(R.id.spinnerBits);
        spinnerState = view.findViewById(R.id.spinnerState);

        loadStateCodeSpinner();

        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Location location = mLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if(location != null && location.getTime() > Calendar.getInstance().getTimeInMillis() - 2 * 60 * 1000) {
            // Do something with the recent location fix
            //  otherwise wait for the update below
        }
        else {
            mLocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, this);
        }

    }

    public void makeFieldsMandatory(){
        String businessName = "Business Name";
        String colored = "*";
        SpannableStringBuilder builderbusinessName = new SpannableStringBuilder();

        builderbusinessName.append(businessName);
        int start = builderbusinessName.length();
        builderbusinessName.append(colored);
        int end = builderbusinessName.length();

        builderbusinessName.setSpan(new ForegroundColorSpan(Color.RED), start, end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        txtBusinessName.setHint(builderbusinessName);


        String MobileNo = "Mobile Number";
        //String colored1 = "*";
        SpannableStringBuilder builderMobileNo = new SpannableStringBuilder();

        builderMobileNo.append(MobileNo);
        int startMob = builderMobileNo.length();
        builderMobileNo.append(colored);
        int endMob = builderMobileNo.length();

        builderMobileNo.setSpan(new ForegroundColorSpan(Color.RED), startMob, endMob,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        txtMobileNumber.setHint(builderMobileNo);


        String address = "Address";
        // String colored = "*";
        SpannableStringBuilder builderAddress = new SpannableStringBuilder();

        builderAddress.append(address);
        int startAddr = builderAddress.length();
        builderAddress.append(colored);
        int endAddr = builderAddress.length();

        builderAddress.setSpan(new ForegroundColorSpan(Color.RED), startAddr, endAddr,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        txtAddress.setHint(builderAddress);


        String postalcode = "Postal Code";
        // String colored = "*";
        SpannableStringBuilder builderPosalcode = new SpannableStringBuilder();

        builderPosalcode.append(postalcode);
        int startPostal = builderPosalcode.length();
        builderPosalcode.append(colored);
        int endPostal = builderPosalcode.length();

        builderPosalcode.setSpan(new ForegroundColorSpan(Color.RED), startPostal, endPostal,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        txtPostalCode.setHint(builderPosalcode);


        String latitude = "Latitude";
        // String colored = "*";
        SpannableStringBuilder builderLatitude = new SpannableStringBuilder();

        builderLatitude.append(latitude);
        int startLatitude = builderLatitude.length();
        builderLatitude.append(colored);
        int endLatitude = builderLatitude.length();

        builderLatitude.setSpan(new ForegroundColorSpan(Color.RED), startLatitude, endLatitude,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        latET.setHint(builderLatitude);

        String longitude = "Longitude";
        // String colored = "*";
        SpannableStringBuilder builderLongitude = new SpannableStringBuilder();

        builderLongitude.append(longitude);
        int startLongitude = builderLongitude.length();
        builderLongitude.append(colored);
        int endLongitude = builderLongitude.length();

        builderLongitude.setSpan(new ForegroundColorSpan(Color.RED), startLongitude, endLongitude,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        longET.setHint(builderLongitude);


    }

    //
    public void loadStateCodeSpinner(){
        List<StateCode> stateCodeList = StateCodeDAO.open(getActivity()).getAllStateCodes("");
        List<String> stateNames = new ArrayList<String>();

        for (StateCode stateObj : stateCodeList) {
            stateNames.add(stateObj.getStateName() + "(" + stateObj.getTinNumber() + ")") ;
            tinNumberList.add(stateObj.getTinNumber());
            stateNamesList.add(stateObj.getStateName());
        }

        // Creating adapter for payBySpinner
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, stateNames);
        // Drop down layout style - list view with radio button
        dataAdapter.setDropDownViewResource(R.layout.checkedtextview);

        // attaching data adapter to payBySpinner
        spinnerState.setAdapter(dataAdapter);
    }

    public void clearText(){
        try{
            txtBusinessName.setText("");
            txtPersonName.setText("");
            txtGSTINNumber.setText("");
            txtFSSAINumber.setText("");
            txtEmailId.setText("");
            txtMobileNumber.setText("");
            txtAddress.setText("");
            txtCity.setText("");
            txtPostalCode.setText("");

            spinnerState.setSelection(0);

            WorkaroundMapFragment mapFragment = (WorkaroundMapFragment) getChildFragmentManager()
                    .findFragmentById(R.id.map);

            mapFragment.getMapAsync(this);

        }catch (Exception e){
            e.printStackTrace();
        }
    }





}
