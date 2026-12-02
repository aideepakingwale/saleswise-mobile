package com.logicowise.lwsaleswise.salesman_activities.offline_orders;

import android.bluetooth.BluetoothAdapter;
import android.content.DialogInterface;
import android.content.Intent;
import android.support.design.widget.TabLayout;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.OfflineTabAdapter;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflineOrderTransactionsDAO;
import com.logicowise.lwsaleswise.dbmodel.OfflinePlaceOrderDAO;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.utills.GPSTracker;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.ArrayList;
import java.util.List;

public class OfflinePlaceOrderActivity extends AppCompatActivity {

    SettingsMain settingsMain;


    Button btnCancelOrder, btnSaveInvoice;
    public static TabLayout tabLayout;


    //product list elements
    public static List<Products> offlineProdList;
    public static List<Products> offlineCartList;
    private int customerId;

    //printer elements
   // static BluetoothAdapter mBluetoothAdapter;
    //final int BT_REQUEST_CODE = 01;
   // Spinner spinnerPairedBTDeviceList;
   // List<String> pairedDeviceList = new ArrayList<>();
   // public static int getCAllFromValue = 2;
   // public static SalesOrder getSaleOrderDetails = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_place_order);

        initView();

        btnSaveInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try{
                    //cart list, salesman_id, customer_id
                    saveOrderData(offlineCartList, settingsMain.getUserLogin(), customerId);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });



        btnCancelOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(OfflinePlaceOrderActivity.this);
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

    private void saveOrderData(List<Products> offlineCartList, String salesman_id, int customer_Id) {
        try{

            double latitude = 0;
            double longitude = 0;

            // create class object
            GPSTracker gps = new GPSTracker(OfflinePlaceOrderActivity.this);

            // check if GPS enabled
            if(gps.canGetLocation()){

                latitude = gps.getLatitude();
                longitude = gps.getLongitude();

                // \n is for new line
              //  Toast.makeText(getApplicationContext(), "Your Location is - \nLat: "
               //         + latitude + "\nLong: " + longitude, Toast.LENGTH_LONG).show();
            }else{
                // can't get location
                // GPS or Network is not enabled
                // Ask user to enable GPS/network in settings
                gps.showSettingsAlert();
            }

            SettingsMain.showDilog(OfflinePlaceOrderActivity.this);

            //save order detals in sale table
            Customers getCustDetails = CustomersDAO.open(OfflinePlaceOrderActivity.this).getCustomerById(customer_Id);

            if(offlineCartList.size() != 0){
                OfflinePlaceOrder offlinePlaceOrder = new OfflinePlaceOrder();
                offlinePlaceOrder.setCustId(customer_Id);
                offlinePlaceOrder.setCustomerNm(getCustDetails.getBusinessName());
                offlinePlaceOrder.setSalesmanId(salesman_id);
                offlinePlaceOrder.setDate(Utils.getDate("yyyy-MM-dd HH:mm:ss"));   //2018-09-18 16:34:10
                offlinePlaceOrder.setTotalItemsInSale(offlineCartList.size());
                offlinePlaceOrder.setLatitude(latitude);
                offlinePlaceOrder.setLongitude(longitude);

                Log.d("lati", String.valueOf(latitude));
                Log.d("longi", String.valueOf(longitude));

                Long newSaleID = OfflinePlaceOrderDAO.open(OfflinePlaceOrderActivity.this).createOrder(offlinePlaceOrder);

               // save transaction table data
                    Products cartProduct = null;
                for(int i=0;i<offlineCartList.size();i++){

                    cartProduct = new Products();
                    cartProduct.setSaleId(newSaleID);
                    cartProduct.setId(offlineCartList.get(i).getId());
                    cartProduct.setQuantity(offlineCartList.get(i).getNoOfProducts());
                    cartProduct.setProdQtyUnit(offlineCartList.get(i).getProdQtyUnit());

                    OfflineOrderTransactionsDAO.open(OfflinePlaceOrderActivity.this).createOrderTransaction(cartProduct);

                }
                SettingsMain.hideDilog();
                Toast.makeText(this, "Order Successfully Placed", Toast.LENGTH_SHORT).show();
                finish();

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

    private void initView() {

        try {

            this.setFinishOnTouchOutside(false);
            this.setTitle("Offline Orders");
            // setTitle("Orders");

            Intent intent = getIntent();

            customerId = intent.getIntExtra(Utils.CUSTOMER_ID, 0);
            Log.d(Utils.CUSTOMER_ID, "" + customerId);

            settingsMain = new SettingsMain(OfflinePlaceOrderActivity.this);

            offlineProdList = new ArrayList<Products>();
            offlineCartList = new ArrayList<Products>();

            btnCancelOrder = findViewById(R.id.btn_cancel);
            btnSaveInvoice = findViewById(R.id.btn_save_for_invoice);

            //initialize tab layouts
            tabLayout = findViewById(R.id.tab_layout);
            tabLayout.addTab(tabLayout.newTab().setText("Products"));   //Barcode Scanner
            tabLayout.addTab(tabLayout.newTab().setText("Orders"));

            tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

            //find view pager id and set adapter fragment to it
            final ViewPager viewPager = findViewById(R.id.viewPager);

            final OfflineTabAdapter adapter = new OfflineTabAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
            viewPager.setAdapter(adapter);
            viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));

            tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    viewPager.setCurrentItem(tab.getPosition(), true);
                    //  System.out.println("onTabSelected");
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {

                    Log.d("HomeFragment", "onTabUnselected");

                    if (tab.getPosition() == 1) {
                        //add all product in list
                        OfflinePlaceOrderActivity.offlineProdList.clear();

                        for (int i = 0; i < OfflineProductListFragment.allOfflineProducts.size(); i++) {
                            OfflinePlaceOrderActivity.offlineProdList.add(OfflineProductListFragment.allOfflineProducts.get(i));
                        }
                        OfflineProductListFragment.showOfflineProductList(OfflinePlaceOrderActivity.this);

                        OfflineProductListFragment.search_prod_name.setText("");
                        OfflineProductListFragment.search_category_spinner.setSelection(0);
                    }
                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {
                    // System.out.println("onTabReselected");
                }
            });

        }catch (Exception e){
            e.printStackTrace();
        }

    }




}
