package com.logicowise.lwsaleswise.admin_activities.my_customers;


import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemCustomersAdapter;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.home.FragmentHome;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class MyCustomersFragment extends Fragment {


    public MyCustomersFragment() {
        // Required empty public constructor
    }
    View view;
    AutoCompleteTextView searchCustomers;
    RecyclerView recyclerView;
    SettingsMain settingsMain;
    TextView noCustomersFound;

    //customers list

    ArrayList<Customers> listitems = new ArrayList<>();
    ArrayList<Customers> customersListItems = new ArrayList<>();
    List<String> customersNamesList = new ArrayList<>();
    ItemCustomersAdapter itemCustomersAdapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_my_customers, container, false);
        getActivity().setTitle("My Customers");

        //initiate all ids and values
        initView();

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

    //initiate all ids and values
    private void initView() {
        searchCustomers = view.findViewById(R.id.searchCustomers);
        recyclerView = view.findViewById(R.id.recyclerView);
        noCustomersFound = view.findViewById(R.id.noCustomersFound);
        recyclerView.setHasFixedSize(true);
        settingsMain = new SettingsMain(getActivity());

        final LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(linearLayoutManager);

        getCustomersData();

    }


    //get customers by company id
    private void getCustomersData() {

        if(SettingsMain.isConnectingToInternet(getActivity())){
              SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_CUSTOMERS_BY_COMPANY_ID, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    // SettingsMain.hideDilog();
                    Log.d("GET_CUSTOMERS_BY_COMPAN", response.toString());

                    try{
                        if(response.length() > 0){

                            if(response.getBoolean("success")){
                                recyclerView.setVisibility(View.VISIBLE);
                                noCustomersFound.setVisibility(View.GONE);

                                JSONArray custArray = response.getJSONObject("data").getJSONArray("customers");
                                Customers cust;
                                JSONObject jObj = null;
                                listitems.clear();
                                customersListItems.clear();
                                customersNamesList.clear();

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
                                    LatLng latLng = new LatLng(jObj.getDouble("latitude"), jObj.getDouble("longitude"));
                                    cust.setLatLng(latLng);

                                    customersNamesList.add(jObj.getInt("id") + " " +jObj.getString("business_name"));

                                    listitems.add(cust);
                                    customersListItems.add(cust);

                                    Log.d("","cust added");
                                }

                                //show customer lists
                                showCustomerList(customersListItems);

                            }else{    //if success is false
                                recyclerView.setVisibility(View.GONE);
                                noCustomersFound.setVisibility(View.VISIBLE);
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
                    Log.d("GET_CUSTOMERS_BY_COMPAN", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_CUSTOMERS_BY_COMPAN", errorResponse.toString() + throwable);
                     SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("GET_CUSTOMERS_BY_COMPAN", responseString.toString() + throwable);
                     SettingsMain.hideDilog();
                }


            });

        }else{
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
            //SettingsMain.hideDilog();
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
                try{
                    if(clickOnType.equals("direction")){
                        //for direction
                        Intent intent = new Intent(getActivity(), ShowCustomerRouteActivity.class);
                        intent.putExtra("cust_latlng", customers.getLatLng());
                        startActivity(intent);

                    }else if(clickOnType.equals("takeOrder")){
                        //for orders
                        Log.d("clicked on " , customers.getName());
                        Intent intent = new Intent(getActivity(), PlaceOrdersActivity.class);
                        intent.putExtra(Utils.CUSTOMER_ID ,customers.getId());
                        intent.putExtra(Utils.INVOICE_KEY,Utils.CREATE_INVOICE_VALUE);    //call from create invoice
                        startActivity(intent);
                    }
                    else if(clickOnType.equals("viewInvoice")){   //view invoice click
                        //for orders
                        Log.d("clicked on " , customers.getName());
                        CustomersInvoicesFragment customersInvoicesFragment = new CustomersInvoicesFragment();
                        Bundle args = new Bundle();
                        args.putInt("customer_info", customers.getId());
                        customersInvoicesFragment.setArguments(args);
                        replaceFragment(customersInvoicesFragment, "CustomersInvoicesFragment");

                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, customersNamesList);
        searchCustomers.setAdapter(adapter);
    }

    public void replaceFragment(Fragment someFragment, String tag) {

        FragmentManager fm = getActivity().getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);
        Fragment fragment2 = fm.findFragmentById(R.id.frameContainer);

        if (fragment != fragment2) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(R.anim.right_enter, R.anim.left_out, R.anim.left_enter, R.anim.right_out);
            transaction.replace(R.id.frameContainer, someFragment, tag);
            transaction.addToBackStack(tag);
            transaction.commit();
        }
    }

}
