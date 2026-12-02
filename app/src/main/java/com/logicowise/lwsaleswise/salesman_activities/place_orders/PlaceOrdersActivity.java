package com.logicowise.lwsaleswise.salesman_activities.place_orders;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.TabLayout;
import android.support.v4.app.ActivityCompat;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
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

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.places.Places;
import com.google.android.gms.maps.GoogleMap;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.InvoiceAdapter;
import com.logicowise.lwsaleswise.adapter.TabAdapter;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflineOrderTransactionsDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflinePlaceOrderDAO;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.GPSTracker;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.logicowise.lwsaleswise.utills.Words;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;

import cz.msebera.android.httpclient.Header;

public class PlaceOrdersActivity extends AppCompatActivity  {


    public static TabLayout tabLayout;

    //product list elements
    public static List<Products> prodList;
    public static List<Products> cartList;
    private int customerId;
    Button btnCancelOrder, btnSaveInvoice;
    SettingsMain settingsMain;

    //printer elements
    static BluetoothAdapter mBluetoothAdapter;
    final int BT_REQUEST_CODE = 01;
    Spinner spinnerPairedBTDeviceList;
    List<String> pairedDeviceList = new ArrayList<>();
    public static int getCAllFromValue = 2;
    public static SalesOrder getSaleOrderDetails = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // requestWindowFeature(Window.FEATURE_NO_TITLE);
       // getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
           //    WindowManager.LayoutParams.FLAG_FULLSCREEN);
       // getSupportActionBar().hide();
        setContentView(R.layout.activity_place_orders);

        initView();


        //request customer_id,products, biller , discount
       // products:  [
       // {"id":"6","qty":"1","product_discount":"10"},
        //{"id":"7","qty":"1","product_discount":""}]

        btnSaveInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {
                    if (cartList.isEmpty()) { //check for empty cart list
                        Toast.makeText(PlaceOrdersActivity.this, getString(R.string.emptycartlist), Toast.LENGTH_SHORT).show();
                    } else {

                        //if call from edit sale order
                        if(getCAllFromValue == Utils.EDIT_INVOICE_VALUE){
                            int callFrom = 0;
                            int saleId  = 0;
                            callFrom = Utils.EDIT_INVOICE_VALUE;
                            saleId = getSaleOrderDetails.getInvoiceNo();
                            JSONArray productsArray = getProductArray();

                            //get products in jsonarray
                            if (productsArray != null) {   // if not null
                                saveInvoiceDetails(productsArray, customerId);
                            }
                        }else{    //if call from create sale


                            //save invoice offline
                            saveOfflineOrderData(cartList, settingsMain.getUserLogin(), customerId);

                            //ifinternet availbale show dialog to upload on server
                            if(SettingsMain.isConnectingToInternet(PlaceOrdersActivity.this)){

                                //get offline sales record list
                                List<OfflinePlaceOrder> offlinePlaceOrdersList = OfflinePlaceOrderDAO.open(PlaceOrdersActivity.this).getAllSaleRecords(settingsMain.getUserLogin(), "");
                                Log.d("offlinePlaceOrdersi siz", "" + offlinePlaceOrdersList.size());

                                if(offlinePlaceOrdersList.size() != 0){
                                    Utils.uploadOfflineOrdersToServer(PlaceOrdersActivity.this, offlinePlaceOrdersList, Utils.CREATE_INVOICE_VALUE);
                                }else{
                                    Log.d("offline orders ", "not found");
                                }

                            }else{
                                finish();
                            }
                        }


                        /*JSONArray productsArray = getProductArray();   //get products in jsonarray
                        if (productsArray != null) {   // if not null
                            saveInvoiceDetails(productsArray, customerId);
                        }*/
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        btnCancelOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(PlaceOrdersActivity.this);
                alertDialog.setMessage("Are you sure you want to RESET Orders");

                alertDialog.setPositiveButton(getString(R.string.btn_ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                });

                alertDialog.setNegativeButton(getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                alertDialog.show();
            }
        });

    }


    //save invoice offline
    private void saveOfflineOrderData(List<Products> offlineCartList, String salesman_id, int customer_Id) {
        try{
            
            double latitude = 0;
            double longitude = 0;

            // create class object
            GPSTracker gps = new GPSTracker(PlaceOrdersActivity.this);

            // check if GPS enabled
            if(gps.canGetLocation()){

                latitude = gps.getLatitude();
                longitude = gps.getLongitude();

                // \n is for new line
                //Toast.makeText(getApplicationContext(), "Your Location is - \nLat: "
                 //       + latitude + "\nLong: " + longitude, Toast.LENGTH_LONG).show();
            }else{
                // can't get location
                // GPS or Network is not enabled
                // Ask user to enable GPS/network in settings
                gps.showSettingsAlert();
            }

            SettingsMain.showDilog(PlaceOrdersActivity.this);

            //save order detals in sale table
            Customers getCustDetails = CustomersDAO.open(PlaceOrdersActivity.this).getCustomerById(customer_Id);

            if(offlineCartList.size() != 0){
                OfflinePlaceOrder offlinePlaceOrder = new OfflinePlaceOrder();
                offlinePlaceOrder.setCustId(customer_Id);
                offlinePlaceOrder.setCustomerNm(getCustDetails.getBusinessName());
                offlinePlaceOrder.setSalesmanId(salesman_id);
                offlinePlaceOrder.setDate(Utils.getDate("yyyy-MM-dd HH:mm:ss"));   //2018-09-18 16:34:10
                offlinePlaceOrder.setTotalItemsInSale(offlineCartList.size());
                offlinePlaceOrder.setOfflineCustId(getCustDetails.getOfflineID());
                offlinePlaceOrder.setLatitude(latitude);
                offlinePlaceOrder.setLongitude(longitude);

                Log.d("lati", String.valueOf(latitude));
                Log.d("longi", String.valueOf(longitude));



                Long newSaleID = OfflinePlaceOrderDAO.open(PlaceOrdersActivity.this).createOrder(offlinePlaceOrder);

                // save transaction table data
                Products cartProduct = null;
                for(int i=0;i<offlineCartList.size();i++){

                    cartProduct = new Products();
                    cartProduct.setSaleId(newSaleID);
                    cartProduct.setId(offlineCartList.get(i).getId());
                    cartProduct.setQuantity(offlineCartList.get(i).getNoOfProducts());
                    cartProduct.setProdQtyUnit(offlineCartList.get(i).getProdQtyUnit());

                    OfflineOrderTransactionsDAO.open(PlaceOrdersActivity.this).createOrderTransaction(cartProduct);

                }
                SettingsMain.hideDilog();
                Toast.makeText(this, "Order Successfully Placed", Toast.LENGTH_SHORT).show();
                //finish();

            }else{
                Toast.makeText(this, "Cart List Is Empty", Toast.LENGTH_SHORT).show();
            }

            SettingsMain.hideDilog();

        }catch (Exception e){
            e.printStackTrace();
            Toast.makeText(this, "Something went wrong please try again", Toast.LENGTH_SHORT).show();
            SettingsMain.hideDilog();
        }
    }


    //save invocie details
    private void saveInvoiceDetails(JSONArray prodJsnArray, int customerId) {

        if(SettingsMain.isConnectingToInternet(PlaceOrdersActivity.this)){
            SettingsMain.showDilog(PlaceOrdersActivity.this);
            RequestParams params = new RequestParams();
            OfflinePlaceOrder offlinePlaceOrder=new OfflinePlaceOrder();
            try{
                params.put("products", prodJsnArray);     //products array
                params.put("customer_id", customerId);   //customer id
                params.put("biller", settingsMain.getUserLogin());   // salesman id
                params.put("discount", "");   //overall discount
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("latitude",offlinePlaceOrder.getLatitude());
                params.put("longitude",offlinePlaceOrder.getLongitude());


                //add callfromvalues
                if(getCAllFromValue == Utils.EDIT_INVOICE_VALUE){
                    params.put("callFrom", Utils.EDIT_INVOICE_VALUE);   //1 for edit invoice
                    params.put("sale_id", getSaleOrderDetails.getInvoiceNo());
                }else{
                    params.put("callFrom", Utils.CREATE_INVOICE_VALUE);   //0 for create invoice
                }

            }catch (Exception e){
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post(PlaceOrdersActivity.this, UrlController.PLACE_ORDER, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try{
                        if(response.toString().length() > 0){

                            if(response.getBoolean("success")){
                                Log.d("INFO PLACE_ORDER", response.toString());
                                JSONObject invoiceData = response.getJSONObject("data");
                                Log.d("InvoiceData", invoiceData.toString());
                                showPrintAlertDailog(invoiceData);
                            }else{
                                Toast.makeText(PlaceOrdersActivity.this, "", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }

    //get jsonArray of products
    private JSONArray getProductArray() throws Exception{
        JSONArray jArray = null;
            jArray = new JSONArray();

            //products:  [
            // {"id":"6","qty":"1","product_discount":"10"},
            //{"id":"7","qty":"1","product_discount":""}]

            if(!cartList.isEmpty()){
                JSONObject jObj;
                for(int i=0;i<cartList.size();i++){
                    jObj = new JSONObject();
                    jObj.put("id", cartList.get(i).getId());
                    jObj.put("qty", cartList.get(i).getNoOfProducts());
                    jObj.put("product_discount", "");
                    jObj.put("qty_unit", cartList.get(i).getProdQtyUnit());
                    jArray.put(jObj);
                }
            }
            Log.d("Products JSONArray", jArray.toString());
        return jArray;
    }

    private void initView() {

        try {

            this.setFinishOnTouchOutside(false);
            this.setTitle("Orders");
            // setTitle("Orders");

            Intent intent = getIntent();

            settingsMain = new SettingsMain(PlaceOrdersActivity.this);

            prodList = new ArrayList<Products>();
            cartList = new ArrayList<Products>();

            btnCancelOrder = findViewById(R.id.btn_cancel);
            btnSaveInvoice = findViewById(R.id.btn_save_for_invoice);

            //initialize tab layouts
            tabLayout = findViewById(R.id.tab_layout);
            tabLayout.addTab(tabLayout.newTab().setText("Products"));   //Barcode Scanner
            tabLayout.addTab(tabLayout.newTab().setText("Orders"));

            tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

            //find view pager id and set adapter fragment to it
            final ViewPager viewPager = findViewById(R.id.viewPager);

            final TabAdapter adapter = new TabAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
            viewPager.setAdapter(adapter);
            viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));

            tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    viewPager.setCurrentItem(tab.getPosition(), true);
                    //  System.out.println("onTabSelected");

                    if (tab.getPosition() == 1) {
                        //add all product in list
                        PlaceOrdersActivity.prodList.clear();

                        for (int i = 0; i < PlaceOrderFragment.allProducts.size(); i++) {
                            PlaceOrdersActivity.prodList.add(PlaceOrderFragment.allProducts.get(i));
                        }
                        PlaceOrderFragment.showList(PlaceOrdersActivity.this);

                        PlaceOrderFragment.search_prod_name.setText("");
                        PlaceOrderFragment.search_category_spinner.setSelection(0);
                    }
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {

                    Log.d("HomeFragment", "onTabUnselected");

                    if (tab.getPosition() == 1) {
                        //add all product in list
                        PlaceOrdersActivity.prodList.clear();

                        for (int i = 0; i < PlaceOrderFragment.allProducts.size(); i++) {
                            PlaceOrdersActivity.prodList.add(PlaceOrderFragment.allProducts.get(i));
                        }
                        PlaceOrderFragment.showList(PlaceOrdersActivity.this);

                        PlaceOrderFragment.search_prod_name.setText("");
                        PlaceOrderFragment.search_category_spinner.setSelection(0);
                    }
                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {
                    // System.out.println("onTabReselected");
                }
            });

            //chek call from values from intent
            getCAllFromValue = intent.getIntExtra(Utils.INVOICE_KEY, 2);
            if(getCAllFromValue == Utils.EDIT_INVOICE_VALUE){    //if call from edit invoice

                try{
                    getSaleOrderDetails = (SalesOrder) intent.getSerializableExtra("saleOrderDetails");
                    customerId = getSaleOrderDetails.getCustId();
                    Log.d(Utils.CUSTOMER_ID, "" + customerId);
                    Log.d("getSaleOrderDetails " , "" + getSaleOrderDetails.getInvoiceNo());
                    // Toast.makeText(this, "call from edit", Toast.LENGTH_SHORT).show();
                    ArrayList<Products> getProdListFromEditInvoice = (ArrayList<Products>) intent.getSerializableExtra("cart_list");
                    cartList.addAll(getProdListFromEditInvoice);
                    viewPager.setCurrentItem(1);

                }catch (Exception e){
                    e.printStackTrace();
                }

            }else if(getCAllFromValue == Utils.CREATE_INVOICE_VALUE) {  //if call from create invoice
                customerId = intent.getIntExtra(Utils.CUSTOMER_ID, 0);
                Log.d(Utils.CUSTOMER_ID, "" + customerId);
            }else{      ///something went wrong finish the activity
                Toast.makeText(this, "Something went wrong ", Toast.LENGTH_SHORT).show();
                finish();
            }


        }catch (Exception e){
            e.printStackTrace();
        }

    }

    @Override   //handle back pressed btn
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setMessage("Are you sure you want to Cancel current order");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //if user pressed "yes", then he is allowed to exit from application
                finish();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //if user select "No", just cancel this dialog and continue with app
                dialog.cancel();
            }
        });
        AlertDialog alert = builder.create();
        alert.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == BT_REQUEST_CODE){
            pairedDeviceList = getBTPairedDeviceList();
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
            final Dialog alertDialog = new Dialog(PlaceOrdersActivity.this);
            //final AlertDialog.Builder alertDialog = new AlertDialog.Builder(PlaceOrdersActivity.this);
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

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(PlaceOrdersActivity.this,R.layout.spinneritem, pairedDeviceList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            spinnerPairedBTDeviceList.setAdapter(dataAdapter);

            //is same state
            final boolean isSameState = invoiceData.getBoolean("isSameState");


            //invoice adapter
            InvoiceAdapter adapter = new InvoiceAdapter(PlaceOrdersActivity.this, R.layout.row_invoice, invoiceCartList, isSameState);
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
                        Utils.findBT(printInvoiceInTwoInch(invoiceData, invoiceCartList, isSameState), PlaceOrdersActivity.this, spinnerPairedBTDeviceList.getSelectedItem().toString());
                    }else{
                        Toast.makeText(PlaceOrdersActivity.this, "Select Printer", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            alertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    dialog.dismiss();
                    finish();
                }
            });

            alertDialog.show();

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (!mBluetoothAdapter.isEnabled()) {   // check bt is enabled or disabled     if no
                System.out.println("inside onResume method");
                Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBluetooth, BT_REQUEST_CODE);
            }
        }catch (Exception e ){
            e.printStackTrace();
        }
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

}
