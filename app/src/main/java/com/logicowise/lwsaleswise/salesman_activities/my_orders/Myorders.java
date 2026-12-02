package com.logicowise.lwsaleswise.salesman_activities.my_orders;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.InvoiceAdapter;
import com.logicowise.lwsaleswise.adapter.ItemPaymentsAdapter;
import com.logicowise.lwsaleswise.adapter.ItemSaleOrderAdapter;
import com.logicowise.lwsaleswise.admin_activities.salesman_invoices.AddPaymentActivity;
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrdersActivity;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.logicowise.lwsaleswise.utills.WebService1;
import com.logicowise.lwsaleswise.utills.Webservice;
import com.logicowise.lwsaleswise.utills.Words;
import com.logicowise.lwsaleswise.utills.onTaskComplete;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import cz.msebera.android.httpclient.Header;

import static android.widget.Toast.LENGTH_SHORT;
import static com.logicowise.lwsaleswise.utills.UrlController.*;


public class Myorders extends Fragment {



    public Myorders() {
        // Required empty public constructor
    }

    private SettingsMain settingsMain;
    ListView listView;
    ArrayList<SalesOrder> listitem = new ArrayList<>();
    ArrayList<Products>productlist=new ArrayList<>();
    ArrayList<SalesOrder> invoiceList = new ArrayList<>();
    List<Integer> invoiceNoList = new ArrayList<>();
    List<String> customerList = new ArrayList<>();
    List<Integer> custIDList = new ArrayList<>();
    List<String> dateList = new ArrayList<>();
    View view;
    Context context;
    RecyclerView recyclerView;
    Button search_invoice;
    LinearLayout selectallayout;

    ItemSaleOrderAdapter itemSaleOrderAdapter;
    RadioButton radioInvoice, radioNm,radiodate;
    RadioGroup radioGroup;
    LinearLayout linrInvoice, linrCustm,linrDate;
    AutoCompleteTextView search_customer_nm;
    EditText edinvoice;//edFDate,edTDate,
    TextView from_date,to_date;
    TextView txtstatus,txtError;
    SalesOrder saleOrderDetails =null;
    Spinner spinnerPairedBTDeviceList;
    Button exportbtn;

    Button btn_searchbydate;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;
    private SimpleDateFormat dateFormatter;
    private CheckBox selectAll;


    final int BT_REQUEST_CODE = 01;
    static BluetoothAdapter mBluetoothAdapter;
    List<String> pairedDeviceList = new ArrayList<>();
    String strReqQuery;
    String invoiceIdData="";

    int flag;
    String invoiceID;
    String customerID;
    String SDate,EDate;

    //final Calendar myCalendar = Calendar.getInstance();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        view = inflater.inflate(R.layout.fragment_myorders, container, false);

        initView();

        /*edFDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fromDatePickerDialog.show();
            }
        });*/

       /*edTDate.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               toDatePickerDialog.show();
           }
       });*/

       radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.radioInvoice:
                        linrInvoice.setVisibility(View.VISIBLE);
                        linrCustm.setVisibility(View.GONE);
                        linrDate.setVisibility(View.GONE);
                        break;

                    case R.id.radioNm:
                        linrInvoice.setVisibility(View.GONE);
                        linrCustm.setVisibility(View.VISIBLE);
                        linrDate.setVisibility(View.GONE);
                        break;

                    case R.id.radiodate:
                        linrDate.setVisibility(View.VISIBLE);
                        linrCustm.setVisibility(View.GONE);
                        linrInvoice.setVisibility(View.GONE);
                }

            }
        });

       search_customer_nm.setOnItemClickListener(new AdapterView.OnItemClickListener() {
           @Override
           public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

               final String custName = search_customer_nm.getText().toString();
               final int indexOfCust = customerList.indexOf(custName);
               final int getCustId = custIDList.get(indexOfCust);
               Log.d("cust id in custidlist ", "" + getCustId);

              /* listitem.clear();
               for(int j=0;j<invoiceList.size();j++){
                   if(invoiceList.get(j).getCustId() == getCustId){
                        listitem.add(invoiceList.get(j));
                   }
               }*/

              getOrdersByCustomerId(String.valueOf(getCustId));
              flag=2;
              customerID= String.valueOf(getCustId);
               //showCustomerList(listitem);
           }
       });

       search_customer_nm.addTextChangedListener(new TextWatcher() {
           @Override
           public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
              // final int index=customerList.indexOf(search_customer_nm.getText().toString());
           }

           @Override
           public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
              /* Log.d("listitem " , "" +listitem.size());
               listitem.clear();
               for(int j=0;j<invoiceList.size();j++){
                   listitem.add(invoiceList.get(j));
               }
               showCustomerList(listitem);*/
           }

           @Override
           public void afterTextChanged(Editable editable) {

           }
       });

       search_invoice.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               Log.d("invoice",""+edinvoice.getText().toString());
               System.out.println("invoice"+edinvoice.getText().toString());

               if(!edinvoice.getText().toString().equals("")) {
                   final String InvoiceNo = edinvoice.getText().toString();
                   /*Log.d("string to int ","string to int "+ InvoiceNo);
                   final int indexOfInv = invoiceNoList.indexOf(InvoiceNo);
                   Log.d("Index","Index"+ indexOfInv);
                   if(indexOfInv>=0){

                       listitem.clear();
                       for (int j = 0; j < invoiceList.size(); j++) {
                           if (invoiceList.get(j).getInvoiceSerialNumber() == InvoiceNo) {
                               listitem.add(invoiceList.get(j));
                           }
                       }
                   }
                   else{
                      Toast.makeText(getActivity(),"Enter Correct Invoice Number",Toast.LENGTH_LONG).show();

                      if(listitem.isEmpty()){
                          for (int j = 0; j < invoiceList.size(); j++) {

                              listitem.add(invoiceList.get(j));

                          }
                          showCustomerList(listitem);
                      }
                   }*/
                  getOrdersByInvoiceID(InvoiceNo);
                  flag=1;
                  invoiceID=InvoiceNo;
               }
               else{
                   edinvoice.setError("Enter Invoice number");
               }
               //showCustomerList(listitem);
           }
       });

       edinvoice.addTextChangedListener(new TextWatcher() {
           @Override
           public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

           }

           @Override
           public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
             /*  listitem.clear();
               for(int j=0;j<invoiceNoList.size();j++){
                   listitem.add(invoiceList.get(j));
               }
               showCustomerList(listitem);*/

           }

           @Override
           public void afterTextChanged(Editable editable) {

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

        btn_searchbydate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fromdate = from_date.getText().toString();
                String todate = to_date.getText().toString();

                getOrdersByDate(fromdate,todate);

                flag=3;
                SDate=fromdate;
                EDate=todate;

            }
        }) ;

        exportbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                invoiceIdData="";
                String idData="";

                List<SalesOrder> stList = ((ItemSaleOrderAdapter) itemSaleOrderAdapter)
                        .getOrderList();

                for (int i = 0; i < stList.size(); i++) {
                    SalesOrder salesOrder = stList.get(i);
                    if (salesOrder.isSelected() == true) {

                        invoiceIdData = invoiceIdData + "," + salesOrder.getInvoiceNo();
                        idData=invoiceIdData.replaceFirst(",","");

                    }

                }

                if(!invoiceIdData.equals("")) {
                   // Toast.makeText(getActivity(), idData, Toast.LENGTH_LONG).show();
                    Log.d("MyOrderData", idData);
                    ExportAlertDailog(idData);
                }else {
                    Toast.makeText(getActivity(), "Select invoice to export", Toast.LENGTH_LONG).show();

                }

            }
        });

        selectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(selectAll.isChecked()) {
                    ((ItemSaleOrderAdapter) itemSaleOrderAdapter).selectAll();
                }else{
                    ((ItemSaleOrderAdapter) itemSaleOrderAdapter).unSelectAll();
                }

            }
        });

        settingsMain = new SettingsMain(getActivity());
        context = getActivity();
       // getAllOrdersData();
        getCustomersData();
        return view;
    }

    private void initView(){
        getActivity().setTitle("My Orders");
        dateFormatter = new SimpleDateFormat("dd-MM-yyyy");
        recyclerView = view.findViewById(R.id.salesmanOrderlist);
        recyclerView.setHasFixedSize(true);
        search_invoice=view.findViewById(R.id.btn_search);
        //search_date=view.findViewById(R.id.btn_date);
        txtstatus=view.findViewById(R.id.txtStatus);
        radioInvoice = view.findViewById(R.id.radioInvoice);
        radioNm = view.findViewById(R.id.radioNm);
        radiodate = view.findViewById(R.id.radiodate);
        radioGroup = view.findViewById(R.id.rdg);
        linrInvoice = view.findViewById(R.id.linerInvoice);
        linrCustm = view.findViewById(R.id.linerCustm);
        linrDate=view.findViewById(R.id.linerDate);
        search_customer_nm=view.findViewById(R.id.txtcustm);
        //edFDate=view.findViewById(R.id.edFdate);
        //edTDate=view.findViewById(R.id.edTdate);
        edinvoice=view.findViewById(R.id.edInvoiceno);
        from_date=(TextView)view.findViewById(R.id.from_date);
        to_date=(TextView)view.findViewById(R.id.to_date);
        exportbtn=(Button)view.findViewById(R.id.exportbtn);
        selectAll=(CheckBox) view.findViewById(R.id.selectAll);
        selectallayout=(LinearLayout)view.findViewById(R.id.selectallayout);

        btn_searchbydate = view.findViewById(R.id.btn_searchbydate);

        txtError = view.findViewById(R.id.txtError);
        txtError.setVisibility(View.GONE);


        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(MyLayoutManager);
        //recyclerView.setHasFixedSize(true);

        //set date to todate and fromdate
        Calendar c = Calendar.getInstance();
        String data = dateFormatter.format(c.getTime());
        to_date.setText(data);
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
                //call orders list
                //getAllOrdersData();
            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));


        //check call from its from admin or salesman
       /* callFrom = getArguments().getInt(Utils.SALESMAN_ROUTE_KEY);
        Log.d("SALESMAN_ROUTE_KEY", "" + callFrom);

        if(callFrom == Utils.ADMIN_VALUE){  // if calls from admin
            salesmansData = (Salesmans) getArguments().getSerializable("salesmansData");
            Log.d("salesmansData" , salesmansData.getId() + " " + salesmansData.getSalesmanName());
        }else{   //if calls from salesman

        }*/

        //visible invoice id search view§
        linrInvoice.setVisibility(View.VISIBLE);
        linrCustm.setVisibility(View.GONE);
        linrDate.setVisibility(View.GONE);

    }


    public void getCSV(String data){
        if(SettingsMain.isConnectingToInternet(getActivity())){

            HashMap<String, String> params = new HashMap<>();
            params.put("email", settingsMain.getUserName());
            params.put("password", settingsMain.getUserPassword());
            params.put("sale_id",data);

            new Webservice(getActivity(), new onTaskComplete() {
                @Override
                public void onTaskCompleted(String result, String flag) throws Exception {
                    Log.d("result " , result);

                }
            }, params, "pdf stream").execute(GET_CSV);


        }

    }

    public void getCSV1(String data){
        if(SettingsMain.isConnectingToInternet(getActivity())){

            HashMap<String, String> params = new HashMap<>();
            params.put("email", settingsMain.getUserName());
            params.put("password", settingsMain.getUserPassword());
            params.put("sale_id",data);

            new WebService1(getActivity(), new onTaskComplete() {
                @Override
                public void onTaskCompleted(String result, String flag) throws Exception {
                    Log.d("result " , result);

                }
            }, params, "pdf stream").execute(GET_CSV);


        }

    }


    private void getCustomersData() {

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            }catch (Exception e){
                e.printStackTrace();

            }
            saleswise_post(getActivity(), UrlController.GET_CUSTOMERS_BY_COMPANY_ID,params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("cust response", String.valueOf(response));
                    try {
                        if(response.length()>0){
                            if(response.getBoolean("success")){
                                //JSONArray ordArray=response.getJSONArray("data");
                                JSONObject jsonObject=response.getJSONObject("data");
                                JSONArray jsonArray=jsonObject.getJSONArray("customers");
                                customerList.clear();
                                custIDList.clear();
                                invoiceNoList.clear();
                                listitem.clear();
                                invoiceList.clear();
                                for(int i=0;i<jsonArray.length();i++)
                                {
                                    JSONObject jobj=jsonArray.getJSONObject(i);

                                    if(!custIDList.contains(jobj.getInt("id")) ){   //check for same id
                                        custIDList.add(jobj.getInt("id"));
                                        customerList.add(jobj.getString("business_name"));   //add customer name  for search
                                        Log.d("cust name " , "customer added in list");
                                    }else{
                                        Log.d("cust name " , "duplicate entry");
                                    }

                                }

                                // remove comment if you want to display all orders initially
                                // showCustomerList(listitem);
                                Log.d("customerList", ""+ customerList.size());
                                final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                                        android.R.layout.simple_dropdown_item_1line,customerList);
                                search_customer_nm.setAdapter(adapter);


                            }

                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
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

        }

    }

    private void ExportAlertDailog(final String data) {

        final android.support.v7.app.AlertDialog alertforaction = new android.support.v7.app.AlertDialog.Builder(getActivity()).create();
        LayoutInflater lf = LayoutInflater.from(getActivity());
        View viewforactionInvoice = lf.inflate(R.layout.export_orders, null);
        alertforaction.setView(viewforactionInvoice);

        ImageView pdf = (ImageView) viewforactionInvoice.findViewById(R.id.pdfsharebtn);
        ImageView csv = (ImageView) viewforactionInvoice.findViewById(R.id.csvsharebtn);
        ImageView share = (ImageView) viewforactionInvoice.findViewById(R.id.sharebtn);
        Button actionCancel = (Button) viewforactionInvoice.findViewById(R.id.action_cancel_btnshare);

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getCSV(data);
            }

        });

        csv.setOnClickListener(new View.OnClickListener() {
            private String m_chosenDir = "";
            private boolean m_newFolderEnabled = true;

            @Override
            public void onClick(View v) {
              getCSV1(data);
            }
        });

        actionCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertforaction.dismiss();
            }
        });

        //pdf create
      /*  pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String header = "Orders Report";
                String lable1 = "";
                String date = lable1 + " From " + from_date.getText().toString() + " To " + to_date.getText().toString();
                if (check_date_btn.isChecked()) {
                  //  generatePDF(header, lable1, date);
                  //  viewPdf();
                    Toast.makeText(getActivity(), "Pdf generated", Toast.LENGTH_SHORT).show();
                    alertforaction.dismiss();
                    getActivity().finish();
                } else {

                   // generatePDF(header, "", "");
                  //  viewPdf();
                    Toast.makeText(getActivity(), "Pdf generated", Toast.LENGTH_SHORT).show();
                    alertforaction.dismiss();
                    getActivity().finish();
                }
            }
        });
*/
        alertforaction.show();
    }

    private void getOrdersByDate(String fromdate,String todate){

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("salesman_id",settingsMain.getUserLogin());
                params.put("user_type", settingsMain.getUserType());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("start_date", fromdate);
                params.put("end_date", todate);
            }catch (Exception e){
                e.printStackTrace();

            }
            saleswise_post(getActivity(), My_ORDERS,params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("Info MY ORDERS",response.toString());
                    try {
                        if(response.length()>0){

                            if(response.getBoolean("success")){
                                //JSONArray ordArray=response.getJSONArray("data");
                                invoiceNoList.clear();
                                listitem.clear();
                                invoiceList.clear();
                                JSONObject jsonObject=response.getJSONObject("data");
                                SalesOrder mord = null;
                                Log.d("obj at dataobj",jsonObject.toString());
                                JSONArray jsonArray=jsonObject.getJSONArray("sales_list");

                                for(int i=0;i<jsonArray.length();i++)
                                {
                                    Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                    JSONObject jobj=jsonArray.getJSONObject(i);
                                    mord=new SalesOrder();
                                    mord.setInvoiceNo(jobj.getInt("id"));
                                    mord.setCustomerNm(jobj.getString("customer"));
                                    mord.setTotalAmt(Utils.round((float)jobj.getInt("grand_total"),2));
                                    mord.setDate(jobj.getString("date"));
                                    mord.setCustId(jobj.getInt("customer_id"));
                                    mord.setStatus(jobj.getInt("status"));
                                    mord.setInvoiceNumber(jobj.getString("invoice_number"));
                                    mord.setInvoiceSerialNumber(jobj.getInt("invoice_serial_no"));
                                    mord.setPaidAmount(Utils.round((float) jobj.getDouble("paid"),2));
                                    mord.setRemaingAmount(Utils.round((float)jobj.getDouble("grand_total") - (float) jobj.getDouble("paid"),2));
                                    mord.setBillerId(jobj.getInt("biller_id"));


                                    //add invoice id to list
                                    invoiceNoList.add(jobj.getInt("invoice_serial_no"));
                                    dateList.add(jobj.getString("date"));

                                    listitem.add(mord);
                                    invoiceList.add(mord);
                                }

                                showCustomerList(listitem);
                            }else {
                              //  listitem.clear();
                                //showCustomerList(listitem);
                                itemSaleOrderAdapter.notifyDataSetChanged();
                                selectallayout.setVisibility(View.GONE);
                                Toast.makeText(getActivity(), "No Invoice found", LENGTH_SHORT).show();
                            }

                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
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

        }

    }

    /*private void getAllOrdersData(){

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("salesman_id",settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();

            }
            saleswise_post(getActivity(), My_ORDERS,params, new JsonHttpResponseHandler(){

                @Override
                    public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                        super.onSuccess(statusCode, headers, response);

                    Log.d("Info MY ORDERS",response.toString());
                   try {
                       if(response.length()>0){
                           if(response.getBoolean("success")){
                               //JSONArray ordArray=response.getJSONArray("data");
                               JSONObject jsonObject=response.getJSONObject("data");
                               SalesOrder mord = null;
                               Log.d("obj at dataobj",jsonObject.toString());
                               JSONArray jsonArray=jsonObject.getJSONArray("sales_list");
                               invoiceNoList.clear();
                               listitem.clear();
                               invoiceList.clear();
                               for(int i=0;i<jsonArray.length();i++)
                               {
                                   Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                   JSONObject jobj=jsonArray.getJSONObject(i);
                                   mord=new SalesOrder();
                                   mord.setInvoiceNo(jobj.getInt("id"));
                                   mord.setCustomerNm(jobj.getString("customer"));
                                   mord.setTotalAmt(Utils.round((float)jobj.getInt("grand_total"),2));
                                   mord.setDate(jobj.getString("date"));
                                   mord.setCustId(jobj.getInt("customer_id"));
                                   mord.setStatus(jobj.getInt("status"));
                                   mord.setInvoiceNumber(jobj.getString("invoice_number"));
                                   mord.setInvoiceSerialNumber(jobj.getInt("invoice_serial_no"));
                                   mord.setPaidAmount(Utils.round((float) jobj.getDouble("paid"),2));
                                   mord.setRemaingAmount(Utils.round((float)jobj.getDouble("grand_total") - (float) jobj.getDouble("paid"),2));


                                   //add invoice id to list
                                   invoiceNoList.add(jobj.getInt("invoice_serial_no"));
                                   dateList.add(jobj.getString("date"));

                                   if(!custIDList.contains(jobj.getInt("customer_id")) ){   //check for same id
                                       custIDList.add(jobj.getInt("customer_id"));
                                       customerList.add(jobj.getString("customer"));   //add customer name  for search
                                       Log.d("cust name " , "customer added in list");
                                   }else{
                                       Log.d("cust name " , "duplicate entry");
                                   }

                                   //***
                                   listitem.add(mord);
                                   invoiceList.add(mord);
                               }

                               Log.d("item size",""+listitem.size());
                               for(int k=0;k<customerList.size();k++){
                                   Log.d("customerList " + k, customerList.get(k));
                               }

                               // remove comment if you want to display all orders initially
                              // showCustomerList(listitem);
                           }

                       }
                   }catch (Exception e){
                       e.printStackTrace();
                   }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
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

        }

    }*/

    //show customer list
    public void showCustomerList(ArrayList<SalesOrder> data){

        itemSaleOrderAdapter=new ItemSaleOrderAdapter(getActivity(),data);
        if(listitem.size()>0 & recyclerView!=null){
            Log.d("item size",""+listitem.size());
            recyclerView.setAdapter(itemSaleOrderAdapter);
            selectallayout.setVisibility(View.VISIBLE);
            exportbtn.setEnabled(true);
        }

        //create and set adapter to autocompletetextview
        Log.d("customerList", ""+ customerList.size());
        /*final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line,customerList);
        search_customer_nm.setAdapter(adapter);*/

        itemSaleOrderAdapter.setOnItemClickListner(new SalesOrderItemClickListner() {
            @Override
            public void onItemClick(final SalesOrder salesOrder, int clickOn) {
                // Toast.makeText(context, "clicked on " + salesOrder.getCustomerNm(), Toast.LENGTH_SHORT).show();
                //0= click on invoice layout
                //1= update delivery status
                //2= add payment against invoice
                if(clickOn == 0){
                    getSalesDetails(salesOrder);
                }
                else if(clickOn == 1){    //update delivery status
                    // Toast.makeText(getActivity(), "clicked on 1", Toast.LENGTH_SHORT).show();



                    try{
                        final android.app.AlertDialog updateStatusAlert = new android.app.AlertDialog.Builder(getActivity()).create();
                        LayoutInflater lf = LayoutInflater.from(getActivity());
                        View alertView = lf.inflate(R.layout.alert_change_sale_status, null);
                        updateStatusAlert.setView(alertView);
                        updateStatusAlert.setCancelable(false);

                        Button btnCancel = alertView.findViewById(R.id.btnCancel);
                        Button btnUpdate = alertView.findViewById(R.id.btnUpdate);

                        TextView txtHeading = alertView.findViewById(R.id.txtHeading);


                        final RadioGroup changeStatusRadioGroup = alertView.findViewById(R.id.changeStatusRadioGroup);
                        RadioButton rbPending = alertView.findViewById(R.id.rbPending);
                        RadioButton rbConfirm = alertView.findViewById(R.id.rbConfirm);
                        RadioButton rbDispatch = alertView.findViewById(R.id.rbDispatch);
                        RadioButton rbDelivered = alertView.findViewById(R.id.rbDelivered);
                        RadioButton rbCancel = alertView.findViewById(R.id.rbCancel);

                        txtHeading.setText("Update Sale Status For " + salesOrder.getInvoiceNumber());

                        Log.d("saleorder status ", "" + salesOrder.getStatus());

                        //check previuos state
                        if(salesOrder.getStatus() == 1){    //delivery state
                            rbDelivered.setChecked(true);
                        }else if(salesOrder.getStatus() == 2){     //confirm
                            rbConfirm.setChecked(true);
                        }else if(salesOrder.getStatus() == 3){    //ready to dispatch
                            rbDispatch.setChecked(true);
                        }else if(salesOrder.getStatus() == 4){     // cancel
                            rbCancel.setChecked(true);
                        }else {   //pending state   for 0
                            rbPending.setChecked(true);
                        }

                        //update btn
                        btnUpdate.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {

                                int checkedStatus = 0;

                                //get status values frm radio group check btn
                                if(changeStatusRadioGroup.getCheckedRadioButtonId() == R.id.rbPending){
                                    checkedStatus = 0;
                                }else if(changeStatusRadioGroup.getCheckedRadioButtonId() == R.id.rbConfirm){
                                    checkedStatus = 2;
                                }else if(changeStatusRadioGroup.getCheckedRadioButtonId() == R.id.rbDispatch){
                                    checkedStatus = 3;
                                }else if(changeStatusRadioGroup.getCheckedRadioButtonId() == R.id.rbDelivered){
                                    checkedStatus = 1;
                                }else if(changeStatusRadioGroup.getCheckedRadioButtonId() == R.id.rbCancel){
                                    checkedStatus = 4;
                                }

                                //update status
                                Utils.updateInvoiceDeliveryStatus(getActivity(), checkedStatus, salesOrder, "Myorders");
                                updateStatusAlert.dismiss();
                            }
                        });



                        btnCancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                updateStatusAlert.dismiss();
                            }
                        });

                        updateStatusAlert.show();


                    }catch (Exception e){
                        e.printStackTrace();
                    }


                    /*AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
                    alertDialog.setMessage("Are you sure you want to Update delivery status as Delivered");

                    alertDialog.setPositiveButton(getString(R.string.btn_ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            try{
                                if(salesOrder.getStatus() == 0){
                                    updateInvoiceDeliveryStatus(salesOrder);
                                }else{
                                    Toast.makeText(getActivity(), "Order Status Is Delivered", Toast.LENGTH_SHORT).show();
                                    //  SettingsMain.reload(getActivity(), "SalesmanInvoicesFragment");   //reload fragment
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    });

                    alertDialog.setNegativeButton(getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    alertDialog.show();*/
                }else if(clickOn == 2){   //add payment against invoice
                    //Toast.makeText(getActivity(), "clicked on 2", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(getActivity(), AddPaymentActivity.class);
                    intent.putExtra("salesOrder", salesOrder);
                    startActivity(intent);
                }else if(clickOn == 3){   //view payments of invoice
                    getPaymentsAgainstInvoice(salesOrder);
                    // Toast.makeText(getActivity(), "view payment " + salesOrder.getInvoiceNo(), Toast.LENGTH_SHORT).show();
                }/*else if(clickOn == 4){
                    strReqQuery="SELECT  * FROM " + DatabaseHandler.TABLE_SALE +" WHERE " + DatabaseHandler.KEY_SALE_BILLER_ID + " = " + settingsMain.getUserLogin() +" AND " +DatabaseHandler.KEY_SALE_ID+ " IN "+"("+99+")";
                    //getSalesDetails(salesOrder);
                }*/

            }
        });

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



    public void getOrdersByCustomerId(String id){

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("salesman_id",settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("user_type", settingsMain.getUserType());
                params.put("customer_id", id);
            }catch (Exception e){
                e.printStackTrace();

            }
            saleswise_post(getActivity(), My_ORDERS,params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("Info MY ORDERS",response.toString());
                    try {
                        if(response.length()>0){

                            if(response.getBoolean("success")){
                                //JSONArray ordArray=response.getJSONArray("data");
                                invoiceNoList.clear();
                                listitem.clear();
                                invoiceList.clear();
                                JSONObject jsonObject=response.getJSONObject("data");
                                SalesOrder mord = null;
                                Log.d("obj at dataobj",jsonObject.toString());
                                JSONArray jsonArray=jsonObject.getJSONArray("sales_list");

                                for(int i=0;i<jsonArray.length();i++)
                                {
                                    Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                    JSONObject jobj=jsonArray.getJSONObject(i);
                                    mord=new SalesOrder();
                                    mord.setInvoiceNo(jobj.getInt("id"));
                                    mord.setCustomerNm(jobj.getString("customer"));
                                    mord.setTotalAmt(Utils.round((float)jobj.getInt("grand_total"),2));
                                    mord.setDate(jobj.getString("date"));
                                    mord.setCustId(jobj.getInt("customer_id"));
                                    mord.setStatus(jobj.getInt("status"));
                                    mord.setInvoiceNumber(jobj.getString("invoice_number"));
                                    mord.setInvoiceSerialNumber(jobj.getInt("invoice_serial_no"));
                                    mord.setPaidAmount(Utils.round((float) jobj.getDouble("paid"),2));
                                    mord.setRemaingAmount(Utils.round((float)jobj.getDouble("grand_total") - (float) jobj.getDouble("paid"),2));
                                    mord.setBillerId(jobj.getInt("biller_id"));


                                    //add invoice id to list
                                    invoiceNoList.add(jobj.getInt("invoice_serial_no"));
                                    dateList.add(jobj.getString("date"));

                                    listitem.add(mord);
                                    invoiceList.add(mord);
                                }

                                showCustomerList(listitem);
                            }else {
                                //  listitem.clear();
                                //showCustomerList(listitem);
                                itemSaleOrderAdapter.notifyDataSetChanged();
                                selectallayout.setVisibility(View.GONE);
                                Toast.makeText(getActivity(), "No Invoice found", LENGTH_SHORT).show();
                            }

                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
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

        }

    }





    private void getOrdersByInvoiceID(String id){

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("salesman_id",settingsMain.getUserLogin());
                params.put("user_type", settingsMain.getUserType());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("invoice_number", id);
            }catch (Exception e){
                e.printStackTrace();

            }
            saleswise_post(getActivity(), My_ORDERS,params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("Info MY ORDERS",response.toString());
                    try {
                        if(response.length()>0){

                            if(response.getBoolean("success")){
                                invoiceNoList.clear();
                                listitem.clear();
                                invoiceList.clear();
                                //JSONArray ordArray=response.getJSONArray("data");
                                JSONObject jsonObject=response.getJSONObject("data");
                                SalesOrder mord = null;
                                Log.d("obj at dataobj",jsonObject.toString());
                                JSONArray jsonArray=jsonObject.getJSONArray("sales_list");

                                for(int i=0;i<jsonArray.length();i++)
                                {
                                    Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                    JSONObject jobj=jsonArray.getJSONObject(i);
                                    mord=new SalesOrder();
                                    mord.setInvoiceNo(jobj.getInt("id"));
                                    mord.setCustomerNm(jobj.getString("customer"));
                                    mord.setTotalAmt(Utils.round((float)jobj.getInt("grand_total"),2));
                                    mord.setDate(jobj.getString("date"));
                                    mord.setCustId(jobj.getInt("customer_id"));
                                    mord.setStatus(jobj.getInt("status"));
                                    mord.setInvoiceNumber(jobj.getString("invoice_number"));
                                    mord.setInvoiceSerialNumber(jobj.getInt("invoice_serial_no"));
                                    mord.setPaidAmount(Utils.round((float) jobj.getDouble("paid"),2));
                                    mord.setRemaingAmount(Utils.round((float)jobj.getDouble("grand_total") - (float) jobj.getDouble("paid"),2));
                                    mord.setBillerId(jobj.getInt("biller_id"));

                                    //add invoice id to list
                                    invoiceNoList.add(jobj.getInt("invoice_serial_no"));
                                    dateList.add(jobj.getString("date"));

                                    listitem.add(mord);
                                    invoiceList.add(mord);
                                }

                                showCustomerList(listitem);
                            }else {
                              //  listitem.clear();
                                //showCustomerList(listitem);
                                itemSaleOrderAdapter.notifyDataSetChanged();
                                selectallayout.setVisibility(View.GONE);
                                Toast.makeText(getActivity(), "No Invoice found", LENGTH_SHORT).show();
                            }

                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", "" + responseString + throwable);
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

        }

    }




    //get sales deatils by invoice id
    private void getSalesDetails(SalesOrder salesOrder){
        if(settingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());
            RequestParams params=new RequestParams();
            try{
                params.put("invoice_id", salesOrder.getInvoiceNo());
                if(settingsMain.getUserType().equals("sales person")) {
                    params.put("salesman_id", settingsMain.getUserLogin());
                }else if(settingsMain.getUserType().equals("sales person manager")){
                    params.put("biller_id", settingsMain.getUserLogin());
                }
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch(Exception e){
                e.printStackTrace();

            }

            UrlController.saleswise_post(getActivity(), UrlController.GETSALESRECORD, params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    try {
                        if(response.length()>0){
                            if(response.getBoolean("success")) {

                                JSONObject jobj = response.getJSONObject("data");
                                Log.d("obj at dataobj", jobj.toString());

                                JSONObject jsonObject = jobj.getJSONObject("invoiceDetails");
                                Log.d("obj at invoiceDetails", jsonObject.toString());
                                saleOrderDetails = new SalesOrder();
                                saleOrderDetails.setInvoiceNo(jsonObject.getInt("id"));
                                saleOrderDetails.setCustId(jsonObject.getInt("customer_id"));
                                saleOrderDetails.setDate(jsonObject.getString("date"));
                                saleOrderDetails.setCustomerNm(jsonObject.getString("customer"));
                                saleOrderDetails.setStatus(jsonObject.getInt("deliveredStatus"));
                                saleOrderDetails.setTotalAmt(Utils.round((float) jsonObject.getDouble("grand_total"),2));
                                saleOrderDetails.setInvoiceNumber(jsonObject.getString("invoice_number"));
                                boolean isSameState = jsonObject.getBoolean("sameState");


                                JSONArray jsonArray = jobj.getJSONArray("invoiceItemsDetails");
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    Log.d("jsonarray at" + i, jsonArray.getJSONObject(i).toString());
                                    JSONObject jsonobj = jsonArray.getJSONObject(i);
                                    Products pr = new Products();
                                    pr.setId(jsonobj.getInt("product_id"));
                                    pr.setProdName(jsonobj.getString("product_name"));
                                    pr.setNoOfProducts(jsonobj.getInt("quantity"));
                                    pr.setProdQtyUnit(jsonobj.getString("items_unit"));
                                    pr.setPurchaseRate(Utils.round((float) jsonobj.getDouble("unit_price"), 2));
                                    pr.setProdMRP(Utils.round((float) jsonobj.getDouble("prod_mrp"), 2));
                                    pr.setTotal_amt(Utils.round((float) jsonobj.getDouble("subtotal"), 2));

                                    pr.setIGSTTaxAmount(Utils.round((float) jsonobj.getDouble("igst_amt"), 2));
                                    pr.setIGSTTaxRate(Utils.round((float) jsonobj.getDouble("igst_rate"), 2));
                                    pr.setCGSTTaxAmount(Utils.round((float) jsonobj.getDouble("cgst_amt"), 2));
                                    pr.setCGSTTaxRATE(Utils.round((float) jsonobj.getDouble("cgst_rate"), 2));
                                    pr.setSGSTTaxRATE(Utils.round((float) jsonobj.getDouble("sgst_rate"), 2));
                                    pr.setSGSTTaxAmount(Utils.round((float) jsonobj.getDouble("sgst_amt"), 2));
                                    pr.setCESSTaxRate(Utils.round((float) jsonobj.getDouble("cess_rate"), 2));
                                    pr.setCESSTaxAmount(Utils.round((float) jsonobj.getDouble("cess_amt"), 2));

                                    pr.setTAXCode(jsonobj.getString("gst_code"));
                                    pr.setNoOfProductsInCase(jsonobj.getInt("items_unit_size"));
                                    pr.setNoOfProductsInDozen(jsonobj.getInt("items_unit_size"));
                                    pr.setTaxMethod(jsonobj.getInt("tax_method"));

                                    productlist.add(pr);
                                }

                                SettingsMain.hideDilog();
                                //show alert dialog of invoice
                                ShowAlrtDailoge(productlist, jsonObject, isSameState);
                            }

                        }


                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO GETSALESRECORD", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("INFO GETSALESRECORD", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("INFO GETSALESRECORD", responseString.toString() + throwable);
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

        }
    }

    public void ShowAlrtDailoge(final  ArrayList<Products> invoiceCartList, final JSONObject invoiceData, final boolean isSameState){
       // Toast.makeText(getActivity(), "ShowAlrtDailoge", Toast.LENGTH_SHORT).show();
        Log.d("Show Alrt Dailoge","Alrt Dailoge");

        try {
            mBluetoothAdapter=BluetoothAdapter.getDefaultAdapter();
           if(mBluetoothAdapter.isEnabled()){
               Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
               startActivityForResult(enableBluetooth, BT_REQUEST_CODE);

            }else {
               pairedDeviceList = getBTPairedDeviceList();
           }

         Log.d("Product list size ",""+invoiceCartList.size());

           final Dialog dialog=new Dialog(getActivity());
           dialog.setCancelable(false);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.layout_print_invoice);
            TextView txtCustomerName = dialog.findViewById(R.id.txtCustomerName);   //customer name
            TextView txtDate = dialog.findViewById(R.id.txtDate);  // invoice po date
            TextView txtInvoiceNumber = dialog.findViewById(R.id.txtInvoiceNumber);   // inbvoice number
            ListView invoiceProductList = dialog.findViewById(R.id.invoiceProductList);   // cart product list
            TextView txtGrandTotal = dialog.findViewById(R.id.txtGrandTotal);   //grand total
            TextView txtTotalInWords = dialog.findViewById(R.id.txtTotalInWords);   //total in words
            Button btn_cancel = dialog.findViewById(R.id.btn_cancel); //cancel btn
            final Button btn_PrintInvoice = dialog.findViewById(R.id.btn_PrintInvoice);   //print invoice to printer
            final Button btn_edit = dialog.findViewById(R.id.btn_edit);   //edit

            spinnerPairedBTDeviceList = dialog.findViewById(R.id.pairedBTDeviceList);

            if(pairedDeviceList.isEmpty()){
                pairedDeviceList = getBTPairedDeviceList();
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, pairedDeviceList);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            spinnerPairedBTDeviceList.setAdapter(dataAdapter);

            InvoiceAdapter adapter = new InvoiceAdapter(getActivity(),R.layout.row_invoice ,productlist, isSameState);
            invoiceProductList.setAdapter(adapter);

            txtCustomerName.setText(saleOrderDetails.getCustomerNm());
            txtDate.setText(""+ saleOrderDetails.getDate());
            txtInvoiceNumber.setText(""+ saleOrderDetails.getInvoiceNumber());

            txtGrandTotal.setText(""+ saleOrderDetails.getTotalAmt());
            System.out.println("saleOrderDetails.getTotalAmt() : " + saleOrderDetails.getTotalAmt());
            txtTotalInWords.setText(""+ Words.convertNumberToWords(Math.round(Float.parseFloat(""+ saleOrderDetails.getTotalAmt()))) + " Only");

            btn_edit.setVisibility(View.VISIBLE);
            btn_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                   // getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                    dialog.dismiss();
                    productlist.clear();

                    if(flag==1){
                        getOrdersByInvoiceID(invoiceID);
                    }else if(flag==2){
                        getOrdersByCustomerId(customerID);
                    }else if(flag==3){
                        getOrdersByDate(SDate,EDate);
                    }
                }
            });

            btn_PrintInvoice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(spinnerPairedBTDeviceList.getSelectedItemPosition() != 0){
                        Utils.findBT(printInvoiceInTwoInch(invoiceData, invoiceCartList, isSameState), getActivity(), spinnerPairedBTDeviceList.getSelectedItem().toString());
                    }else{
                        Toast.makeText(getActivity(), "Select Printer", LENGTH_SHORT).show();
                    }
                }
            });

           btn_edit.setOnClickListener(new View.OnClickListener() {
               @Override
               public void onClick(View view) {

                   if(saleOrderDetails.getStatus() == 0){   //o for undelivered
                       Intent i=new Intent(getActivity(), PlaceOrdersActivity.class);
                       i.putExtra("cart_list",invoiceCartList);
                       i.putExtra(Utils.INVOICE_KEY,Utils.EDIT_INVOICE_VALUE);    //call from edit invoice
                       i.putExtra("saleOrderDetails", saleOrderDetails );    //call from edit invoice
                       startActivity(i);
                       getActivity().setResult(Activity.RESULT_OK);
                      // startActivity(i);
                   }else if(saleOrderDetails.getStatus() == 1){   //1 for delivered
                       Toast.makeText(getActivity(), "You cannot edit this invoice because invoice status is Delivered ", LENGTH_SHORT).show();
                   }else {   //cancelled
                       Toast.makeText(getActivity(), "You cannot edit this invoice because invoice status is Cancelled ", LENGTH_SHORT).show();
                   }
                   dialog.dismiss();

               }
           });

           dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
               @Override
               public void onDismiss(DialogInterface dialog) {
                   productlist.clear();
               }
           });

           dialog.show();

        }
        catch (Exception e){
            e.printStackTrace();

        }
    }

    private String printInvoiceInTwoInch(JSONObject invoiceData, ArrayList<Products> invoiceCartList, boolean isSameState) {
        StringBuffer invoiceInString = null;
        try {

            //printing invoice
            invoiceInString = new StringBuffer();

            //appendEmptyChars date and bill number
            invoiceInString.append("Name : " + invoiceData.getString("customer"));
            invoiceInString.append("\n");
            invoiceInString.append("Invoice Number : " + invoiceData.getString("id"));
            invoiceInString.append("\n");

            invoiceInString.append("Date : " + invoiceData.getString("date"));
            invoiceInString.append("\n");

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

            invoiceInString.append(appendEmptyChars(24, "Total Amount ", 1) + "" + appendEmptyChars(8, invoiceData.getString("grand_total"), 0));
            invoiceInString.append("\n");

            invoiceInString.append("--------------------------------");
            invoiceInString.append("\n");

            invoiceInString.append("In Words : " + Words.convertNumberToWords(Math.round(Float.parseFloat(invoiceData.getString("grand_total")))));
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

    @Override
    public void onResume() {
        super.onResume();
        getCustomersData();
        //getAllOrdersData();
    }


    //get all completed ayments list of invoice
    private void getPaymentsAgainstInvoice(SalesOrder salesOrder) {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(getActivity());
                params.put("sale_id", salesOrder.getInvoiceNo());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_PAYMENTS_AGAINST_INVOICE, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("GET_PAYMENTS_AGAINST_IN", response.toString());

                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage ", response.getString("message"));
                                showPaymentsList(response.getJSONObject("data").getJSONArray("payments"));
                            }else{

                                final android.app.AlertDialog alertdialog = new android.app.AlertDialog.Builder(getActivity()).create();
                                LayoutInflater lf = LayoutInflater.from(getActivity());
                                View locationView = lf.inflate(R.layout.alert_view_payments, null);
                                alertdialog.setView(locationView);
                                alertdialog.setCancelable(false);
                                alertdialog.show();

                                RecyclerView listView = locationView.findViewById(R.id.paymentsList);
                                Button btnClose = locationView.findViewById(R.id.btn_close);
                                TextView txtError = locationView.findViewById(R.id.txtError);
                                LinearLayout headingLayout = locationView.findViewById(R.id.headingLayout);

                                listView.setVisibility(View.GONE);
                                headingLayout.setVisibility(View.GONE);
                                txtError.setVisibility(View.VISIBLE);
                                txtError.setText("No Payments Found");

                                btnClose.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        alertdialog.dismiss();
                                    }
                                });
                            }
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("GET_PAYMENTS_AGAINST_IN", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_PAYMENTS_AGAINST_IN", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("GET_PAYMENTS_AGAINST_IN", responseString.toString() + throwable);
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
            Log.d("GET_PAYMENTS_AGAINST_IN", "no internet connection");
            Toast.makeText(getActivity(), "Internet error", LENGTH_SHORT).show();
        }
    }


    private void showPaymentsList(JSONArray paymentsList) {

        try{
            Log.d("payments List size" , "" + paymentsList.length());

            final android.app.AlertDialog alertdialog = new android.app.AlertDialog.Builder(getActivity()).create();
            LayoutInflater lf = LayoutInflater.from(getActivity());
            View locationView = lf.inflate(R.layout.alert_view_payments, null);
            alertdialog.setView(locationView);
            alertdialog.setCancelable(false);
            alertdialog.show();

            // Listview Adapter
            RecyclerView listView = locationView.findViewById(R.id.paymentsList);
            Button btnClose = locationView.findViewById(R.id.btn_close);
            TextView txtError = locationView.findViewById(R.id.txtError);
            LinearLayout headingLayout = locationView.findViewById(R.id.headingLayout);

            listView.setHasFixedSize(true);
            final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            listView.setLayoutManager(MyLayoutManager);

            //arse JSONARray

            ArrayList<Payments> paymentsArrayList = new ArrayList<>();
            Payments payments = null;

            for(int i = 0;i< paymentsList.length();i++){

                JSONObject PaymentObj = paymentsList.getJSONObject(i);
                Log.d("PaymentObj at " + i, PaymentObj.toString());
                payments = new Payments();
                payments.setCurrDate(PaymentObj.getString("date"));
                payments.setReferenceNumber(PaymentObj.getString("reference_no"));
                payments.setAmountToBePaid(PaymentObj.getDouble("amount"));
                payments.setPaidBy(PaymentObj.getString("paid_by"));

                paymentsArrayList.add(payments);

            }

            if(paymentsArrayList.size() != 0){
                listView.setVisibility(View.VISIBLE);
                headingLayout.setVisibility(View.VISIBLE);
                txtError.setVisibility(View.GONE);
                ItemPaymentsAdapter itemPaymentsAdapter  = new ItemPaymentsAdapter(getActivity(), paymentsArrayList);
                listView.setAdapter(itemPaymentsAdapter);
            }else{
                listView.setVisibility(View.GONE);
                headingLayout.setVisibility(View.GONE);
                txtError.setVisibility(View.VISIBLE);
                txtError.setText("No Payments Found");
            }


            btnClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertdialog.dismiss();
                }
            });

        }catch (Exception e){
            e.printStackTrace();
        }

    }



}


