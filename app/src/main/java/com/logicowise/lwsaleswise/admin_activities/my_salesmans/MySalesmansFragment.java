package com.logicowise.lwsaleswise.admin_activities.my_salesmans;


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
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemSalesmansAdapter;
import com.logicowise.lwsaleswise.helper.SalesmansItemClickListner;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.pojo.SalesmansCurrLocation;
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
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

/**
 * A simple {@link Fragment} subclass.
 */
public class MySalesmansFragment extends Fragment {


    public MySalesmansFragment() {
        // Required empty public constructor
    }

    //ui elements
    View view;
    SettingsMain settingsMain;
    TextView txtError;
    RecyclerView salesmanListView;
    private ProgressBar progressBar;
    AutoCompleteTextView searchSalesman;
    List<String> salesmanEmailList = new ArrayList<>();
    ArrayList<Salesmans> listItems = new ArrayList<>();
    ArrayList<Salesmans> salesmansArrayList = new ArrayList<Salesmans>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_my_salesmans, container, false);
        getActivity().setTitle("My Salesmans");

        initView();
        
        return view;
    }

    private void initView() {

        settingsMain = new SettingsMain(getActivity());

        salesmanListView = view.findViewById(R.id.salesmanListView);
        salesmanListView.setHasFixedSize(true);
        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        salesmanListView.setLayoutManager(MyLayoutManager);

        progressBar = view.findViewById(R.id.pb_print_web_page_progress_bar);

        txtError = view.findViewById(R.id.txtError);
        txtError.setVisibility(View.GONE);

        searchSalesman = view.findViewById(R.id.searchSalesman);


        //get salesmans list
        getSalesmansList();

        //onclik listner of autocomplete textview
        searchSalesman.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                try {
                    final int index = salesmanEmailList.indexOf(searchSalesman.getText().toString());
                    Salesmans getSalesmans = listItems.get(index);
                    salesmansArrayList.clear();
                    salesmansArrayList.add(getSalesmans);
                    showSalesmanList(salesmansArrayList);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });


        //add on text chnaged listner of textview
        searchSalesman.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                salesmansArrayList.clear();

                for(int i=0;i< listItems.size();i++){
                    salesmansArrayList.add(listItems.get(i));
                }
                showSalesmanList(salesmansArrayList);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


    }

    //get salesmans list
    private void getSalesmansList() {

        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("user_type", settingsMain.getUserType());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_SALESMANS, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_SALESMANS ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    JSONArray salesmansList = response.getJSONObject("data").getJSONArray("salesmans");
                                    Log.d("salesmansList size ", "" + salesmansList.length());

                                    Salesmans salesmans = null;
                                    salesmanEmailList.clear();
                                    salesmansArrayList.clear();
                                    listItems.clear();


                                    for (int i = 0; i < salesmansList.length(); i++) {
                                        JSONObject salesmanObj = salesmansList.getJSONObject(i);
                                        Log.d("salesmanObj at " + i, salesmanObj.toString());

                                        salesmans = new Salesmans();
                                        salesmans.setId(salesmanObj.getInt("id"));
                                        salesmans.setSalesmanName(salesmanObj.getString("fname") + " " + salesmanObj.getString("lname"));    //start date

                                        salesmans.setEmail(salesmanObj.getString("email"));
                                        salesmanEmailList.add(salesmanObj.getString("email"));

                                        if(salesmanObj.getInt("login_status") == 0){
                                            salesmans.setLoginStatus("Logged Out");
                                        }else{
                                            salesmans.setLoginStatus("Logged In");
                                        }

                                        salesmansArrayList.add(salesmans);
                                        listItems.add(salesmans);
                                    }
                                    salesmanListView.setVisibility(View.VISIBLE);
                                    txtError.setVisibility(View.GONE);
                                    showSalesmanList(salesmansArrayList);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                                salesmanListView.setVisibility(View.GONE);
                                txtError.setVisibility(View.VISIBLE);
                                txtError.setText("" + "No salesman found");
                                Toast.makeText(getActivity(), "No salesman found", Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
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
                    Log.d("GET_SALESMANS", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("GET_SALESMANS", String.valueOf(throwable instanceof ConnectTimeoutException));
                }
            });
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


    public void showSalesmanList(ArrayList<Salesmans> data) {
        ItemSalesmansAdapter itemSalesmansAdapter = new ItemSalesmansAdapter(getActivity(), data);

        if (data.size() > 0 & salesmanListView != null) {
            Log.d("item size", "" + data.size());
            salesmanListView.setAdapter(itemSalesmansAdapter);
        }

        itemSalesmansAdapter.setOnItemClickListner(new SalesmansItemClickListner() {
            @Override
            public void onItemClick(Salesmans salesmans, int clickedOn) {   // clicked on : 0 for location and  1 for routes

                try{
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(1);
                   // Toast.makeText(getActivity(), "cliked on " + salesmans.getSalesmanName() + clickedOn, Toast.LENGTH_SHORT).show();

                    if(clickedOn == 0){    //for location
                        getSalesmanCurrentLocation(salesmans);
                    }else{   //for routes
                        getSalesmansRoutes(salesmans);
                    }

                    progressBar.setVisibility(View.GONE);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, salesmanEmailList);
        searchSalesman.setAdapter(adapter);

    }


    private void getSalesmanCurrentLocation(final Salesmans salesmans) {

        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("salesman_id", salesmans.getId());

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_SALESMANS_CURR_LOCATION, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_SALESMANS_CURR_LOCA", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    //0 for not logged in
                                    //1 for lgged in
                                    JSONObject salesmanCurrObj = response.getJSONObject("data").getJSONObject("salesmans");
                                    Log.d("salesmanCurrArray", salesmanCurrObj.toString());

                                    SalesmansCurrLocation salesmansCurrLocation = null;

                                    if(salesmanCurrObj != null){
                                        salesmansCurrLocation = new SalesmansCurrLocation();

                                        salesmansCurrLocation.setId(salesmanCurrObj.getInt("id"));
                                        salesmansCurrLocation.setSalesmanId(salesmanCurrObj.getInt("salesman_id"));
                                        salesmansCurrLocation.setDate(salesmanCurrObj.getString("date"));
                                        salesmansCurrLocation.setLat(salesmanCurrObj.getDouble("latitude"));
                                        salesmansCurrLocation.setLng(salesmanCurrObj.getDouble("longitude"));

                                        if(salesmanCurrObj.getInt("status") == 0){
                                            salesmansCurrLocation.setStatus("Logged In");
                                        }else{
                                            salesmansCurrLocation.setStatus("Logged Out");
                                        }
                                    }

                                    Intent intent= new Intent(getActivity(), SalesmanLocationActivity.class);
                                    intent.putExtra("salesmansCurrLocation", (Serializable) salesmansCurrLocation);
                                    intent.putExtra("salesmansData", (Serializable) salesmans);
                                    startActivity(intent);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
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
                    Log.d("GET_SALESMANS_CURR_LO", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("GET_SALESMANS_CURR_LO", String.valueOf(throwable instanceof ConnectTimeoutException));
                }
            });
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }

    public void getSalesmansRoutes(Salesmans salesmans) {
        try{   //call lroutes activity
            /*Intent intent = new Intent(getActivity(), SalesmanDisplayRoutesActivity.class);
            intent.putExtra("salesmansData", (Serializable) salesmans);
            startActivity(intent);*/

            replaceFragment(new SalesmanRoutesFragment(), "SalesmanRoutesFragment", salesmans);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public void replaceFragment(Fragment someFragment, String tag, Salesmans salesmans) {

        FragmentManager fm = getActivity().getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);
        Fragment fragment2 = fm.findFragmentById(R.id.frameContainer);

        if (fragment != fragment2) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(R.anim.right_enter, R.anim.left_out, R.anim.left_enter, R.anim.right_out);
            transaction.replace(R.id.frameContainer, someFragment, tag);
            transaction.addToBackStack(tag);

            Bundle args = new Bundle();
            args.putSerializable("salesmansData", (Serializable) salesmans);
            args.putInt(Utils.SALESMAN_ROUTE_KEY, Utils.ADMIN_VALUE);
            someFragment.setArguments(args);

            transaction.commit();
        }
    }

}
