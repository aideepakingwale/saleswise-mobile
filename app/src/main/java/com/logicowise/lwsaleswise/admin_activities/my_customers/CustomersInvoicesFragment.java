package com.logicowise.lwsaleswise.admin_activities.my_customers;


import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemPaymentsAdapter;
import com.logicowise.lwsaleswise.adapter.ItemSaleOrderAdapter;
import com.logicowise.lwsaleswise.admin_activities.salesman_invoices.AddPaymentActivity;
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class CustomersInvoicesFragment extends Fragment {


    public CustomersInvoicesFragment() {
        // Required empty public constructor
    }

    View view;
    RecyclerView ordersListView;
    TextView txtError;
    private ProgressBar progressBar;
    SettingsMain settingsMain;

    //list elements
    List<String> customerList = new ArrayList<>();
    List<Integer> custIDList = new ArrayList<>();
    ArrayList<SalesOrder> listitem = new ArrayList<>();
    ArrayList<SalesOrder> invoiceList = new ArrayList<>();
    List<Integer> invoiceNoList = new ArrayList<>();

    ItemSaleOrderAdapter itemSaleOrderAdapter;
    private boolean shouldRefreshFragment = false;
    //Customers customers = null;
    int customerId = 0;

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
        view = inflater.inflate(R.layout.fragment_customers_invoices, container, false);

        initView();

        return view;
    }

    private void initView() {

        try{
            dateFormatter = new SimpleDateFormat("dd-MM-yyyy");

            ordersListView = view.findViewById(R.id.routesListView);
            ordersListView.setHasFixedSize(true);
            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
            linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            ordersListView.setLayoutManager(linearLayoutManager);

            txtError = view.findViewById(R.id.txtError);
            progressBar = view.findViewById(R.id.pb_print_web_page_progress_bar);
            settingsMain = new SettingsMain(getActivity());

           // customers = (Customers) getArguments().getSerializable("customer_info");
            customerId = getArguments().getInt("customer_info",0);

            check_date_btn = view.findViewById(R.id.check_date_btn);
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
                    //call list
                    getInvoicesList();
                }

            }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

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
                    getInvoicesList();
                    // } else {

                    //}
                }
            });

            getInvoicesList();
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private void getInvoicesList() {
        SettingsMain.hideDilog();
        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("customer_id", customerId);
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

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

            UrlController.saleswise_post(getActivity(), UrlController.GET_SALES_RECORD_BY_CUSTOMER, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_SALES_RECORD_BY_CUS", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    ordersListView.setVisibility(View.VISIBLE);
                                    txtError.setVisibility(View.GONE);

                                    JSONObject jsonObject=response.getJSONObject("data");
                                    SalesOrder salesOrder = null;
                                    Log.d("obj at dataobj",jsonObject.toString());
                                    JSONArray jsonArray=jsonObject.getJSONArray("sales_list");
                                    customerList.clear();
                                    custIDList.clear();
                                    invoiceNoList.clear();
                                    listitem.clear();
                                    invoiceList.clear();
                                    for(int i=0;i<jsonArray.length();i++)
                                    {
                                        Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                        JSONObject jobj=jsonArray.getJSONObject(i);

                                        salesOrder=new SalesOrder();

                                        salesOrder.setInvoiceNo(jobj.getInt("id"));
                                        salesOrder.setCustomerNm(jobj.getString("customer"));
                                        salesOrder.setTotalAmt(Utils.round((float)jobj.getDouble("grand_total"),2));
                                        salesOrder.setDate(jobj.getString("date"));
                                        salesOrder.setCustId(jobj.getInt("customer_id"));
                                        salesOrder.setStatus(jobj.getInt("status"));
                                        salesOrder.setInvoiceNumber(jobj.getString("invoice_number"));
                                        salesOrder.setInvoiceSerialNumber(jobj.getInt("invoice_serial_no"));
                                        salesOrder.setPaidAmount(Utils.round((float) jobj.getDouble("paid"),2));
                                        salesOrder.setRemaingAmount(Utils.round((float)jobj.getDouble("grand_total") - (float) jobj.getDouble("paid"),2));


                                        //add invoice id to list
                                        invoiceNoList.add(jobj.getInt("invoice_serial_no"));

                                        if(!custIDList.contains(jobj.getInt("customer_id")) ){   //check for same id
                                            custIDList.add(jobj.getInt("customer_id"));
                                            customerList.add(jobj.getString("customer"));   //add customer name  for search
                                            Log.d("cust name " , "customer added in list");
                                        }else{
                                            Log.d("cust name " , "duplicate entry");
                                        }

                                        listitem.add(salesOrder);
                                        invoiceList.add(salesOrder);
                                    }

                                    Log.d("item size",""+listitem.size());
                                    for(int k=0;k<customerList.size();k++){
                                        Log.d("customerList " + k, customerList.get(k));
                                    }
                                    SettingsMain.hideDilog();
                                    showOrdersList(listitem);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            } else {
                                ordersListView.setVisibility(View.GONE);
                                txtError.setVisibility(View.VISIBLE);
                                txtError.setText("No Sale Found");
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            SettingsMain.hideDilog();
                        }
                    }
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("GET_SALES_RECORD_BY_CUS", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("GET_SALES_RECORD_BY_CUS", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("GET_SALES_RECORD_BY_CUS", responseString.toString() + throwable);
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
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


    public void showOrdersList(ArrayList<SalesOrder> data){
        itemSaleOrderAdapter=new ItemSaleOrderAdapter(getActivity(),data);
        if(listitem.size()>0 & ordersListView!=null){
            Log.d("item size",""+listitem.size());
            ordersListView.setAdapter(itemSaleOrderAdapter);
        }

        //create and set adapter to autocompletetextview
        /*Log.d("customerList", ""+ customerList.size());
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line,customerList);
        search_customer_nm.setAdapter(adapter);*/


        //0= click on invoice layout
        //1= update delivery status
        //2= add payment against invoice
        //3= view payments of invoice
        itemSaleOrderAdapter.setOnItemClickListner(new SalesOrderItemClickListner() {
            @Override
            public void onItemClick(final SalesOrder salesOrder, int clickOn) {
                if(clickOn == 1){    //update delivery status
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
                                Utils.updateInvoiceDeliveryStatus(getActivity(), checkedStatus, salesOrder, "CustomersInvoicesFragment");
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
                                if(salesOrder.getStatus() != 1){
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
                }
            }
        });

    }


    //update delivery status
/*
    private void updateInvoiceDeliveryStatus(SalesOrder salesOrder) {

        if(SettingsMain.isConnectingToInternet(getActivity())){
            SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(getActivity());
                params.put("invoice_id", salesOrder.getInvoiceNo());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.UPDATE_INVOICE_DELIVERY_STATUS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("UPDATE_INVOICE_DELIVERY", response.toString());
                    SettingsMain.hideDilog();
                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage ", response.getString("message"));
                                SettingsMain.reload(getActivity(), "CustomersInvoicesFragment");   //reload fragment
                            }
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                        SettingsMain.hideDilog();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("UPDATE_INVOICE_DELIVERY", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("UPDATE_INVOICE_DELIVERY", errorResponse.toString() + throwable);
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

        }else{
            Log.d("UPDATE_INVOICE_DELIVERY", "no internet connection");
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }
*/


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
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }

    //show list of payments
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


    @Override
    public void onStop() {
        super.onStop();
        Log.d("on stop","in onstop of fragmentome");
        shouldRefreshFragment = true;
    }

    @Override
    public void onResume() {
        super.onResume();
        if(shouldRefreshFragment){
            shouldRefreshFragment = false;
            getInvoicesList();
        }
    }

}
