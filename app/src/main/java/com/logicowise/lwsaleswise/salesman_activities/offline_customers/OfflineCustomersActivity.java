package com.logicowise.lwsaleswise.salesman_activities.offline_customers;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemCustomersAdapter;
import com.logicowise.lwsaleswise.dbmodel.CustomersDAO;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.salesman_activities.offline_orders.OfflinePlaceOrderActivity;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.ArrayList;
import java.util.List;

public class OfflineCustomersActivity extends AppCompatActivity {

    //layout elements
    AutoCompleteTextView searchCustomers;
    RecyclerView customersRecyclerView;
    TextView noCustomersFound;

    //customer elements
    ItemCustomersAdapter itemCustomersAdapter;
    List<Customers> customersList;
    ArrayList<Customers> allCustomersData = new ArrayList<>();
    List<String> customersNamesList = new ArrayList<>();
    SettingsMain settingsMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_customers);

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        initView();

        //onclik listner of autocomplete textview
        searchCustomers.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                try {
                    final int index = customersNamesList.indexOf(searchCustomers.getText().toString());
                    Customers getCustomers = allCustomersData.get(index);
                    customersList.clear();
                    customersList.add(getCustomers);
                    showCustomerList((ArrayList<Customers>) customersList, customersNamesList);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });


        //add on text chnaged listner of textview
        searchCustomers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                customersList.clear();

                for(int i=0;i< allCustomersData.size();i++){
                    customersList.add(allCustomersData.get(i));
                }
                showCustomerList((ArrayList<Customers>) customersList, customersNamesList);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


    }

    private void initView() {

        searchCustomers = findViewById(R.id.searchCustomers);
        customersRecyclerView = findViewById(R.id.recyclerView);

        customersRecyclerView.setHasFixedSize(true);
        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(OfflineCustomersActivity.this);
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        customersRecyclerView.setLayoutManager(MyLayoutManager);

        settingsMain = new SettingsMain(OfflineCustomersActivity.this);

        noCustomersFound = findViewById(R.id.noCustomersFound);

        customersList = new ArrayList<>();
        loadCustomerList();


    }

    private void loadCustomerList() {

        customersList.clear();
        customersNamesList.clear();
        customersList = CustomersDAO.open(OfflineCustomersActivity.this).getAllCustomers( settingsMain.getSalesPersonCompnyId(),
                settingsMain.getUserLogin(),"");

        for(int i=0;i<customersList.size();i++){
            allCustomersData.add(customersList.get(i));
            customersNamesList.add(customersList.get(i).getId() + " " + customersList.get(i).getBusinessName());
        }

        showCustomerList((ArrayList<Customers>) customersList, customersNamesList);

    }


    private void showCustomerList(ArrayList<Customers> data, List<String> customersNamesList){
        //show and set lists to adapter
        if(SettingsMain.isConnectingToInternet(OfflineCustomersActivity.this)){
            itemCustomersAdapter = new ItemCustomersAdapter(OfflineCustomersActivity.this, data, Utils.ONLINE_VALUE);
        }else{
            itemCustomersAdapter = new ItemCustomersAdapter(OfflineCustomersActivity.this, data,Utils.OFFLINE_VALUE);
        }

        if (data.size() > 0 & customersRecyclerView != null) {
            Log.d("customer list size " , ""+ data.size());
            customersRecyclerView.setAdapter(itemCustomersAdapter);
        }

        itemCustomersAdapter.setOnItemClickListner(new CustomerItemClickListner() {
            @Override
            public void onItemClick(Customers customers, String clickOnType) {
                Log.d("clickOnType" , clickOnType);
                if(clickOnType.equals("takeOrder")){
                    //for orders
                    Log.d("clicked on " , customers.getName());
                    Intent intent = new Intent(OfflineCustomersActivity.this, OfflinePlaceOrderActivity.class);
                    intent.putExtra(Utils.CUSTOMER_ID ,customers.getId());
                    intent.putExtra(Utils.INVOICE_KEY,Utils.CREATE_INVOICE_VALUE);    //call from create invoice
                    startActivity(intent);
                }

            }
        });


        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(OfflineCustomersActivity.this,
                android.R.layout.simple_dropdown_item_1line, customersNamesList);
        searchCustomers.setAdapter(adapter);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                //Write your logic here
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

}
