package com.logicowise.lwsaleswise.utills;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Environment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.GPXio.GpxExporter;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.InvoiceAdapter;
import com.logicowise.lwsaleswise.adapter.OfflinePlacedOrderAdapter;
import com.logicowise.lwsaleswise.adapter.ProductsCartAdapter;
import com.logicowise.lwsaleswise.app.AppConfig;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.DatabaseHandler;
import com.logicowise.lwsaleswise.dbmodel.LocationDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflineOrderTransactionsDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflinePlaceOrderDAO;
import com.logicowise.lwsaleswise.dbmodel.PaymentDAO;
import com.logicowise.lwsaleswise.helper.OfflinePlaceOrderItemClickListner;
import com.logicowise.lwsaleswise.home.FragmentHome;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.RecordActivityFragment;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.opencsv.CSVWriter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import cz.msebera.android.httpclient.Header;

import static android.content.Context.ACTIVITY_SERVICE;

/**
 * Created by logicowise on 5/24/18.
 */

public class Utils {


    //Email Validation pattern
    public static final String regEx = "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,4}\\b";
    //phone validation pattern
    public static final String phoneEx = "[1-9][0-9]{9}";

    public static String CUSTOMER_ID = "cust_id";
    public static int ADD_CUSTOMER_FRAGMENT = 0;
    public static int HOME_FRAGMENT = 1;


    //bluetooth eleemts
    //bluetooth elemets
    static BluetoothAdapter mBluetoothAdapter;
    static BluetoothDevice mmDevice;
    static BluetoothSocket mmSocket;
    // needed for communication to bluetooth device / network
    static OutputStream mmOutputStream;
    static InputStream mmInputStream;
    public static String INVOICE_KEY = "invoice_call_from";
    public static int EDIT_INVOICE_VALUE = 1;
    public static int CREATE_INVOICE_VALUE = 0;

    public static String SALESMAN_ROUTE_KEY = "salesman_route_call_from";
    public static int ADMIN_VALUE = 1;
    public static int SALESMAN_VALUE = 0;


    public static int OFFLINE_VALUE = 00;
    public static int ONLINE_VALUE = 11;



    public  static String getDate(String dtFormat)
    {
        //Create time stamp
        Date dateobj = new Date() ;
        String setDate;

        setDate = new SimpleDateFormat(dtFormat).format(dateobj);
        Log.d("current date",setDate);
        return setDate;
    }

    public static void showCartProductList(Context context, List<Products> data, ListView listview){

        try {
            ProductsCartAdapter prodCartAdapter = new ProductsCartAdapter(context, R.layout.row_cart_invoice, data);
            listview.setAdapter(prodCartAdapter);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public static float round(float value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (float) tmp / factor;
    }

    public static void findBT(String stringBuffer, Activity activity, String deviceName) {

        try {

            SettingsMain.showDilog(activity);

            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (mBluetoothAdapter == null) {    // check bt is available or not
                Toast.makeText(activity, "No bluetooth adapter available", Toast.LENGTH_SHORT).show();
            }else {
                /*if (!mBluetoothAdapter.isEnabled()) {   // check bt is enabled or disabled     if no
                    Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                    activity.startActivityForResult(enableBluetooth, 0);
                } else {   // if enabled*/


                    Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

                    if (pairedDevices.size() > 0) {

                        System.out.println("pairedDevices.size()" + pairedDevices.size());
                        for (BluetoothDevice device : pairedDevices) {

                            //   progressDialog.show();
                            if (deviceName.equals(device.getName())) {
                                try {
                                    System.out.println("" + device.getName());
                                    mmDevice = device;
                                    System.out.println("1st bt device :: " + mmDevice.getName());
                                    openBT(mmDevice);
                                    SettingsMain settingsMain = new SettingsMain(activity);  //get company details
                                    String header = settingsMain.getCompanyName() ; //company address
                                    header += settingsMain.getCompanyAddress();
                                    String msg = "";

                                    msg += header;   //merger
                                    msg += "\n";
                                    msg += ("--------------------------------");
                                    msg += "\n";
                                    msg += stringBuffer;
                                    System.out.println("Input invoice::: " + msg);

                                    msg += ("--------------------------------");
                                    msg += "\n";

                                    msg+= "SalesPerson: " + settingsMain.getUserName() + " \n" ;
                                    msg+= "SalesPerson Contact: " + settingsMain.getUserphone() + " \n" ;

                                    // msg += " " + device.getName() + " \n";
                                    msg += "\n";
                                    msg += "\n";
                                    msg += "\n";
                                    msg += "\n";

                                    byte[] format = { 27, 33, 0 };
                                    byte[] arrayOfByte1 = { 27, 33, 0 };

                                    //  format[2] = ((byte)(0x8 | arrayOfByte1[2]));

                                    mmOutputStream.write(format);

                                    mmOutputStream.write(msg.getBytes());

                                    byte[] cmdToCutPaper = new byte[]{(byte)27, (byte)105};
                                    mmOutputStream.write(cmdToCutPaper);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                TimeUnit.SECONDS.sleep(3);     // sleep for 3 seconds
                                mmSocket.close();
                                mmOutputStream.close();
                                mmInputStream.close();
                                //  sendData();
                                //  break;
                            }
                        }
                    }

                     SettingsMain.hideDilog();
                //}
            }
        }catch (Exception e){
            e.printStackTrace();
            SettingsMain.hideDilog();
        }
    }

    // tries to open a connection to the bluetooth printer device
    static void openBT(BluetoothDevice mDevice) throws Exception {
        try {
            // Standard SerialPortService ID
            UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
            mmSocket = mDevice.createRfcommSocketToServiceRecord(uuid);
            mmSocket.connect();
            mmOutputStream = mmSocket.getOutputStream();
            mmInputStream = mmSocket.getInputStream();

            //beginListenForData();
            //mmSocket.close();

        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public static String getDateInFormat(String date, String oldFormat, String newFormat){

        // final String OLD_FORMAT = "dd-MM-yyyy HH:mm:ss";
        // final String NEW_FORMAT = "yyyy-MM-dd HH:mm:ss";

        final String OLD_FORMAT = oldFormat;
        final String NEW_FORMAT = newFormat;

        String oldDateString = date;
        String newDateString;

        SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT);
        Date d = null;
        try {
            d = sdf.parse(oldDateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        sdf.applyPattern(NEW_FORMAT);
        newDateString = sdf.format(d);

        return newDateString;
    }


    public static void showOfflineCartProductList(Context context, List<Products> data, ListView listview){

        try {
            ProductsCartAdapter prodCartAdapter = new ProductsCartAdapter(context, R.layout.row_cart_invoice, data);
            listview.setAdapter(prodCartAdapter);
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    //check RouteLocationServices service is running or nor
    public static boolean isRouteLocationServicesRunning(Activity activity) {
        try {
            ActivityManager manager = (ActivityManager) activity.getSystemService(ACTIVITY_SERVICE);
            for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
                // Log.d("service name : ", service.service.getClassName());
                if ("com.logicowise.lwsaleswise.salesman_activities.record_activity.RouteLocationServices".equals(service.service.getClassName())) {
                    Log.d("HomeActivity", "Service running");
                    return true;
                }
            }
            Log.d("HomeActivity", "Service sleeps");
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }


    //get gpx file objkect
    public static File getGpxFile(ArrayList<Location> locations){
        File exportedFile = null;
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


        return exportedFile;
    }

    //convert input Stream to string buffer
    public static String convertStreamToString(File file) throws Exception {

        FileInputStream fin = new FileInputStream(file);

        BufferedReader reader = new BufferedReader(new InputStreamReader(fin));
        StringBuilder sb = new StringBuilder();
        String line = null;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }



    //web service to save the gpx file to server
    public static void storeLocationFile(final Activity activity, double distance, final int offlineRouteID , final String saleman_id, final String endDate, final String startDate, final String fileText, Location startLatLng, Location lastLatLng) {

        final SettingsMain settingsMain = new SettingsMain(activity);

        if (SettingsMain.isConnectingToInternet(activity)) {   //check for internet connectivity

            SettingsMain.showDilog(activity);
            RequestParams params = new RequestParams();
            try{

                params.put("salesman_id", String.valueOf(saleman_id));    //salesman_id
                params.put("route_date", String.valueOf(endDate));             //date of file generated
                params.put("route_info", fileText);           //gpx file content
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());

                params.put("offlineRouteId", offlineRouteID);    //to updte synced status offline

                params.put("start_time", startDate);

                //store string address
                String strLastAddress = "";
                String strStartAddress = "";

                if(startLatLng != null){
                    LatLng strLatLng = new LatLng(startLatLng.getLatitude(), startLatLng.getLongitude());
                    strStartAddress = getLocationName(activity, strLatLng);
                }

                if(lastLatLng != null){
                    LatLng lstLatLng = new LatLng(lastLatLng.getLatitude(), lastLatLng.getLongitude());
                    strLastAddress = getLocationName(activity, lstLatLng);
                }

                params.put("start_address", strStartAddress);
                params.put("end_address", strLastAddress);
                params.put("distance", Utils.round((float) distance,2));

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(activity, UrlController.STORE_ROUTE, params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    SettingsMain.hideDilog();
                    Log.d("response in JSONObject ", response.toString());
                    if (response.length() > 0) {

                        try {
                            Log.d("response in object ", response.toString());

                            if (response.getBoolean("success")) {

                                //updated as synced route offline   //1 -> synced      //0 -> unsynced
                                LocationDAO.open(activity).updateSyncRouteStatus(offlineRouteID, 1, settingsMain.getUserLogin());
                                SettingsMain.hideDilog();
                                //LocationDAO.open(getActivity()).deleteAllData();
                                /*locations.clear();   //clear all location entries\
                                if (mMap!= null){
                                    mMap.clear();
                                }*/
                                Toast.makeText(activity, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                                RecordActivityFragment.recordRoute.setEnabled(true);

                            }else{
                                Toast.makeText(activity, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                                RecordActivityFragment.recordRoute.setEnabled(true);
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                            RecordActivityFragment.recordRoute.setEnabled(true);
                        }
                    }
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("info on Login Failure", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                    RecordActivityFragment.recordRoute.setEnabled(true);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                    RecordActivityFragment.recordRoute.setEnabled(true);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("info", "" + responseString + throwable);
                    SettingsMain.hideDilog();
                    RecordActivityFragment.recordRoute.setEnabled(true);
                }

            });

        }else{
            Toast.makeText(activity, activity.getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }
    }


    //get address from latlng
    public static String getLocationName(Activity activity, LatLng latLng)
    {
        String address = "";
        try{

            Geocoder geocoder;
            List<Address> addresses;
            geocoder = new Geocoder(activity, Locale.getDefault());

            addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5

            address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            String city = addresses.get(0).getLocality();
            String state = addresses.get(0).getAdminArea();
            String country = addresses.get(0).getCountryName();
            String postalCode = addresses.get(0).getPostalCode();
            String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL
            Log.d("address :: " , address);

        }catch (Exception e){
            e.printStackTrace();
        }
        return address;
    }


    //show sale upload dialog
    public static void uploadOfflineOrdersToServer(final Activity activity, final List<OfflinePlaceOrder> offlinePlaceOrdersList, final int callFrom){

        try{
            final android.app.AlertDialog alert = new android.app.AlertDialog.Builder(activity).create();
            LayoutInflater lf = LayoutInflater.from(activity);
            View ordersView = lf.inflate(R.layout.alert_offline_orders_found, null);
            alert.setView(ordersView);
            alert.setCancelable(false);

            // Listview Adapter
            RecyclerView ordersList = ordersView.findViewById(R.id.ordersList);
            Button btnCancel = ordersView.findViewById(R.id.btnCancel);
            TextView txtHeading = ordersView.findViewById(R.id.txtHeading);

            ordersList.setHasFixedSize(true);
            final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(activity);
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            ordersList.setLayoutManager(MyLayoutManager);


            if(offlinePlaceOrdersList.size() != 0){
                final OfflinePlacedOrderAdapter offlinePlacedOrderAdapter  = new OfflinePlacedOrderAdapter(activity, offlinePlaceOrdersList);
                ordersList.setAdapter(offlinePlacedOrderAdapter);

                offlinePlacedOrderAdapter.setOnItemClickListner(new OfflinePlaceOrderItemClickListner() {
                    @Override
                    public void onItemClick(OfflinePlaceOrder offlinePlaceOrder) {
                        // Toast.makeText(context, "clicked on " + offlinePlaceOrder.getCustId(), Toast.LENGTH_SHORT).show();
                        try{
                            Log.d("customer id in adapter", "" + offlinePlaceOrder.getCustId());
                            Customers getCustomerOfflineDetails = CustomersDAO.open(activity).getCustomerById(offlinePlaceOrder.getCustId());

                            Log.d("offline cust name", getCustomerOfflineDetails.getBusinessName());
                            Log.d("offline cust id", "" + getCustomerOfflineDetails.getOfflineID());

                            if(getCustomerOfflineDetails.getIsSynced() != 0){   //1 -> synced      //0 -> unsynced
                                Log.d("upload oder id ", "" + offlinePlaceOrder.getOrderId());

                                List<Products> ordersTransactionsProductsList = OfflineOrderTransactionsDAO.open(activity).getOrdersTransactions(offlinePlaceOrder.getOrderId());

                                JSONArray productsArray = getProductArray(ordersTransactionsProductsList);

                                if (productsArray != null) {   // if not null
                                    saveInvoiceDetails(activity, productsArray, offlinePlaceOrder, callFrom, offlinePlacedOrderAdapter,
                                            offlinePlaceOrdersList, alert);
                                }
                            }else{
                                Toast.makeText(activity, "Please upload Customer First", Toast.LENGTH_SHORT).show();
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

                    Log.d("activity.getClass()", activity.getClass().getName().toString());
                    Log.d("PlaceOrdersActivity", PlaceOrdersActivity.class.getName().toString());
                    if(activity.getClass().getName().toString().equals(PlaceOrdersActivity.class.getName().toString())){
                        alert.dismiss();
                        activity.finish();
                    }else{
                        alert.dismiss();
                    }

                }
            });

            alert.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //get jsonArray of products
    public static JSONArray getProductArray(List<Products> ordersTransactionsProductsList) throws Exception{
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




    public static void saveInvoiceDetails(final Activity activity, JSONArray prodJsnArray, final OfflinePlaceOrder offlinePlaceOrder,
                                          int callFrom, final OfflinePlacedOrderAdapter offlinePlacedOrderAdapter,
                                          final List<OfflinePlaceOrder> offlinePlaceOrdersList,
                                          final AlertDialog alert) {

        SettingsMain settingsMain = new SettingsMain(activity);

        if(SettingsMain.isConnectingToInternet(activity)){
            SettingsMain.showDilog(activity);
            RequestParams params = new RequestParams();
            try{
                params.put("products", prodJsnArray);     //products array
                params.put("customer_id", offlinePlaceOrder.getCustId());   //customer id
                params.put("biller", offlinePlaceOrder.getSalesmanId());   // salesman id
                params.put("discount", "");   //overall discount
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("latitude",offlinePlaceOrder.getLatitude());
                params.put("longitude",offlinePlaceOrder.getLongitude());

                Log.d("latiIN", String.valueOf(offlinePlaceOrder.getLatitude()));
                Log.d("longiIN", String.valueOf(offlinePlaceOrder.getLongitude()));

                //add callfromvalues
               /// params.put("callFrom", callFrom);   //0 for create invoice    //edit or create

                //add callfromvalues
                if(callFrom == Utils.CREATE_INVOICE_VALUE){
                    params.put("callFrom", Utils.CREATE_INVOICE_VALUE);   //0 for create invoice   //1 for edit invoice
                }

            }catch (Exception e){
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post(activity, UrlController.PLACE_ORDER, params, new JsonHttpResponseHandler(){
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
                                OfflineOrderTransactionsDAO.open(activity).deleteOrdersTransaction(offlinePlaceOrder.getOrderId());

                                //delete order from sale table
                                OfflinePlaceOrderDAO.open(activity).deleteOrders(offlinePlaceOrder.getOrderId());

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


                                showPrintAlertDailog(activity, invoiceData, offlinePlaceOrdersList, alert);
                            }else{
                                Toast.makeText(activity, "", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(activity, "" + activity.getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }

    //show printing invoice after sabing invoice deatils to server
    public static void showPrintAlertDailog(final Activity activity, final JSONObject invoiceData,
                                            final List<OfflinePlaceOrder> offlinePlaceOrdersList, final AlertDialog alert){

        try {
            List<String> pairedDeviceList = new ArrayList<>();

            //enable bluetooth
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (!mBluetoothAdapter.isEnabled()) {   // check bt is enabled or disabled     if no
                Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                activity.startActivityForResult(enableBluetooth, FragmentHome.BT_REQUEST_CODE);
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
            final Dialog alertDialog = new Dialog(activity);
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
            final Spinner spinnerPairedBTDeviceList = alertDialog.findViewById(R.id.pairedBTDeviceList);

            //load spinner BT devcie list in spinner

            if(pairedDeviceList.isEmpty()){
                pairedDeviceList = getBTPairedDeviceList();
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(activity ,R.layout.spinneritem, pairedDeviceList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            spinnerPairedBTDeviceList.setAdapter(dataAdapter);

            //is same state
            final boolean isSameState = invoiceData.getBoolean("isSameState");


            //invoice adapter
            InvoiceAdapter adapter = new InvoiceAdapter(activity, R.layout.row_invoice, invoiceCartList, isSameState);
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
                        Utils.findBT(printInvoiceInTwoInch(invoiceData, invoiceCartList, isSameState), activity, spinnerPairedBTDeviceList.getSelectedItem().toString());
                    }else{
                        Toast.makeText(activity, "Select Printer", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            alertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    dialog.dismiss();

                    if(activity.getClass().getName().toString().equals(PlaceOrdersActivity.class.getName().toString())) {

                        if(offlinePlaceOrdersList.size() == 0){
                            //dismiss invoice show alert
                            if(alert!= null){
                                alert.dismiss();
                            }
                            activity.finish();
                        }

                    }
                }
            });

            alertDialog.show();

        }catch (Exception e){
            e.printStackTrace();
        }
    }


    static List<String> getBTPairedDeviceList() {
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


    static String printInvoiceInTwoInch(JSONObject invoiceData, ArrayList<Products> invoiceCartList, boolean isSameState) {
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



    static StringBuffer appendEmptyChars(int maxLen, String s, int aligntype){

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


    //update delivery status
    public static void updateInvoiceDeliveryStatus(final Activity activity, int orderStatus, SalesOrder salesOrder, final String fragmentTag) {

        if(SettingsMain.isConnectingToInternet(activity)){
            SettingsMain.showDilog(activity);

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(activity);

                params.put("invoice_id", salesOrder.getInvoiceNo());
                params.put("user_id", settingsMain.getUserLogin());
                params.put("sale_status", orderStatus);
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(activity, UrlController.UPDATE_INVOICE_DELIVERY_STATUS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("UPDATE_INVOICE_DELIVERY", response.toString());
                    SettingsMain.hideDilog();
                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage ", response.getString("message"));
                                SettingsMain.reload(activity, fragmentTag);   //reload fragment
                            }
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("UPDATE_INVOICE_DELIVERY", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("UPDATE_INVOICE_DELIVERY", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", responseString.toString() + throwable);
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

        }else{
            Log.d("UPDATE_INVOICE_DELIVERY", "no internet connection");
            Toast.makeText(activity, "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


    public static void syncCustomers(Activity activity, int callFromVal){

        SettingsMain settingsMain = new SettingsMain(activity);

        try{
            //get list of unsync customerts
            List<Customers> offlineUnsyncCustList = CustomersDAO.open(activity).getAllUnSyncedCustomers(settingsMain.getSalesPersonCompnyId(),
                     settingsMain.getUserLogin(),"");

            JSONArray jArray = new JSONArray();
            Log.d("offlineUnsyncCustList", "" + offlineUnsyncCustList.size());

            //check for size of list
            if(offlineUnsyncCustList.size() != 0){

                JSONObject jObj;
                for(int i=0;i<offlineUnsyncCustList.size();i++){
                  //  Utils.addCustomerToServer(getActivity(), offlineUnsyncCustList.get(i));
                    Customers customers = offlineUnsyncCustList.get(i);
                    jObj = new JSONObject();

                    jObj.put("business", customers.getBusinessName());
                    jObj.put("person_name", customers.getName());
                    jObj.put("gst_no", customers.getGSTNo());
                    jObj.put("fssai_no", customers.getFSSAINumber());
                    jObj.put("cust_email", customers.getEmail());
                    jObj.put("mobile", customers.getPhone());
                    jObj.put("address", customers.getAddress());
                    jObj.put("pin", customers.getPostal_code());
                    jObj.put("city", customers.getCity());
                    jObj.put("state", customers.getStateTinNo());
                    jObj.put("latitude", customers.getLatitude());
                    jObj.put("longitude", customers.getLongitude());
                    jObj.put("area", customers.getBitId());
                    jObj.put("cust_offline_id", customers.getOfflineID());

                    jArray.put(jObj);
                }

                Log.d("Products JSONArray", jArray.toString());
                addCustomerToServerJSONARRAY(activity, jArray, callFromVal);

            }else{
                Log.d("offlineUnsyncCustList", "" + offlineUnsyncCustList.size());
            }




        }catch (Exception e){
            e.printStackTrace();
        }


    }


    public static void addCustomerToServerJSONARRAY(final Activity activity, final JSONArray custArray, final int callFromVal) {

        if (SettingsMain.isConnectingToInternet(activity)) {

            SettingsMain.showDilog(activity);
            RequestParams params = new RequestParams();

            final SettingsMain settingsMain = new SettingsMain(activity);

            try {
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());

                params.put("custArray", custArray);

            } catch (Exception e) {
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post_images(activity, UrlController.ADD_CUSTOMER_ARRAY, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);



                    try {

                        int totalCustomers = 0;
                        int totalSyncCustomers = 0;
                        int totalUsyncCustomers = 0;
                        String adminMsg = "";

                        if (response.toString().length() > 0) {

                            if (response.getBoolean("success")) {
                                Log.d("INFO ADD_CUSTOMER", response.toString());


                                JSONArray insertedCustomer = response.getJSONObject("data").getJSONArray("insertedustomers");

                                Log.d("insertedCustomer size", "" + insertedCustomer.length());
                                totalCustomers = insertedCustomer.length();

                                for(int i=0;i<insertedCustomer.length();i++){

                                    try{
                                        JSONObject jObj = insertedCustomer.getJSONObject(i);
                                        Log.d("insertedCustomer at " + i, jObj.toString());

                                        if(jObj.getBoolean("status")){
                                            totalSyncCustomers ++;
                                            //update custo,mer offline status   //1 -> synced      //0 -> unsynced
                                            CustomersDAO.open(activity).updateSyncCustomerStatus(jObj.getInt("cust_offline_id"),
                                                    1, jObj.getInt("custServerId"), settingsMain.getSalesPersonCompnyId());

                                            //update customer id in sale table o f offline customer id
                                            OfflinePlaceOrderDAO.open(activity).updaOfflineCustIdToServerId(jObj.getInt("custServerId"),
                                                    jObj.getInt("cust_offline_id"), settingsMain.getSalesPersonCompnyId());

                                        }else{
                                            totalUsyncCustomers++;
                                            adminMsg = "Please contact to admin to add customer";
                                        }
                                    }catch (Exception e){
                                        e.printStackTrace();
                                    }

                                }

                                Log.d("totalSyncCustomers" , "" + totalSyncCustomers);
                                Log.d("totalUsyncCustomers" , "" + totalUsyncCustomers);
                                Log.d("totalCustomers" , "" + totalCustomers);

                                android.support.v7.app.AlertDialog.Builder alertDialog = new android.support.v7.app.AlertDialog.Builder(activity);
                                alertDialog.setTitle("Customers Sync Records");
                                alertDialog.setCancelable(false);

                                String msg = "Total Offline Customers " + totalCustomers + "\n"
                                        + "Total Sync Customers " + totalSyncCustomers + "\n"
                                        + "Total Sync Failed Customers " + totalUsyncCustomers + "\n"
                                        +  "\n" + adminMsg;

                                alertDialog.setMessage(msg);

                                final int finalTotalUsyncCustomers = totalUsyncCustomers;

                                final int finalTotalSyncCustomers = totalSyncCustomers;
                                alertDialog.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // finish();
                                        dialog.dismiss();
                                        if(callFromVal == Utils.ADD_CUSTOMER_FRAGMENT){
                                            SettingsMain.reload(activity, "AddCustomersFragment");
                                        }else if(callFromVal == Utils.HOME_FRAGMENT){

                                            if(finalTotalSyncCustomers > 0 ){
                                                SettingsMain.reload(activity, "FragmentHome");
                                            }

                                        }

                                    }
                                });

                               /* alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        if(callFromVal == Utils.ADD_CUSTOMER_FRAGMENT){
                                            SettingsMain.reload(activity, "AddCustomersFragment");
                                        }else if(callFromVal == Utils.HOME_FRAGMENT){
                                          //  SettingsMain.reload(activity, "FragmentHome");
                                        }
                                    }
                                });*/

                                alertDialog.show();

                                //1 -> synced      //0 -> unsynced
                                //CustomersDAO.open(activity).updateSyncCustomerStatus(response.getInt("cust_offline_id"), 1, settingsMain.getSalesPersonCompnyId());

                            } else {
                                Toast.makeText(activity, "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                            SettingsMain.hideDilog();

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_CUSTOMER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_CUSTOMER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO ADD_CUSTOMER", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        } else {
            Toast.makeText(activity, "" + activity.getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }


    }




    // upload customer to server
/*
    public static void addCustomerToServer(final Activity activity, Customers customers) {

        if (SettingsMain.isConnectingToInternet(activity)) {

            SettingsMain.showDilog(activity);
            RequestParams params = new RequestParams();

            final SettingsMain settingsMain = new SettingsMain(activity);

            try {
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());

                params.put("business", customers.getBusinessName());
                params.put("person_name", customers.getName());
                params.put("gst_no", customers.getGSTNo());
                params.put("fssai_no", customers.getFSSAINumber());
                params.put("cust_email", customers.getEmail());
                params.put("mobile", customers.getPhone());
                params.put("address", customers.getAddress());
                params.put("pin", customers.getPostal_code());
                params.put("city", customers.getCity());
                params.put("state", customers.getStateTinNo());
                params.put("latitude", customers.getLatitude());
                params.put("longitude", customers.getLongitude());
                params.put("area", customers.getBitId());
                params.put("cust_offline_id", customers.getOfflineID());

            } catch (Exception e) {
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post_images(activity, UrlController.ADD_CUSTOMER, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try {
                        if (response.toString().length() > 0) {

                            if (response.getBoolean("success")) {
                                Log.d("INFO ADD_CUSTOMER", response.toString());
                                //1 -> synced      //0 -> unsynced
                                CustomersDAO.open(activity).updateSyncCustomerStatus(response.getInt("cust_offline_id"), 1, settingsMain.getSalesPersonCompnyId());

                            } else {
                                Toast.makeText(activity, "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                            SettingsMain.hideDilog();

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_CUSTOMER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_CUSTOMER", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO ADD_CUSTOMER", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        } else {
            Toast.makeText(activity, "" + activity.getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }


    }
*/


    public static void syncPayments(Activity activity, int callFromVal, String fragment){

        SettingsMain settingsMain = new SettingsMain(activity);

        try{
            //get list of unsync customerts
            List<Payments> offlineUnsyncPaymentList = PaymentDAO.open(activity).getAllUnSyncPayments("");

            JSONArray jArray = new JSONArray();
            Log.d("offlineUnsyncPaymentLis", "" + offlineUnsyncPaymentList.size());

            //check for size of list
            if(offlineUnsyncPaymentList.size() != 0){

                JSONObject jObj;
                for(int i=0;i<offlineUnsyncPaymentList.size();i++){
                    //  Utils.addCustomerToServer(getActivity(), offlineUnsyncCustList.get(i));

                    Payments payments = offlineUnsyncPaymentList.get(i);
                    jObj = new JSONObject();

                    jObj.put("offlinePaymentPKID", payments.getOfflinePaymentPKID());
                    jObj.put("date", payments.getCurrDate());
                    jObj.put("admin_id", settingsMain.getUserLogin());
                    jObj.put("company_id", settingsMain.getSalesPersonCompnyId());
                    jObj.put("email", settingsMain.getUserName());
                    jObj.put("password", settingsMain.getUserPassword());
                    jObj.put("sale_id", payments.getSaleID());
                    jObj.put("offline_sale_id", payments.getOfflineSaleID());
                    jObj.put("reference_no", payments.getReferenceNumber());
                    jObj.put("amount_paid", payments.getAmountToBePaid());
                    jObj.put("paid_by", payments.getPaidBy());
                    jObj.put("cheque_no", payments.getChequeNumber());
                    jObj.put("pcc_no", payments.getCcNumber());
                    jObj.put("pcc_holder", payments.getCcHolderName());
                    jObj.put("pcc_month", payments.getCcMonth());
                    jObj.put("pcc_year", payments.getCcYear());
                    jObj.put("pcc_type", payments.getCcType());
                    jObj.put("note", payments.getNote());
                    jObj.put("type", "received");

                    jArray.put(jObj);
                }

                Log.d("Products JSONArray", jArray.toString());

                addPaymentsToServerJSONARRAY(activity, jArray, callFromVal, fragment);

            }else{
                Log.d("offlineUnsyncCustList", "" + offlineUnsyncPaymentList.size());
            }




        }catch (Exception e){
            e.printStackTrace();
        }

    }


    public static void addPaymentsToServerJSONARRAY(final Activity activity, final JSONArray paymentsArray, final int callFromVal, final String fragment) {

        if (SettingsMain.isConnectingToInternet(activity)) {

            SettingsMain.showDilog(activity);
            RequestParams params = new RequestParams();

            final SettingsMain settingsMain = new SettingsMain(activity);

            try {
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());

                params.put("paymentsArray", paymentsArray);

            } catch (Exception e) {
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post_images(activity, UrlController.ADD_MULTI_PAYMENTS, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try {

                        int totalPayments = 0;
                        int totalSyncPayments = 0;
                        int totalUsyncPayments = 0;
                        String adminMsg = "";

                        if (response.toString().length() > 0) {

                            if (response.getBoolean("success")) {
                                Log.d("INFO ADD_MULTI_PAYMENTS", response.toString());


                                JSONArray insertedPayments = response.getJSONObject("data").getJSONArray("insertedPayments");

                                Log.d("insertedPayments size", "" + insertedPayments.length());
                                totalPayments = insertedPayments.length();

                                for(int i=0;i<insertedPayments.length();i++){

                                    try{
                                        JSONObject jObj = insertedPayments.getJSONObject(i);
                                        Log.d("insertedPayments at " + i, jObj.toString());

                                        if(jObj.getBoolean("status")){
                                            totalSyncPayments ++;
                                            //update custo,mer offline status   //1 -> synced      //0 -> unsynced

                                        }else{
                                            totalUsyncPayments++;
                                            adminMsg = "Please contact to admin to add payments";
                                        }
                                    }catch (Exception e){
                                        e.printStackTrace();
                                    }

                                }

                                Log.d("totalSyncPayments" , "" + totalSyncPayments);
                                Log.d("totalUsyncPayments" , "" + totalUsyncPayments);
                                Log.d("totalPayments" , "" + totalPayments);

                                android.support.v7.app.AlertDialog.Builder alertDialog = new android.support.v7.app.AlertDialog.Builder(activity);
                                alertDialog.setTitle("Payments Sync Records");
                                alertDialog.setCancelable(false);

                                String msg = "Total Offline Payments " + totalPayments + "\n"
                                        + "Total Sync Payments " + totalSyncPayments + "\n"
                                        + "Total Sync Failed Payments " + totalUsyncPayments + "\n"
                                        +  "\n" + adminMsg;

                                alertDialog.setMessage(msg);

                                final int finalTotalUsyncCustomers = totalUsyncPayments;

                                final int finalTotalSyncCustomers = totalSyncPayments;
                                alertDialog.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // finish();
                                        dialog.dismiss();
                                        if(callFromVal == 1){
                                            activity.finish();

                                        }else{
                                            SettingsMain.reload(activity,  fragment);
                                        }

                                        PaymentDAO.open(activity).deletePayments();

                                    }
                                });

                               /* alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        if(callFromVal == Utils.ADD_CUSTOMER_FRAGMENT){
                                            SettingsMain.reload(activity, "AddCustomersFragment");
                                        }else if(callFromVal == Utils.HOME_FRAGMENT){
                                          //  SettingsMain.reload(activity, "FragmentHome");
                                        }
                                    }
                                });*/

                                alertDialog.show();

                                //1 -> synced      //0 -> unsynced
                                //CustomersDAO.open(activity).updateSyncCustomerStatus(response.getInt("cust_offline_id"), 1, settingsMain.getSalesPersonCompnyId());

                            } else {
                                Toast.makeText(activity, "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                            SettingsMain.hideDilog();

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_MULTI_PAYMENTS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO ADD_MULTI_PAYMENTS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO ADD_MULTI_PAYMENTS", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        } else {
            Toast.makeText(activity, "" + activity.getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }


    }


    public static String exportDBInPath(Context context, String filePath, String filename, String Query) {
        try {

            System.out.println("Query:::::" + Query);
            // Toast.makeText(this, "Into tht exportdata", Toast.LENGTH_SHORT).show();
            //  File dbFile = getDatabasePath("LWticketdb.db");
            DatabaseHandler dbhelper = new DatabaseHandler(context);

            SQLiteDatabase db = dbhelper.getReadableDatabase();
            Cursor curCSV = db.rawQuery(Query, null);
            // File exportDir = new File(Environment.getExternalStorageDirectory(), "/LwTicket/Reports");
            // File exportDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/"+ AppConfig.ROOTFOLDERNAME + "/ExportFiles");
            if(curCSV.getCount() == 0){
                Toast.makeText(context, "No data to export" + filePath, Toast.LENGTH_SHORT).show();
                return null;
            }else {
                File exportDir = new File(filePath);
                if (!exportDir.exists()) {
                    exportDir.mkdirs();
                }

                String getCurrDate = getCurrentDate();
                String fileName = filename + "_" + getCurrDate  + ".csv";
                //Toast.makeText(this, "File NAme " + fileName, Toast.LENGTH_SHORT).show();
                File file = new File(exportDir, fileName);

                file.createNewFile();
                CSVWriter csvWrite = new CSVWriter(new FileWriter(file));

                csvWrite.writeNext(curCSV.getColumnNames());

                while (curCSV.moveToNext()) {
                    //Which column you want to exprort

                    String arrStr[] = new String[curCSV.getColumnCount()];

                    for (int i = 0; i < curCSV.getColumnCount(); i++) {
                        System.out.println("column :::" + i);
                        arrStr[i] = curCSV.getString(i);
                    }

                    //  String arrStr[] = {curCSV.getString(0), curCSV.getString(1), curCSV.getString(3), curCSV.getString(4), curCSV.getString(5), curCSV.getString(6), curCSV.getString(7), curCSV.getString(8), curCSV.getString(9), curCSV.getString(10)};
                    csvWrite.writeNext(arrStr);
                }
                csvWrite.close();
                curCSV.close();
                Toast.makeText(context, "successfully stored at loc " + filePath, Toast.LENGTH_SHORT).show();
                return fileName;
            }


        } catch (Exception sqlEx) {
            Log.e(""+context.toString(), sqlEx.getMessage(), sqlEx);
            String e = "Not Procedded";
            return null;
        }
    }

    public static boolean exportDB(Context context, String filePath, String filename, String Query) {
        try {

            System.out.println("Query:::::" + Query);
            // Toast.makeText(this, "Into tht exportdata", Toast.LENGTH_SHORT).show();
            //  File dbFile = getDatabasePath("LWticketdb.db");
            DatabaseHandler dbhelper = new DatabaseHandler(context);

            SQLiteDatabase db = dbhelper.getReadableDatabase();
            Cursor curCSV = db.rawQuery(Query, null);
            // File exportDir = new File(Environment.getExternalStorageDirectory(), "/LwTicket/Reports");
            // File exportDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/"+ AppConfig.ROOTFOLDERNAME + "/ExportFiles");

            File exportDir = new File(filePath);
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String getCurrDate = getCurrentDate();
            String fileName = filename + "_" + getCurrDate  + ".csv";
            //Toast.makeText(this, "File NAme " + fileName, Toast.LENGTH_SHORT).show();
            File file = new File(exportDir, fileName);

            file.createNewFile();
            CSVWriter csvWrite = new CSVWriter(new FileWriter(file));
            csvWrite.writeNext(curCSV.getColumnNames());
            for(int j=0;j<curCSV.getColumnCount();j++) {
                System.out.println("column names : " + curCSV.getColumnName(j));
            }
            Toast.makeText(context, "CSV Template created", Toast.LENGTH_SHORT).show();

               /* if(curCSV.getCount() == 0){
                    Toast.makeText(context, context.getString(R.string.nodataforexporting) + filePath, Toast.LENGTH_SHORT).show();
                    return false;
                }else {*/

            while (curCSV.moveToNext()) {
                //Which column you want to exprort

                String arrStr[] = new String[curCSV.getColumnCount()];

                for (int i = 0; i < curCSV.getColumnCount(); i++) {
                    System.out.println("column :::" + i);
                    arrStr[i] = curCSV.getString(i);
                }

                //  String arrStr[] = {curCSV.getString(0), curCSV.getString(1), curCSV.getString(3), curCSV.getString(4), curCSV.getString(5), curCSV.getString(6), curCSV.getString(7), curCSV.getString(8), curCSV.getString(9), curCSV.getString(10)};
                Log.d("arrStr", String.valueOf(arrStr));
                csvWrite.writeNext(arrStr);
            }
            csvWrite.close();
            curCSV.close();
            // Toast.makeText(context, "successfully stored at loc " + filePath, Toast.LENGTH_SHORT).show();
            return true;
            // }


        } catch (Exception sqlEx) {
            Log.d("Error", sqlEx.getMessage());
            String e = "Not Proceded";
            return false;
        }
    }


    public static String getCurrentDate(){
        SimpleDateFormat dfDate_day= new SimpleDateFormat("ddMMyyyyHHmmss");
        Calendar c = Calendar.getInstance();
        String data=dfDate_day.format(c.getTime());
        return data;
    }

    public static double CalculationByDistance(double lat1, double lon1, double lat2,  double lon2) {
        int Radius = 6371;// radius of earth in Km
        /*double lat1 = StartP.latitude;
        double lat2 = EndP.latitude;
        double lon1 = StartP.longitude;
        double lon2 = EndP.longitude;*/

        Log.d("In calculation",".");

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



}
