package com.logicowise.lwsaleswise.admin_activities.my_salesmans;


import android.app.DatePickerDialog;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.widget.NestedScrollView;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;
import com.logicowise.lwsaleswise.GPXio.GPXImporter;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemSalesmanRoutesAdapter;
import com.logicowise.lwsaleswise.helper.SalesmanRouteItemClickListner;
import com.logicowise.lwsaleswise.locations.ApproximateLocation;
import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

/**
 * A simple {@link Fragment} subclass.
 */
public class SalesmanRoutesFragment extends Fragment {


    public SalesmanRoutesFragment() {
        // Required empty public constructor
    }

    View view;
    //ui elements
    RecyclerView routesListView;
    SettingsMain settingsMain;
    TextView txtError;
    private ProgressBar progressBar;
    Intent intent = null;

    ArrayList<SalesmanRoutes> salesmanRoutesArrayList = new ArrayList<SalesmanRoutes>();
    ItemSalesmanRoutesAdapter itemSalesmanRoutesAdapter;

    NestedScrollView scrollView;
    boolean isLoading = false, hasNextPage = false;
    int currentPage = 1, nextPage = 1, totalPage = 0;
    Salesmans salesmansData = null;
    int callFrom = 0;

    //date filter
    TextView from_date, to_date;
    CheckBox check_date_btn;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;
    private SimpleDateFormat dateFormatter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_my_routes, container, false);
        getActivity().setTitle("Salesman Routes");

        initView();

        //load more function
        scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if ((scrollY >= (v.getChildAt(v.getChildCount() - 1).getMeasuredHeight() - v.getMeasuredHeight())) &&
                        scrollY > oldScrollY) {

                    try{
                        if (hasNextPage) {
                            if (!isLoading) {
                                isLoading = true;
                                progressBar.setVisibility(View.VISIBLE);
                                loadRoutesLoadMore(salesmansData);
                                Log.d("heeeeeeelo", nextPage + "==" + totalPage);
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                        }
                    }catch(Exception e){
                        e.printStackTrace();
                    }

                }
            }
        });


        //form date oncli
        from_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fromDatePickerDialog.show();
            }
        });

        //to date on click
        to_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toDatePickerDialog.show();
            }
        });

        check_date_btn.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
               // if (check_date_btn.isChecked()) {
                    loadRoutesList(salesmansData);   //salesman data comes from only from  admin
               // } else {

                //}
            }
        });

        return view;
    }

    //find all ids
    private void initView() {

        dateFormatter = new SimpleDateFormat("dd-MM-yyyy");
        settingsMain = new SettingsMain(getActivity());
        routesListView = view.findViewById(R.id.routesListView);
        routesListView.setHasFixedSize(true);
        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        routesListView.setLayoutManager(MyLayoutManager);
        progressBar = view.findViewById(R.id.pb_print_web_page_progress_bar);
        scrollView = view.findViewById(R.id.scrollView);
        check_date_btn = view.findViewById(R.id.check_date_btn);

        txtError = view.findViewById(R.id.txtError);
        txtError.setVisibility(View.GONE);

        from_date = view.findViewById(R.id.from_date);
        to_date = view.findViewById(R.id.to_date);

        //set date to todate and fromdate
        Calendar c = Calendar.getInstance();
        String data = dateFormatter.format(c.getTime());
        to_date.setText(data);
        c.add(Calendar.DAY_OF_MONTH, -1);
        from_date.setText(dateFormatter.format(c.getTime()));

        //open datepicker dialog
        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                from_date.setText(dateFormatter.format(newDate.getTime()));
            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

        toDatePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                to_date.setText(dateFormatter.format(newDate.getTime()));
                //call route list
                loadRoutesList(salesmansData);   //salesman data comes from only from  admin
            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));


        //check call from its from admin or salesman
        callFrom = getArguments().getInt(Utils.SALESMAN_ROUTE_KEY);
        Log.d("SALESMAN_ROUTE_KEY", "" + callFrom);

        if(callFrom == Utils.ADMIN_VALUE){  // if calls from admin
            salesmansData = (Salesmans) getArguments().getSerializable("salesmansData");
            Log.d("salesmansData" , salesmansData.getId() + " " + salesmansData.getSalesmanName());
        }else{   //if calls from salesman

        }

        // load initial list of salesmans
        loadRoutesList(salesmansData);   //salesman data comes from only from  admin
    }

    //load list of salemsan
    private void loadRoutesList(Salesmans salesmans) {
        if (SettingsMain.isConnectingToInternet(getActivity())) {

            isLoading = false;
            hasNextPage = false;
            currentPage = 1;
            nextPage = 1;
            totalPage = 0;

            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());

                if(callFrom == Utils.ADMIN_VALUE){   //if calls from admin
                    params.put("salesman_id", salesmans.getId());
                }else{   //pass salesman id
                    params.put("salesman_id", settingsMain.getUserLogin());
                }

                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("page", nextPage);

                if (check_date_btn.isChecked()) {
                    params.put("fromDate", Utils.getDateInFormat(from_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                    params.put("toDate", Utils.getDateInFormat(to_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                }else{
                    params.put("fromDate", "");
                    params.put("toDate", "");
                }



            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.SALESMAN_ROUTES, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("SALESMAN_ROUTES ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    JSONArray routesList = response.getJSONObject("data").getJSONArray("routes");
                                    Log.d("routesList size ", "" + routesList.length());

                                    int countOfNews = routesList.length();
                                    Log.d("countOfRoutes" , "" +  countOfNews);

                                    if(countOfNews < 10){
                                        hasNextPage = false;
                                    }else{
                                        hasNextPage = true;
                                        currentPage ++;
                                        nextPage = currentPage;
                                        Log.d("nextPage " , "" +  nextPage);
                                    }

                                    SalesmanRoutes salesmanRoutes = null;
                                    salesmanRoutesArrayList.clear();

                                    for (int i = 0; i < routesList.length(); i++) {
                                        JSONObject routeObj = routesList.getJSONObject(i);
                                        Log.d("routeObj at " + i, routeObj.toString());

                                        salesmanRoutes = new SalesmanRoutes();
                                        salesmanRoutes.setRouteId(routeObj.getInt("id"));
                                        salesmanRoutes.setRouteDate(routeObj.getString("route_date"));    //end point date
                                        salesmanRoutes.setStartDate(routeObj.getString("start_time"));    //start date
                                        salesmanRoutes.setRouteInfo(routeObj.getString("route_info"));
                                        salesmanRoutes.setStartAddress(routeObj.getString("start_address"));
                                        salesmanRoutes.setLastAddress(routeObj.getString("end_address"));

                                        salesmanRoutesArrayList.add(salesmanRoutes);
                                    }
                                    routesListView.setVisibility(View.VISIBLE);
                                    txtError.setVisibility(View.GONE);
                                    showRoutesList(salesmanRoutesArrayList);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                                routesListView.setVisibility(View.GONE);
                                txtError.setVisibility(View.VISIBLE);
                                txtError.setText("" + response.get("message").toString());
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
                    Log.d("SALESMAN_ROUTES", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("SALESMAN_ROUTES", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Log.d("SALESMAN_ROUTES", responseString);
                }
            });
        } else {
            //SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }

    //route list
    public void showRoutesList(ArrayList<SalesmanRoutes> data) {
        itemSalesmanRoutesAdapter = new ItemSalesmanRoutesAdapter(getActivity(), data);

        if (data.size() > 0 & routesListView != null) {
            Log.d("item size", "" + data.size());
            routesListView.setAdapter(itemSalesmanRoutesAdapter);
        }

        itemSalesmanRoutesAdapter.setOnItemClickListner(new SalesmanRouteItemClickListner() {
            @Override
            public void onItemClick(SalesmanRoutes salesmanRoutes) {

                try {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(1);
                    //  Toast.makeText(getActivity(), "clicked on " + salesmanRoutes.getRouteId(), Toast.LENGTH_SHORT).show();
                    String GPXContent = salesmanRoutes.getRouteInfo();
                    InputStream inputStream = null;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                        inputStream = new ByteArrayInputStream(GPXContent.getBytes(StandardCharsets.UTF_8));
                    } else {
                        inputStream = new ByteArrayInputStream(GPXContent.getBytes(Charset.forName("UTF-8")));
                    }
                    //  Log.d("input stream content ", "" + inputStream);
                    List<ApproximateLocation> approxLocations = GPXImporter.importGPXFile(inputStream);
                    // approxLocations.clear();

                    Log.d("approxLocations size ", "" + approxLocations.size());
                    Log.d("route ", "" + salesmanRoutes.getRouteInfo());

                    ArrayList<LatLng> approxLatLong = new ArrayList();

                    for (Location location : approxLocations) {
                        approxLatLong.add(new LatLng(location.getLatitude(), location.getLongitude()));
                    }

                    progressBar.setVisibility(View.GONE);
                    Intent intent = new Intent(getActivity(), MyRouteActivity.class);
                    intent.putParcelableArrayListExtra("locations", approxLatLong);
                    startActivity(intent);

                    /*Log.d("approxLatLong size " ,  "" + approxLatLong.size());
                    for(int i=0;i<approxLatLong.size();i++){
                        Log.d("approxLatLong at " + i, approxLatLong.get(i).latitude +  " " + approxLatLong.get(i).longitude);
                    }*/
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void loadRoutesLoadMore(Salesmans salesmans) {
        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                if(callFrom == Utils.ADMIN_VALUE){
                    params.put("salesman_id", salesmans.getId());
                }else{
                    params.put("salesman_id", settingsMain.getUserLogin());
                }
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("page", nextPage);

                if (check_date_btn.isChecked()) {
                    params.put("fromDate", Utils.getDateInFormat(from_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                    params.put("toDate", Utils.getDateInFormat(to_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                }else{
                    params.put("fromDate", "");
                    params.put("toDate", "");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.SALESMAN_ROUTES, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("SALESMAN_ROUTES ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    JSONArray routesList = response.getJSONObject("data").getJSONArray("routes");
                                    Log.d("routesList size ", "" + routesList.length());

                                    int countOfNews = routesList.length();
                                    Log.d("countOfRoutes" , "" +  countOfNews);

                                    if(countOfNews < 10){
                                        hasNextPage = false;
                                    }else{
                                        hasNextPage = true;
                                        currentPage ++;
                                        nextPage = currentPage;
                                        Log.d("nextPage " , "" +  nextPage);
                                    }

                                    SalesmanRoutes salesmanRoutes = null;
                                    //salesmanRoutesArrayList.clear();

                                    for (int i = 0; i < routesList.length(); i++) {
                                        JSONObject routeObj = routesList.getJSONObject(i);
                                        Log.d("routeObj at " + i, routeObj.toString());

                                        salesmanRoutes = new SalesmanRoutes();
                                        salesmanRoutes.setRouteId(routeObj.getInt("id"));
                                        salesmanRoutes.setRouteDate(routeObj.getString("route_date"));    //end point date
                                        salesmanRoutes.setStartDate(routeObj.getString("start_time"));    //start date
                                        salesmanRoutes.setRouteInfo(routeObj.getString("route_info"));
                                        salesmanRoutes.setStartAddress(routeObj.getString("start_address"));
                                        salesmanRoutes.setLastAddress(routeObj.getString("end_address"));

                                        salesmanRoutesArrayList.add(salesmanRoutes);
                                    }

                                    routesListView.setAdapter(itemSalesmanRoutesAdapter);
                                    itemSalesmanRoutesAdapter.notifyDataSetChanged();


                                    //routesListView.setVisibility(View.VISIBLE);
                                    //txtError.setVisibility(View.GONE);
                                    //showRoutesList(salesmanRoutesArrayList);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                              //  routesListView.setVisibility(View.GONE);
                              //  txtError.setVisibility(View.VISIBLE);
                              //  txtError.setText("" + response.get("message").toString());
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                            progressBar.setVisibility(View.GONE);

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
                    Log.d("SALESMAN_ROUTES", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("SALESMAN_ROUTES", String.valueOf(throwable instanceof ConnectTimeoutException));
                    //Log.d("SALESMAN_ROUTES", responseString);
                }
            });
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }



}
