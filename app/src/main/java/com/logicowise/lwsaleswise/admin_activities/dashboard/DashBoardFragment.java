package com.logicowise.lwsaleswise.admin_activities.dashboard;


import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class DashBoardFragment extends Fragment {


    public DashBoardFragment() {
        // Required empty public constructor
    }

    View view;
    SettingsMain settingsMain;
    BarChart chart;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_dash_board, container, false);

        initView();


        
        return view;
    }

    private void initView() {
        settingsMain = new SettingsMain(getActivity());

        chart = view.findViewById(R.id.chart);
        getDashBoardData();

        if(SettingsMain.isConnectingToInternet(getActivity())){
            Utils.syncPayments(getActivity(),  0, "");
        }
    }

    private void getDashBoardData() {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("admin_d", settingsMain.getUserLogin());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_SALES_DATA_DASHBOARD, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("GET_SALES_DATA_DASHBOAR", response.toString());

                    try{
                        if(response.length() > 0){

                            if(response.getBoolean("success")){

                                drawBarChart(response.getJSONObject("data").getJSONArray("sale_data"));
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
                    SettingsMain.hideDilog();
                    Log.d("GET_SALES_DATA_DASHBOAR", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_SALES_DATA_DASHBOAR", errorResponse.toString() + throwable);
                     SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("GET_SALES_DATA_DASHBOAR", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        }else{
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
            //SettingsMain.hideDilog();
        }
    }

    private void drawBarChart(JSONArray saleData) {

        try{

            ArrayList<BarDataSet> dataSets = null;

            ArrayList<BarEntry> valueSet1 = new ArrayList<>();
            ArrayList<BarEntry> valueSet2 = new ArrayList<>();
            //x axis entries
            ArrayList<String> xAxis = new ArrayList<>();


            Log.d("saleData length", "" + saleData.length());
            for(int i=0;i<saleData.length();i++){

                JSONObject dataObj = saleData.getJSONObject(i);
                Log.d("dataObj at" + i, dataObj.toString());

                //add first entrie
                BarEntry v1e1 = new BarEntry(Utils.round((float) dataObj.getDouble("tax1"),2), i);
                valueSet1.add(v1e1);

                //add recond entries
                BarEntry v2e1 = new BarEntry(Utils.round((float) dataObj.getDouble("sales"),2), i);
                valueSet2.add(v2e1);

                xAxis.add("" + dataObj.getString("month"));
            }

            BarDataSet barDataSet1 = new BarDataSet(valueSet1, "Total Sale Tax");
            barDataSet1.setColor(Color.rgb(219, 127, 41));

            BarDataSet barDataSet2 = new BarDataSet(valueSet2, "Total Sale");
            barDataSet2.setColor(Color.rgb(24, 230, 83));

            dataSets = new ArrayList<>();
            dataSets.add(barDataSet1);
            dataSets.add(barDataSet2);



            //st values to bardata
            BarData data = new BarData(xAxis,dataSets);
            chart.setData(data);
            chart.setDescription("Overview Chart");
            chart.animateXY(2000, 2000);
            chart.invalidate();

        }catch (Exception e){
            e.printStackTrace();
        }



    }

}
