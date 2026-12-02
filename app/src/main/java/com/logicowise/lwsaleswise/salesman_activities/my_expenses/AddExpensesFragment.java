package com.logicowise.lwsaleswise.salesman_activities.my_expenses;


import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.home.HomeActivity;
import com.logicowise.lwsaleswise.pojo.ExpenseCategory;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

import static android.app.Activity.RESULT_OK;

/**
 * A simple {@link Fragment} subclass.
 */
public class AddExpensesFragment extends Fragment implements LocationListener {

    public AddExpensesFragment() {
        // Required empty public constructor
    }

    View view;
    SettingsMain settingsMain;
    EditText txtExpensedAmount, txtNote;
    Button btnAddAttachmnt, btnAddExpenses;
    TextView txtAttchedFilePath;

    private String userChoosenTask;

    //select image
    File file = null;
  //  Uri uri;
  //  Intent CamIntent, GalIntent, CropIntent;
    public static final int RequestPermissionCode = 1;
    LatLng currLatLng = null;

    boolean isGPSEnabled = false;
    boolean isNetworkEnabled = false;
    boolean canGetLocation = false;

    Location location;
    double latitude, longitude;

    LocationManager locationManager;
    Spinner spinnerExpenseCategories;

    ArrayList<Integer> actualCatIdList = new ArrayList<>();
    TextView txtCurrDate;

    final int MY_PERMISSIONS_REQUEST = 0;

    private int GALLERY = 1, CAMERA = 2;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_add_expenses, container, false);
        getActivity().setTitle("Expenses");

        //check for permission
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.CAMERA},
                    MY_PERMISSIONS_REQUEST);
        }


        initView();

        //setelect attchamnet
        btnAddAttachmnt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPictureDialog();
            }
        });

        btnAddExpenses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Log.d("cats position", "" + spinnerExpenseCategories.getSelectedItemPosition());

                if (!txtExpensedAmount.getText().toString().equals("") && spinnerExpenseCategories.getSelectedItemPosition() != 0 &&
                        spinnerExpenseCategories.getSelectedItemPosition() != -1) {
                    addExpensesDetails();
                } else {
                    Toast.makeText(getActivity(), "Please Fill All Values", Toast.LENGTH_SHORT).show();
                }

            }
        });

        return view;
    }

    //initiate all ids
    private void initView() {

        settingsMain = new SettingsMain(getActivity());

        txtExpensedAmount = view.findViewById(R.id.txtExpensedAmount);
        txtNote = view.findViewById(R.id.txtNote);
        btnAddAttachmnt = view.findViewById(R.id.btnAddAttachmnt);
        txtAttchedFilePath = view.findViewById(R.id.txtAttchedFilePath);
        btnAddExpenses = view.findViewById(R.id.btnAddExpenses);
        spinnerExpenseCategories = view.findViewById(R.id.spinnerExpenseCategories);

        txtCurrDate = view.findViewById(R.id.txtCurrDate);
        txtCurrDate.setText("" + Utils.getDate("dd-MM-yyyy"));
        
        getExpenseCategories();

    }

    //select image
    private void showPictureDialog(){
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(getActivity());
        pictureDialog.setTitle("Select Action");
        String[] pictureDialogItems = {
                "Select photo from gallery",
                "Capture photo from camera" };
        pictureDialog.setItems(pictureDialogItems,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0:
                                choosePhotoFromGallary();
                                break;
                            case 1:
                                takePhotoFromCamera();
                                break;
                        }
                    }
                });
        pictureDialog.show();
    }


    public void choosePhotoFromGallary() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

        startActivityForResult(galleryIntent, GALLERY);
    }

    private void takePhotoFromCamera() {
        Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, CAMERA);
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);
        /*if (resultCode == this.RESULT_CANCELED) {
            return;
        }*/

        try{

            if (requestCode == GALLERY) {
                if (data != null) {
                    Uri contentURI = data.getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), contentURI);

                        Uri tempUri = SettingsMain.getImageUri(getActivity(), bitmap);

                        file = new File(SettingsMain.getRealPathFromURI(getActivity(), tempUri));

                        Log.d("file name ", file.getName());
                        Log.d("file path ", file.getAbsolutePath());

                        //uploadImage(file);
                        txtAttchedFilePath.setText("" + file.getName());

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(getActivity(), "Failed!", Toast.LENGTH_SHORT).show();
                    }
                }

            } else if (requestCode == CAMERA) {
                Bitmap thumbnail = (Bitmap) data.getExtras().get("data");

                Uri tempUri = SettingsMain.getImageUri(getActivity(), thumbnail);
                Log.d("tempUri", tempUri.toString());

                file = new File(SettingsMain.getRealPathFromURI(getActivity(), tempUri));

                Log.d("file name ", file.getName());
                Log.d("file path ", file.getAbsolutePath());

                //uploadImage(file);
                txtAttchedFilePath.setText("" + file.getName());

                Toast.makeText(getActivity(), "Image Saved!", Toast.LENGTH_SHORT).show();
            }

        }catch (Exception e){
            e.printStackTrace();
        }

    }


    //get expense categories and load in spinner
    private void getExpenseCategories() {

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

            UrlController.saleswise_post(getActivity(), UrlController.GET_EXPENSE_CATEGORIES, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if(response.toString().length() > 0){
                        try{

                            if(response.getBoolean("success")){

                                if(response.getBoolean("isCategoryFound")){
                                    Log.d("Info category array", response.getJSONObject("data").getJSONArray("categories").toString());
                                    JSONArray catsArray = response.getJSONObject("data").getJSONArray("categories");
                                    loadCategorySpinner(catsArray);  //load all categories in spinner
                                }else{

                                }

                              //  showList(getActivity());
                            }

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info GET_PRODUCTS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info GET_PRODUCTS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info GET_PRODUCTS", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        }else{
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }

    private void loadCategorySpinner(JSONArray catsArray) {


        try {
            final List<ExpenseCategory> categoriesList = new ArrayList<>();
            Log.d("catsArray", catsArray.toString());

            final List<String> lables = new ArrayList<String>();

            lables.add("Select Category");
            actualCatIdList.add(0);

            ExpenseCategory expenseCategory;
            for (int i = 0; i < catsArray.length(); i++) {
                JSONObject catObj = catsArray.getJSONObject(i);
                expenseCategory = new ExpenseCategory();
                expenseCategory.setId(catObj.getInt("id"));
                expenseCategory.setName(catObj.getString("name"));
                expenseCategory.setCode(catObj.getString("code"));

                categoriesList.add(expenseCategory);

                lables.add(catObj.getString("name"));
                actualCatIdList.add(catObj.getInt("id"));

            }

            // Creating adapter for cat spinner
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, lables);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            spinnerExpenseCategories.setAdapter(dataAdapter);

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case SettingsMain.MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                }
                break;
            case MY_PERMISSIONS_REQUEST:
                Log.d("permission", "permission request");
                break;
        }
    }

    private void addExpensesDetails() {

        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());
                Log.d("txtExpensedAmount", txtExpensedAmount.getText().toString());
                params.put("amount", txtExpensedAmount.getText().toString());
                params.put("note", txtNote.getText().toString());

                Location getCurrLocation = getLocation();
                if(getCurrLocation != null){
                    params.put("lat", getCurrLocation.getLatitude());
                    params.put("lng", getCurrLocation.getLongitude());
                }else{
                    params.put("lat", "");
                    params.put("lng", "");
                }

                Log.d("absolutePath", "" + file);

                if (file != null) {
                    params.put("file", file);
                    params.put("is_file_attached", 1);
                }else{
                    params.put("is_file_attached", 0);
                }

                if(spinnerExpenseCategories.getSelectedItemPosition() != 0){
                    params.put("category", actualCatIdList.get(spinnerExpenseCategories.getSelectedItemPosition()));
                }else{
                    params.put("category", "");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post_images(getActivity(), UrlController.ADD_DAILY_EXPENSES, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try {
                        if (response.toString().length() > 0) {

                            if (response.getBoolean("success")) {
                                Log.d("INFO ADD_DAILY_EXPENSES", response.toString());
                                Toast.makeText(getActivity(), "SuccessFully Stored", Toast.LENGTH_SHORT).show();

                                file = null;
                                spinnerExpenseCategories.setSelection(0);
                                txtNote.setText("");
                                txtAttchedFilePath.setText("");
                                txtExpensedAmount.setText("");

                                SettingsMain.reload(getActivity(), "AddExpensesFragment");

                            } else {
                                Toast.makeText(getActivity(), "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_DAILY_EXPENSES", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_DAILY_EXPENSES", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO ADD_DAILY_EXPENSES", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        } else {
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }


    private Location getLocation() {
        // TODO Auto-generated method stub
        try {
            locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

            isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

            isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);


            if (!isGPSEnabled && !isNetworkEnabled) {

            } else {
                this.canGetLocation = true;

                if (isNetworkEnabled) {

                    if (ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    }

                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 60000, 3, this);

                    if (locationManager != null){
                        location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                        if (location != null){
                            latitude = location.getLatitude();
                            longitude = location.getLongitude();
                        }
                    }
                }

                if (isGPSEnabled){
                    if (location == null){
                        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 60000, 3, this);
                        if (locationManager != null){
                            location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                            if (location != null){
                                latitude = location.getLatitude();
                                longitude = location.getLongitude();
                            }
                        }
                    }
                } else {
                   // showAlertDialog();
                }
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return location;
    }

    @Override
    public void onLocationChanged(Location location) {
        // TODO Auto-generated method stub
        if (location != null){
            this.location = location;
        }
    }

    @Override
    public void onProviderDisabled(String provider) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onProviderEnabled(String provider) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        // TODO Auto-generated method stub

    }

}
