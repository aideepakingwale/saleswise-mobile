package com.logicowise.lwsaleswise.salesman_activities.sync_offline_data;


import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.dbmodel.DatabaseHandler;
import com.logicowise.lwsaleswise.dbmodel.ProdCategoryDAO;
import com.logicowise.lwsaleswise.dbmodel.ProductsDAO;
import com.logicowise.lwsaleswise.dbmodel.ProductsSyncedOnDAO;
import com.logicowise.lwsaleswise.pojo.Bits;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.ProdCategory;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.ProductsSyncedOn;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.CustomSearchableSpinner;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

/**
 * A simple {@link Fragment} subclass.
 */
public class SyncProductsAndCustomersFragment extends Fragment {


    public SyncProductsAndCustomersFragment() {
        // Required empty public constructor
    }

    View view;

    //layout elements
    Button btn_SyncProducts, btn_SyncCustomers;
    SettingsMain settingsMain;

    ArrayList<Bits> bitsList = new ArrayList<>();
    Bits selectedBits = null;

    TextView txtSyncStatus;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_sync_products_and_customers, container, false);

        getActivity().setTitle("Sync Data");

        initView();

        //sync products and save to db
        btn_SyncProducts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getProductsSyncedData();
            }
        });

        //sync customers
        btn_SyncCustomers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final android.app.AlertDialog alert = new android.app.AlertDialog.Builder(getActivity()).create();
                LayoutInflater lf = LayoutInflater.from(getActivity());
                View view = lf.inflate(R.layout.sync_customer_alert, null);
                alert.setView(view);
                alert.setCancelable(false);
                alert.setTitle("Select Beat To Sync Customers");

                Button btn_Cancel = view.findViewById(R.id.btn_Cancel);
                Button btn_Sync = view.findViewById(R.id.btn_Sync);

                CustomSearchableSpinner selectBeatsSpinner = view.findViewById(R.id.selectBeatsSpinner);
                selectBeatsSpinner.setTitle("Select Beats");

                //load bits
                loadBeatsData(selectBeatsSpinner);

                //recreate activity ehtn clik on retry
                btn_Cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        alert.dismiss();
                    }
                });

                //go for sync
                btn_Sync.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try{
                            if(selectedBits != null){

                                //save selected bit in shared preference
                                Bits bits = selectedBits;
                                settingsMain.setTodaysBits(bits);

                                Log.d("clicked on bit ", "" + selectedBits.getBitId());
                                getCustomersData(selectedBits);
                            }
                        }catch (Exception e ){
                            e.printStackTrace();
                        }


                    }
                });

                selectBeatsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        try {
                            //selectBeatsSpinner.isSpinnerDialogOpen = false;
                            selectedBits = bitsList.get(position);
                            Log.d("selected bit ", "" + selectedBits.getBitId());

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                });

                alert.show();
            }
        });
        
        return view;
    }

    private void initView() {
        try{
            btn_SyncCustomers = view.findViewById(R.id.btn_SyncCustomers);
            btn_SyncProducts = view.findViewById(R.id.btn_SyncProducts);
            txtSyncStatus = view.findViewById(R.id.txtSyncStatus);
            txtSyncStatus.setVisibility(View.GONE);
            settingsMain = new SettingsMain(getActivity());
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    //get all product slist by last updated date
    private void getProductsSyncedData() {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("salesman_id", settingsMain.getUserLogin());

                //get last record of synced products
                ProductsSyncedOn productsSyncedOn = ProductsSyncedOnDAO.open(getActivity()).getLastInsertedRecord();

                if(productsSyncedOn != null){
                    params.put("last_updated_date", productsSyncedOn.getSyncedOnDate());
                }else{
                    params.put("last_updated_date", "");
                }


            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_PRODUCTS_SYNCED_DATA, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try{
                        if(response.length() > 0){
                            Log.d("GET_PRODUCTS_SYNCED_DAT", response.toString());
                            if(response.getBoolean("success")){

                                //   noCustomersFound.setVisibility(View.GONE);
                                if(response.getBoolean("isProductsFound")){
                                    JSONArray productsList = response.getJSONObject("data").getJSONArray("products");

                                    Products products = null;

                                    boolean isAllRecordInserted = false;
                                    StringBuffer statusText = new StringBuffer();
                                    statusText.append("Product Sync Completed");
                                    statusText.append("\n");

                                    //DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());
                                    SQLiteDatabase sqLiteDatabase = DatabaseHandler.getHelper(getActivity()).getWritableDatabase();
                                   // sqLiteDatabase.close();

                                    sqLiteDatabase.beginTransaction();

                                    try{

                                        for(int i=0; i<productsList.length();i++) {

                                            Log.d("productsList at " + i, productsList.get(i).toString());
                                            JSONObject prodObj = productsList.getJSONObject(i);

                                            products = new Products();
                                            products.setId(prodObj.getInt("id"));
                                            products.setProdName(prodObj.getString("name"));
                                            products.setProdMRP((float) prodObj.getDouble("mrp"));
                                            products.setProdCategory(prodObj.getInt("category_id"));
                                         //   if(!String.valueOf(prodObj.getInt("subcategory_id")).equals("null")){
                                           // products.setProdSubCategory(prodObj.getInt("subcategory_id"));

                                           // if(!String.valueOf(prodObj.getInt("subcategory_id")).equals("null")) {
                                                // String subcategory= String.valueOf(prodObj.getInt("subcategory_id"));
                                                //  if(subcategory!=null) {
                                              //  products.setProdSubCategory(prodObj.getInt("subcategory_id"));
                                           // if(!prodObj.isNull(String.valueOf(prodObj.getInt("subcategory_id")))) {
                                              //  products.setProdSubCategory(prodObj.getInt("subcategory_id"));
                                          //  }

                                            //   }
                                            //}else{
                                              //  products.setProdSubCategory(0);
                                           // }
                                          //  }

                                                //unit wise prices and
                                            products.setUnitSellPrice(prodObj.getInt("unit_price"));
                                            products.setDozenSellPrice(prodObj.getInt("dozen_price"));
                                            products.setCaseSellPrice(prodObj.getInt("case_price"));
                                            products.setNoOfProductsInCase(prodObj.getInt("case_size"));
                                            products.setProdQtyUnit("unit");
                                            products.setItemCode(prodObj.getInt("item_code"));
                                                //extra fields
                                            products.setTaxMethod(prodObj.getInt("tax_method"));
                                            products.setIGSTTaxRate(prodObj.getDouble("gst_rate"));
                                            ProductsDAO.open(getActivity()).createProduct(products);

                                        }

                                        statusText.append("Total Products Sync : " + productsList.length());
                                        statusText.append("\n");

                                        //load categories
                                        if(response.getBoolean("isCategoryFound")){

                                            //delete all categories
                                            ProdCategoryDAO.open(getActivity()).deleteCategories();

                                            JSONArray categoryList = response.getJSONObject("data").getJSONArray("categories");

                                            ProdCategory prodCategory = null;

                                            for(int j=0;j<categoryList.length();j++){

                                                Log.d("categoryList at " + j, categoryList.get(j).toString());
                                                JSONObject catObj = categoryList.getJSONObject(j);


                                                prodCategory = new ProdCategory();
                                                prodCategory.setId(catObj.getInt("id"));
                                                prodCategory.setProdCategoryName(catObj.getString("name"));

                                                ProdCategoryDAO.open(getActivity()).insertCategory(prodCategory);

                                            }

                                            statusText.append("Total Products Categories Sync : " + categoryList.length());
                                            statusText.append("\n");

                                        }

                                        sqLiteDatabase.setTransactionSuccessful();
                                        sqLiteDatabase.endTransaction();

                                        ProductsSyncedOn productsSyncedOn = new ProductsSyncedOn();
                                        productsSyncedOn.setSyncedOnDate(Utils.getDate("yyyy-MM-dd HH:mm:ss"));
                                        ProductsSyncedOnDAO.open(getActivity()).insert(productsSyncedOn);


                                        statusText.append("\n");
                                        txtSyncStatus.setVisibility(View.VISIBLE);
                                        txtSyncStatus.setText("" + statusText.toString());

                                    }catch (Exception e){
                                        Toast.makeText(getActivity(), "Something Went wrong.. Please Update Product Again", Toast.LENGTH_SHORT).show();
                                        isAllRecordInserted = false;
                                        e.printStackTrace();
                                    }

                                }else{   // if no product
                                    Toast.makeText(getActivity(), "Your Product List Is Updated", Toast.LENGTH_SHORT).show();
                                }

                                }else{    //if success is false
                                Toast.makeText(getActivity(), "" + response.getString("message"), Toast.LENGTH_SHORT).show();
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
                    Log.d("GET_PRODUCTS_SYNCED_DAT", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_PRODUCTS_SYNCED_DAT", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });
            SettingsMain.hideDilog();

        }else{
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
            //SettingsMain.hideDilog();
        }
    }

    private void loadBeatsData(final CustomSearchableSpinner selectBeatsSpinner){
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
                                bitsList.clear();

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
                                            bitIdPosition = i;
                                        }
                                    }
                                }

                                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, SpinnerOptions);
                                dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
                                // attaching data adapter
                                selectBeatsSpinner.setAdapter(dataAdapter);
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
          //  SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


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

                                StringBuffer statusText = new StringBuffer();
                                statusText.append("Customers Sync Completed");
                                statusText.append("\n");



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

                                    statusText.append("Total Customers Sync : " + custArray.length());
                                    statusText.append("\n");

                                    txtSyncStatus.setVisibility(View.VISIBLE);
                                    txtSyncStatus.setText(statusText.toString());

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
