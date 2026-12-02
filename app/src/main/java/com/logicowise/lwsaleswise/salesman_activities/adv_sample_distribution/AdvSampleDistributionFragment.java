package com.logicowise.lwsaleswise.salesman_activities.adv_sample_distribution;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemMaterialsAdapter;
import com.logicowise.lwsaleswise.helper.MaterialClickListner;
import com.logicowise.lwsaleswise.pojo.AdvMaterial;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.CustomSearchableSpinner;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class AdvSampleDistributionFragment extends Fragment {


    public AdvSampleDistributionFragment() {
        // Required empty public constructor
    }

    View view;
    SettingsMain settingsMain;

    //ui elements
    CustomSearchableSpinner selectCustomersSpinner;

    ArrayList<Customers> listitems = new ArrayList<>();
    ArrayList<Customers> customersListItems = new ArrayList<>();
    List<String> customersNamesList = new ArrayList<>();

    ArrayList<AdvMaterial> Materialitems = new ArrayList<>();
    ArrayList<AdvMaterial> materialsListItems = new ArrayList<>();
    List<String> materialsNamesList = new ArrayList<>();


    CustomSearchableSpinner selectMaterialSpinner;
    EditText txtMaterialQty;
    Button btnAddToList;
    RecyclerView materialListView;
    Button btnSaveMaterialsList;

    ArrayList<AdvMaterial> distributesMaterialList = new ArrayList<>();

    ItemMaterialsAdapter itemMaterialsAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_adv_sample_distribution, container, false);
        getActivity().setTitle("Material Distribution");

        initView();

        //btn add products to list
        btnAddToList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                AdvMaterial advMaterial = null;

                if(selectMaterialSpinner.getSelectedItemPosition() != 0 && !txtMaterialQty.getText().toString().equals("")
                        && !txtMaterialQty.getText().toString().equals("0") && materialsListItems.size() != 0){

                    try{
                        AdvMaterial getSelectedadvMaterial = materialsListItems.get(selectMaterialSpinner.getSelectedItemPosition()-1);
                        Log.d("getSelectedadvMaterial" , getSelectedadvMaterial.getMaterialName());

                        boolean isMaterialPresent = false;
                        int presentIndex = 0;

                        //check for material already present in list
                        for(int i = 0; i< distributesMaterialList.size(); i++){
                            if(getSelectedadvMaterial.getStockId() == distributesMaterialList.get(i).getStockId()){
                                isMaterialPresent = true;
                                presentIndex = i;
                                Log.d("material matched at ", " " + presentIndex);
                            }
                        }

                        //if present add qty
                        if(isMaterialPresent){

                            double getActQty = distributesMaterialList.get(presentIndex).getQty();
                            distributesMaterialList.get(presentIndex).setQty(getActQty + Double.parseDouble(txtMaterialQty.getText().toString()));

                            showMaterialList(distributesMaterialList);

                        }else{
                            if(getSelectedadvMaterial != null){
                                advMaterial = new AdvMaterial();

                                advMaterial.setMaterialName(getSelectedadvMaterial.getMaterialName());
                                advMaterial.setMaterialId(getSelectedadvMaterial.getMaterialId());
                                advMaterial.setStockId(getSelectedadvMaterial.getStockId());
                                advMaterial.setCategory(getSelectedadvMaterial.getCategory());
                                advMaterial.setQty(Double.parseDouble(txtMaterialQty.getText().toString()));

                                distributesMaterialList.add(advMaterial);
                            }
                        }

                        showMaterialList(distributesMaterialList);

                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }else{
                    Toast.makeText(getActivity(), "Please Select Materials", Toast.LENGTH_SHORT).show();
                }
            }
        });


        //save mater list to server
        btnSaveMaterialsList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    checkForCondition();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        
        return view;
    }

    private void checkForCondition() throws Exception {

        if(distributesMaterialList.size() != 0 && selectCustomersSpinner.getSelectedItemPosition() != 0){
            saveMaterialsDetails(getMaterialsJSONArray(distributesMaterialList), customersListItems.get(selectCustomersSpinner.getSelectedItemPosition()-1));
        }else{
            Toast.makeText(getActivity(), "Please fill all vlaues", Toast.LENGTH_SHORT).show();
        }

    }


    //get jsonArray of materials
    private JSONArray getMaterialsJSONArray(ArrayList<AdvMaterial> distributesMaterialList) throws Exception{
        JSONArray jArray = null;
        jArray = new JSONArray();

        if(!distributesMaterialList.isEmpty()){
            JSONObject jObj;
            for(int i=0;i<distributesMaterialList.size();i++){
                jObj = new JSONObject();
                jObj.put("material_id", distributesMaterialList.get(i).getMaterialId());
                jObj.put("quantity", distributesMaterialList.get(i).getQty());
               // jObj.put("name", distributesMaterialList.get(i).getMaterialName());
                jObj.put("salesman_id", settingsMain.getUserLogin());
                jObj.put("customer_id", customersListItems.get(selectCustomersSpinner.getSelectedItemPosition()-1).getId());
              //  jObj.put("company_id", settingsMain.getSalesPersonCompnyId());

                jArray.put(jObj);
            }
        }
        Log.d("Materials JSONArray", jArray.toString());
        return jArray;
    }

    private void saveMaterialsDetails(JSONArray materialsJsnArray, Customers customerId) {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try{
                params.put("materials", materialsJsnArray);     //materialsJsnArray array
                params.put("customer_id", customerId);   //customer id
                params.put("salesman_id", settingsMain.getUserLogin());   // salesman id
                params.put("company_id", settingsMain.getSalesPersonCompnyId());   // salesman id

                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            }catch (Exception e){
                e.printStackTrace();
            }

            Log.d("entries are", params.toString());

            UrlController.saleswise_post(getActivity(), UrlController.ADD_DISTRIBUTION_MATERIALS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    try{
                        if(response.toString().length() > 0){

                            if(response.getBoolean("success")){
                                Log.d("ADD_DISTRIBUTION_MATERI", response.toString());
                                Toast.makeText(getActivity(), "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                                clearAllData();
                               // Log.d("InvoiceData", invoiceData.toString());
                                //showPrintAlertDailog(invoiceData);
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
                    Log.d("ADD_DISTRIBUTION_MATERI", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("ADD_DISTRIBUTION_MATERI", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("ADD_DISTRIBUTION_MATERI", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        }else{
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }


    private void showMaterialList(ArrayList<AdvMaterial> distributesMateriaList) {

        if(distributesMateriaList.size() != 0){
            itemMaterialsAdapter  = new ItemMaterialsAdapter(getActivity(), distributesMateriaList);
            materialListView.setAdapter(itemMaterialsAdapter);

            clearData();
        }
        itemMaterialsAdapter.setOnItemClickListner(new MaterialClickListner() {
            @Override
            public void onItemClick(AdvMaterial advMaterial) {
                alertToShowQty(advMaterial);
            }
        });

    }

    private void alertToShowQty(final AdvMaterial advMaterial){
        try {

            AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
            LayoutInflater l = LayoutInflater.from(getActivity());
            final View details = l.inflate(R.layout.alert_for_product, null);

            alertDialog.setView(details);   // set view to dialog
            alertDialog.setCancelable(false);

            //find all ids in dialog
            final EditText prodName = (EditText) details.findViewById(R.id.editproductname);
            prodName.setEnabled(false);
            final EditText prodEnteredQuantity = (EditText) details.findViewById(R.id.editproductquantity);

            //set product details to dialog view
            prodName.setText("" + advMaterial.getMaterialName());
            prodEnteredQuantity.setText("" + advMaterial.getQty());

            alertDialog.setPositiveButton(getString(R.string.btn_ok), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    //get quantity and selling price
                    if(!prodEnteredQuantity.getText().toString().equals("") && !prodEnteredQuantity.getText().toString().equals("0")) {
                        //Toast.makeText(getActivity(), "Please enter correct values 1", Toast.LENGTH_SHORT).show();

                        AdvMaterial getSelectedadvMaterial = advMaterial;
                        Log.d("getSelectedadvMaterial" , getSelectedadvMaterial.getMaterialName());

                        boolean isMaterialPresent = false;
                        int presentIndex = 0;

                        //check for material already present in list
                        for(int i = 0; i< distributesMaterialList.size(); i++){
                            if(getSelectedadvMaterial.getStockId() == distributesMaterialList.get(i).getStockId()){
                                isMaterialPresent = true;
                                presentIndex = i;
                                Log.d("material matched at ", " " + presentIndex);
                            }
                        }

                        //if present add qty
                        if(isMaterialPresent){

                            double getActQty = distributesMaterialList.get(presentIndex).getQty();
                            distributesMaterialList.get(presentIndex).setQty(Double.parseDouble(prodEnteredQuantity.getText().toString()));

                            showMaterialList(distributesMaterialList);

                        }
                        
                    }else {
                        Toast.makeText(getActivity(), "Please fill all values", Toast.LENGTH_SHORT).show();
                    }

                    dialog.dismiss();
                }
            });

            alertDialog.setNegativeButton(getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    dialog.dismiss();
                }
            });

            alertDialog.show();
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private void clearData(){
        selectMaterialSpinner.setSelection(0);
       // selectCustomersSpinner.setSelection(0);
        txtMaterialQty.setText("");
    }

    private void initView() {

        settingsMain = new SettingsMain(getActivity());

        selectCustomersSpinner = view.findViewById(R.id.selectCustomersSpinner);
        selectMaterialSpinner = view.findViewById(R.id.selectMaterialSpinner);
        selectCustomersSpinner.setTitle("Select Customer");
        selectMaterialSpinner.setTitle("Select Material");

        txtMaterialQty = view.findViewById(R.id.txtMaterialQty);
        btnAddToList = view.findViewById(R.id.btnAddToList);
        materialListView = view.findViewById(R.id.materialListView);
        btnSaveMaterialsList = view.findViewById(R.id.btnSaveMaterialsList);

        materialListView.setHasFixedSize(true);
        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        materialListView.setLayoutManager(MyLayoutManager);

        getCustomersData();
    }


    private void getCustomersData() {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("salesman_id", settingsMain.getUserLogin());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_MATERIALS_DATA, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.d("Info getCustomers", response.toString());

                    try{
                        if(response.length() > 0){

                            if(response.getBoolean("success")){

                             //   noCustomersFound.setVisibility(View.GONE);
                                if(response.getBoolean("iscustomersFound")){
                                    JSONArray custArray = response.getJSONObject("data").getJSONArray("customers");
                                    loadCustomerData(custArray);
                                }else{

                                }

                                if(response.getBoolean("isMaterialsFound")){
                                    //load materials data list
                                    JSONArray materialArray = response.getJSONObject("data").getJSONArray("materials");
                                    loadMaterialData(materialArray);
                                }else{

                                }

                            }else{    //if success is false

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
                    Log.d("Info", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", errorResponse.toString() + throwable);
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
             SettingsMain.hideDilog();

        }else{
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
            //SettingsMain.hideDilog();
        }
    }

    private void loadMaterialData(JSONArray materialArray) {

        try{
            AdvMaterial advMaterial;
            JSONObject jObj = null;

            Materialitems.clear();
            materialsListItems.clear();
            materialsNamesList.clear();

            materialsNamesList.add("Select Adv Material");

            for(int i=0;i<materialArray.length();i++){
                jObj = materialArray.getJSONObject(i);

                Log.d("advMaterial obj at " + i, jObj.toString());

                advMaterial = new AdvMaterial();

                advMaterial.setStockId(jObj.getInt("st_id"));
                advMaterial.setMaterialId(jObj.getInt("product_id"));
                advMaterial.setMaterialName(jObj.getString("name"));
                advMaterial.setCategory(jObj.getString("category"));
                advMaterial.setQty(jObj.getDouble("qty"));

                materialsNamesList.add(jObj.getString("name"));

                Materialitems.add(advMaterial);
                materialsListItems.add(advMaterial);

                Log.d("","cust added");
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, materialsNamesList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            selectMaterialSpinner.setAdapter(dataAdapter);

        }catch (Exception e){
            e.printStackTrace();
        }


    }

    private void loadCustomerData(JSONArray custArray) {

        try{
            Customers cust;
            JSONObject jObj = null;
            listitems.clear();
            customersListItems.clear();
            customersNamesList.clear();

            customersNamesList.add("Select Customer");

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

                listitems.add(cust);
                customersListItems.add(cust);

                Log.d("","cust added");
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, customersNamesList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            selectCustomersSpinner.setAdapter(dataAdapter);

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void clearAllData(){
        distributesMaterialList.clear();
        selectMaterialSpinner.setSelection(0);
        selectCustomersSpinner.setSelection(0);
        txtMaterialQty.setText("");
        SettingsMain.reload(getActivity(), "AdvSampleDistributionFragment" );
    }


}
