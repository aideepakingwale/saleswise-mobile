package com.logicowise.lwsaleswise.delivery_person_activities;


import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.support.v4.app.Fragment;
import android.support.v4.content.FileProvider;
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
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemPaymentsAdapter;
import com.logicowise.lwsaleswise.adapter.ItemSaleOrderAdapter;
import com.logicowise.lwsaleswise.admin_activities.salesman_invoices.AddPaymentActivity;
import com.logicowise.lwsaleswise.dbmodel.DeliveryPersonDAO;
import com.logicowise.lwsaleswise.dbmodel.PaymentDAO;
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class DeliveryPersonsOrdersFragment extends Fragment {


    public DeliveryPersonsOrdersFragment() {
        // Required empty public constructor
    }

    View view;
    //layout elements
    SettingsMain settingsMain;

    RadioButton btnRgInvoice, btnRadioCustomer;// btnRgDate;
    RadioGroup rgBtnGroup;
    LinearLayout invoiceLayout, customerLayout;// byDateLayout;

    AutoCompleteTextView txtCustomerName;
    EditText txtInvoiceNumber;
    Button btnSearchInvoice;

   // TextView from_date, to_date;
    RecyclerView ordersList;

    //order list elements
    ItemSaleOrderAdapter itemSaleOrderAdapter;

    ArrayList<SalesOrder> listitem = new ArrayList<>();
    ArrayList<Products>productlist=new ArrayList<>();
    ArrayList<SalesOrder> invoiceList = new ArrayList<>();
    List<Integer> invoiceNoList = new ArrayList<>();
    List<String> customerList = new ArrayList<>();
    List<Integer> custIDList = new ArrayList<>();

    Button bckDB;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_delivery_persons_orders, container, false);

        initView();


        bckDB = view.findViewById(R.id.bckDB);
        bckDB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try{
                    String backupDBPath = "lwsaleswise.bck";
                    File backupDB = null;
                    try {
                        File sd = Environment.getExternalStorageDirectory();
                        File sd1 = new File(Environment.getExternalStorageDirectory()+"/Database/");

                        if (!sd1.exists()) {
                            sd1.mkdirs();
                        }

                        if (sd1.canWrite()) {
                            //  databasePath = getActivity().getDatabasePath("lwsaleswise").getAbsolutePath();
                            String currentDBPath = getActivity().getDatabasePath("lwsaleswise").getAbsolutePath();;

                            File currentDB = new File(currentDBPath);
                            backupDB = new File(sd1, backupDBPath);

                            if (!currentDB.exists()) {

                            } else {
                                FileChannel src = new FileInputStream(currentDB).getChannel();
                                FileChannel dst = new FileOutputStream(backupDB).getChannel();
                                dst.transferFrom(src, 0, src.size());
                                src.close();
                                dst.close();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                    Uri uri= null;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        uri = FileProvider.getUriForFile(
                                getActivity(), getActivity()
                                        .getPackageName() + ".provider", backupDB);
                    }else{
                        uri = Uri.fromFile(backupDB);
                    }

                    if(uri != null){
                        //Uri uri = Uri.fromFile(backupDB);
                        Intent share = new Intent(Intent.ACTION_SEND);
                        //                share.setPackage("com.google.android.apps.docs");
                        share.setDataAndType(uri,"*/*");
                        share.putExtra(Intent.EXTRA_STREAM, uri);
                        startActivity(Intent.createChooser(share, "share db file"));

                    }

                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });



        //gone and visibitlity of radio buttons
        rgBtnGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.btnRgInvoice:
                        invoiceLayout.setVisibility(View.VISIBLE);
                        customerLayout.setVisibility(View.GONE);
                       // byDateLayout.setVisibility(View.GONE);
                        break;

                    case R.id.btnRadioCustomer:
                        invoiceLayout.setVisibility(View.GONE);
                        customerLayout.setVisibility(View.VISIBLE);
                        //byDateLayout.setVisibility(View.GONE);
                        break;

                    /*case R.id.btnRgDate:
                        //byDateLayout.setVisibility(View.VISIBLE);
                        customerLayout.setVisibility(View.GONE);
                        invoiceLayout.setVisibility(View.GONE);*/
                }

            }
        });


        //click og autmcomplete view
        txtCustomerName.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {


                try{

                    final String custName = txtCustomerName.getText().toString();
                    final int indexOfCust = customerList.indexOf(custName);
                    final int getCustId = custIDList.get(indexOfCust);
                    Log.d("cust id in custidlist ", "" + getCustId);

                    listitem.clear();
                    for(int j=0;j<invoiceList.size();j++){
                        if(invoiceList.get(j).getCustId() == getCustId){
                            listitem.add(invoiceList.get(j));
                        }
                    }

                    //show list
                    showCustomerList(listitem, customerList);

                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });

        //text change listner for autocomplte
        txtCustomerName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                final int index=customerList.indexOf(txtCustomerName.getText().toString());
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                Log.d("listitem " , "" +listitem.size());
                listitem.clear();
                for(int j=0;j<invoiceList.size();j++){
                    listitem.add(invoiceList.get(j));
                }
                showCustomerList(listitem, customerList);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });


        btnSearchInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try{

                    Log.d("invoice","" + txtInvoiceNumber.getText().toString());

                    if(!txtInvoiceNumber.getText().toString().equals("")) {
                        final int InvoiceNo = Integer.parseInt(txtInvoiceNumber.getText().toString());
                        Log.d("string to int ","string to int "+ InvoiceNo);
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
                                showCustomerList(listitem, customerList);
                            }
                        }
                    }
                    else{
                        txtInvoiceNumber.setError("Enter Invoice number");
                    }
                    showCustomerList(listitem, customerList);

                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });


        //checnge list of invoicbtn
        txtInvoiceNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                listitem.clear();
                for(int j=0;j<invoiceNoList.size();j++){
                    listitem.add(invoiceList.get(j));
                }
                showCustomerList(listitem, customerList);

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        return view;
    }

    private void initView() {

        settingsMain = new SettingsMain(getActivity());

       // btnRgDate= view.findViewById(R.id.btnRgDate);
        btnRadioCustomer= view.findViewById(R.id.btnRadioCustomer);
        btnRgInvoice= view.findViewById(R.id.btnRgInvoice);
        rgBtnGroup = view.findViewById(R.id.rgBtnGroup);

        invoiceLayout = view.findViewById(R.id.invoiceLayout);
        customerLayout = view.findViewById(R.id.customerLayout);
        //byDateLayout = view.findViewById(R.id.byDateLayout);

        txtInvoiceNumber = view.findViewById(R.id.txtInvoiceNumber);
        btnSearchInvoice = view.findViewById(R.id.btnSearchInvoice);

        txtCustomerName = view.findViewById(R.id.txtCustomerName);

       // from_date = view.findViewById(R.id.from_date);
       // to_date = view.findViewById(R.id.to_date);

        ordersList = view.findViewById(R.id.ordersList);

        ordersList.setHasFixedSize(true);

        final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
        MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        ordersList.setLayoutManager(MyLayoutManager);

        if(SettingsMain.isConnectingToInternet(getActivity())){   // if internet is available

            if(SettingsMain.isConnectingToInternet(getActivity())){
                Utils.syncPayments(getActivity(),  0, "");
            }

            checkForSyncRecord();
            getAllOrdersData();


        }else{

            try{

                customerList.clear();
                custIDList.clear();
                invoiceNoList.clear();
                listitem.clear();
                invoiceList.clear();

                List<SalesOrder> offlinePlaceOrdersList = DeliveryPersonDAO.open(getActivity()).getAllSaleRecords(settingsMain.getUserLogin(), "");

                if(offlinePlaceOrdersList.size() != 0){


                    for(int i=0;i<offlinePlaceOrdersList.size();i++){

                        //add invoice id to list
                        invoiceNoList.add(offlinePlaceOrdersList.get(i).getInvoiceSerialNumber());

                        if(!custIDList.contains(offlinePlaceOrdersList.get(i).getCustId()) ){   //check for same id
                            custIDList.add(offlinePlaceOrdersList.get(i).getCustId());
                            customerList.add(offlinePlaceOrdersList.get(i).getCustomerNm());   //add customer name  for search
                            Log.d("cust name " , "customer added in list");
                        }else{
                            Log.d("cust name " , "duplicate entry");
                        }

                        listitem.add(offlinePlaceOrdersList.get(i));

                        // DeliveryPersonDAO.open(getActivity()).insertDeliveryOrder(mord);

                        invoiceList.add(offlinePlaceOrdersList.get(i));

                    }

                    Log.d("item size",""+listitem.size());
                    for(int k=0;k<customerList.size();k++){
                        Log.d("customerList " + k, customerList.get(k));
                    }


                    showCustomerList(listitem, customerList);

                }else {
                    Toast.makeText(getActivity(), "No Record Offline Found", Toast.LENGTH_SHORT).show();
                }


            }catch (Exception e){
                e.printStackTrace();
            }




        }



    }

    private void getAllOrdersData(){

        if(SettingsMain.isConnectingToInternet(getActivity())){

            RequestParams params= new RequestParams();
            try{
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();

            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_ASSIGNED_PERSONS_ORDERS, params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("GET_ASSIGNED_PERSONS_OR",response.toString());
                    try {
                        if(response.length()>0){
                            if(response.getBoolean("success")){
                                    //JSONArray ordArray=response.getJSONArray("data");
                                    JSONObject jsonObject=response.getJSONObject("data");
                                    SalesOrder mord = null;
                                    Log.d("obj at dataobj",jsonObject.toString());
                                    JSONArray jsonArray=jsonObject.getJSONArray("sales_list");
                                    JSONArray paymentJsonArray=jsonObject.getJSONArray("payment_list");

                                    customerList.clear();
                                    custIDList.clear();
                                    invoiceNoList.clear();
                                    listitem.clear();
                                    invoiceList.clear();

                                    //delete payment table
                                PaymentDAO.open(getActivity()).deletePayments();

                                    for(int i=0;i<jsonArray.length();i++)
                                    {
                                        Log.d("jsonarray at"+i,jsonArray.getJSONObject(i).toString());
                                        JSONObject jobj=jsonArray.getJSONObject(i);

                                        mord=new SalesOrder();

                                        mord.setAssignID(jobj.getInt("assign_id"));
                                        mord.setAssignDate(jobj.getString("asign_date"));
                                        mord.setAssignPersonId(jobj.getInt("assign_person_id"));
                                        mord.setAssignInvoiceId(jobj.getInt("assign_invoice_id"));
                                        mord.setSalesmanId(jobj.getInt("biller_id"));
                                        mord.setSalesmanName(jobj.getString("biller"));  //company name
                                        mord.setTotalItems(jobj.getInt("total_items"));
                                        mord.setPaymentStatus(jobj.getString("payment_status"));
                                        mord.setCompanyId(jobj.getInt("company_id"));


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

                                        if(!custIDList.contains(jobj.getInt("customer_id")) ){   //check for same id
                                            custIDList.add(jobj.getInt("customer_id"));
                                            customerList.add(jobj.getString("customer"));   //add customer name  for search
                                            Log.d("cust name " , "customer added in list");
                                        }else{
                                            Log.d("cust name " , "duplicate entry");
                                        }

                                        listitem.add(mord);


                                        List<SalesOrder> offlinePlaceOrdersList = DeliveryPersonDAO.open(getActivity()).getAllSaleRecords(settingsMain.getUserLogin(), "");

                                        boolean isPresent = false;

                                        //check id is prestn in offline list
                                        if(offlinePlaceOrdersList.size() != 0){
                                            for(int k =0;k< offlinePlaceOrdersList.size() ;k++){
                                                if(offlinePlaceOrdersList.get(k).getAssignInvoiceId() == jobj.getInt("assign_invoice_id")){
                                                    isPresent = true;
                                                    break;
                                                }
                                            }
                                        }

                                        if(!isPresent){
                                            DeliveryPersonDAO.open(getActivity()).insertDeliveryOrder(mord);
                                        }

                                        invoiceList.add(mord);


                                        //add payment offline recrds
                                        JSONObject paymentObj = paymentJsonArray.getJSONObject(i);

                                        Log.d("paymentObj at " + i , paymentObj.toString());

                                        if(paymentObj.getBoolean("status")){
                                            JSONArray getPaymetList = paymentObj.getJSONArray("paymentList");

                                            Payments payment = null;

                                            for(int k=0;k<getPaymetList.length();k++){
                                                JSONObject paymentArrObj = getPaymetList.getJSONObject(k);
                                                Log.d("paymentArrObj at " + k, paymentArrObj.toString());

                                                payment = new Payments();
                                                payment.setServerPaymentId(paymentArrObj.getInt("id"));
                                                payment.setCurrDate(paymentArrObj.getString("date"));
                                                payment.setSaleID(paymentArrObj.getInt("sale_id"));
                                                payment.setOfflineSaleID(paymentArrObj.getInt("id"));
                                                payment.setReferenceNumber(paymentArrObj.getString("reference_no"));
                                                payment.setAmountToBePaid(paymentArrObj.getDouble("amount"));
                                                payment.setPaidBy(paymentArrObj.getString("paid_by"));
                                                payment.setChequeNumber(paymentArrObj.getString("cheque_no"));
                                                payment.setCcNumber(paymentArrObj.getString("cc_no"));
                                                payment.setCcHolderName(paymentArrObj.getString("cc_holder"));
                                                payment.setCcMonth(paymentArrObj.getString("cc_month"));
                                                payment.setCcYear(paymentArrObj.getString("cc_year"));
                                                payment.setCcType(paymentArrObj.getString("cc_type"));
                                                payment.setCompanyID(paymentArrObj.getInt("company_id"));
                                                payment.setSalesmanID(paymentArrObj.getInt("created_by"));
                                                payment.setIsSync(1);      // 0 unsync 1 sync

                                                PaymentDAO.open(getActivity()).addOfflinePayment(payment);

                                            }
                                        }else{
                                            Log.d("paymentSale", "no payment list found");
                                        }

                                    }

                                    Log.d("item size",""+listitem.size());
                                    for(int k=0;k<customerList.size();k++){
                                        Log.d("customerList " + k, customerList.get(k));
                                    }


                                    showCustomerList(listitem, customerList);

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


    public void showCustomerList(ArrayList<SalesOrder> dataList, List<String> customerList){

        itemSaleOrderAdapter=new ItemSaleOrderAdapter(getActivity(), dataList);

        if(dataList.size() > 0 && ordersList != null){
            Log.d("item size","" + dataList.size());
            ordersList.setAdapter(itemSaleOrderAdapter);
        }

        //create and set adapter to autocompletetextview
        Log.d("customerList", ""+ customerList.size());
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line,customerList);
        txtCustomerName.setAdapter(adapter);

        itemSaleOrderAdapter.setOnItemClickListner(new SalesOrderItemClickListner() {
            @Override
            public void onItemClick(final SalesOrder salesOrder, int clickOn) {
                // Toast.makeText(context, "clicked on " + salesOrder.getCustomerNm(), Toast.LENGTH_SHORT).show();
                //0= click on invoice layout
                //1= update delivery status
                //2= add payment against invoice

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
                                Log.d("clicked invoice id","" + salesOrder.getInvoiceNo());
                                Log.d("clicked checkedStatus","" + checkedStatus);
                                DeliveryPersonDAO.open(getActivity()).updateDeliveStatus(salesOrder.getInvoiceNo(), checkedStatus);


                                if(SettingsMain.isConnectingToInternet(getActivity())){
                                    checkForSyncRecord();
                                }else{

                                }


                              //  Utils.updateInvoiceDeliveryStatus(getActivity(), checkedStatus, salesOrder, "DeliveryPersonsOrdersFragment");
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

                                JSONArray paymentsList = response.getJSONObject("data").getJSONArray("payments");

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

                                showPaymentsList(paymentsArrayList);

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

            List<Payments> offlinePaymentsList = PaymentDAO.open(getActivity()).getAllPaymentsAgainstInvoice(salesOrder.getInvoiceNo(), "");

            Log.d("offlinePaymentsLis size", "" + offlinePaymentsList.size());

            if(offlinePaymentsList.size() != 0){

                ArrayList<Payments> paymentsArrayList = new ArrayList<>();
                Payments payments = null;

                for(int i = 0;i< offlinePaymentsList.size();i++){

                    Payments PaymentObj = offlinePaymentsList.get(i);

                    Log.d("PaymentObj at " + i, PaymentObj.toString());
                    payments = new Payments();
                    payments.setCurrDate(PaymentObj.getCurrDate());
                    payments.setReferenceNumber(PaymentObj.getReferenceNumber());
                    payments.setAmountToBePaid(PaymentObj.getAmountToBePaid());
                    payments.setPaidBy(PaymentObj.getPaidBy());

                    paymentsArrayList.add(payments);

                }

                showPaymentsList(paymentsArrayList);

            }


        }
    }


    private void showPaymentsList(ArrayList<Payments> paymentsArrayList) {

        try{
            Log.d("payments List size" , "" + paymentsArrayList.size());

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




    private void checkForSyncRecord() {
        List<SalesOrder> getAllUnSyncStatusRecords = DeliveryPersonDAO.open(getActivity()).getAllUnSyncStatusRecords(settingsMain.getUserLogin(), "");

        Log.d("getAllUnSyncStatu size ", "" + getAllUnSyncStatusRecords.size());

        if(getAllUnSyncStatusRecords.size() != 0){

            try{

                JSONArray jArray = new JSONArray();

                JSONObject jObj;

                for(int i=0;i<getAllUnSyncStatusRecords.size();i++){

                    SalesOrder salesOrder = getAllUnSyncStatusRecords.get(i);

                    jObj = new JSONObject();

                    jObj.put("invoice_id", salesOrder.getInvoiceNo());
                    jObj.put("sale_status", salesOrder.getStatus());
                    jObj.put("user_id", settingsMain.getUserLogin());

                    jArray.put(jObj);

                    Log.d("jObj  ", "" + jObj.toString());
                }




                updateInvoiceDeliveryStatus(getActivity(), jArray, "DeliveryPersonsOrdersFragment");

            }catch (Exception e){
                e.printStackTrace();
            }

        }else{
            getAllOrdersData();
        }


    }



    public void updateInvoiceDeliveryStatus(final Activity activity, JSONArray invoiceStatusArray, final String fragmentTag) {

        if(SettingsMain.isConnectingToInternet(activity)){
            SettingsMain.showDilog(activity);

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(activity);

                params.put("invoiceStatusArray", invoiceStatusArray);
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(activity, UrlController.UPDATE_MULTIPLE_DELIVERY_STATUS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("UPDATE_INVOICE_DELIVERY", response.toString());
                    SettingsMain.hideDilog();
                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage ", response.getString("message"));
                                //SettingsMain.reload(activity, fragmentTag);   //reload fragment
                                getAllOrdersData();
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
            Toast.makeText(activity, "Internet error", Toast.LENGTH_SHORT).show();
        }
    }






}
