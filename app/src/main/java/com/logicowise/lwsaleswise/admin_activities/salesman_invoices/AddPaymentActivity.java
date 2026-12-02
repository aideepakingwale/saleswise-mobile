package com.logicowise.lwsaleswise.admin_activities.salesman_invoices;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.dbmodel.PaymentDAO;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

public class AddPaymentActivity extends AppCompatActivity {

    //layout elements
    EditText txtCurrDate, txtrefernceNumber, txtPendingAmount,txtNote;    //main elements
    Spinner spinnerPayingBy;

    //credit card elements
    LinearLayout creditCardLayout;
    EditText creditCardNo, creditCardHolderName, creditCardValidityMonth, creditCardValidityYear;
    Spinner spinnerCreditCardType;

    //cheque layout
    LinearLayout chequeLayout;
    EditText txtChequeNo;

    Button btnAddPayment;

    //other elements
    Intent intent = null;
    SalesOrder salesOrder = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_payment);

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        initView();

        //change on spinner
        spinnerPayingBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0 || position == 3){
                    chequeLayout.setVisibility(View.GONE);
                    creditCardLayout.setVisibility(View.GONE);
                }else if(position == 1){
                    chequeLayout.setVisibility(View.GONE);
                    creditCardLayout.setVisibility(View.VISIBLE);
                }else if(position == 2){
                    chequeLayout.setVisibility(View.VISIBLE);
                    creditCardLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnAddPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try{

                    double getVal = Double.parseDouble(txtPendingAmount.getText().toString());

                    if(txtPendingAmount.getText().toString().equals("") || txtPendingAmount.getText().toString().equals("0") ||
                            getVal < 0){
                        Toast.makeText(AddPaymentActivity.this, "Amount should be greater than zero ", Toast.LENGTH_SHORT).show();
                    }else{
                        addOffinePayment(salesOrder,getValues(salesOrder));
                    }       



                   // addPayment(salesOrder,getValues(salesOrder));
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });
    }

    public void addOffinePayment(SalesOrder salesOrder , Payments payments){

        Payments payment = new Payments();

       // payment.setServerPaymentId(paymentArrObj.getInt("id"));
        payment.setCurrDate(Utils.getDate("YYYY-MM-dd"));
        payment.setSaleID(salesOrder.getInvoiceNo());
        payment.setReferenceNumber(payments.getReferenceNumber());
        payment.setAmountToBePaid(payments.getAmountToBePaid());
        payment.setPaidBy(payments.getPaidBy());
        payment.setChequeNumber(payments.getChequeNumber());
        payment.setCcNumber(payments.getCcNumber());
        payment.setCcHolderName(payments.getCcHolderName());
        payment.setCcMonth(payments.getCcMonth());
        payment.setCcYear(payments.getCcYear());
        payment.setCcType(payments.getCcType());
        payment.setCompanyID(payments.getCompanyID());
        payment.setSalesmanID(payments.getSalesmanID());
        payment.setIsSync(0);      // 0 unsync 1 sync

        PaymentDAO.open(AddPaymentActivity.this).addOfflinePayment(payment);


        if(SettingsMain.isConnectingToInternet(AddPaymentActivity.this)){
            Utils.syncPayments(AddPaymentActivity.this,  1, "");
        }

       // addPayment(salesOrder,getValues(salesOrder));
    }





    private void initView() {

        try{
            intent = getIntent();
            salesOrder = (SalesOrder) intent.getSerializableExtra("salesOrder");
            Log.d("salesOrder invoiceNumbe", salesOrder.getInvoiceNumber());

        }catch (Exception e){
            e.printStackTrace();
        }


        txtCurrDate = findViewById(R.id.txtCurrDate);
        txtrefernceNumber = findViewById(R.id.txtrefernceNumber);
        txtPendingAmount = findViewById(R.id.txtPendingAmount);
        txtNote = findViewById(R.id.txtNote);

        spinnerPayingBy = findViewById(R.id.spinnerPayingBy);

        creditCardLayout = findViewById(R.id.creditCardLayout);

        creditCardNo = findViewById(R.id.creditCardNo);
        creditCardHolderName = findViewById(R.id.creditCardHolderName);
        creditCardValidityMonth = findViewById(R.id.creditCardValidityMonth);
        creditCardValidityYear = findViewById(R.id.creditCardValidityYear);

        spinnerCreditCardType = findViewById(R.id.spinnerCreditCardType);

        chequeLayout = findViewById(R.id.chequeLayout);
        txtChequeNo = findViewById(R.id.txtChequeNo);

        btnAddPayment = findViewById(R.id.btnAddPayment);

        //set values
        txtCurrDate.setText("" + Utils.getDate("dd-MM-yyyy HH:MM:SS"));
        txtPendingAmount.setText("" + Utils.round((float) salesOrder.getRemaingAmount(),2));

        loadSpinnerData();

    }

    /* Function to load the payBySpinner data from SQLite database */
    private void loadSpinnerData() {

        List<String> payingByLables = new ArrayList<String>();

        payingByLables.add("Cash");
        payingByLables.add("Credit Card");
        payingByLables.add("Cheque");
        payingByLables.add("Other");

        // Creating adapter for payBySpinner
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this, R.layout.spinneritem, payingByLables);
        // Drop down layout style - list view with radio button
        dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
        // attaching data adapter to payBySpinner
        spinnerPayingBy.setAdapter(dataAdapter);

        List<String> creditCardTypesLables = new ArrayList<String>();

        creditCardTypesLables.add("Visa");
        creditCardTypesLables.add("MasterCard");
        creditCardTypesLables.add("Amex");
        creditCardTypesLables.add("Discover");

        // Creating adapter for payBySpinner
        ArrayAdapter<String> ccardTypeAdapter = new ArrayAdapter<String>(this, R.layout.spinneritem, creditCardTypesLables);
        // Drop down layout style - list view with radio button
        ccardTypeAdapter.setDropDownViewResource(R.layout.checkedtextview);
        // attaching data adapter to payBySpinner
        spinnerCreditCardType.setAdapter(ccardTypeAdapter);

    }

    //add paymnts
    private void addPayment(SalesOrder salesOrder, Payments payments) {

        if(SettingsMain.isConnectingToInternet(AddPaymentActivity.this)){
            SettingsMain.showDilog(AddPaymentActivity.this);

            RequestParams params = new RequestParams();
            try{
                SettingsMain settingsMain = new SettingsMain(AddPaymentActivity.this);
                params.put("sale_id", salesOrder.getInvoiceNo());
                params.put("admin_id", settingsMain.getUserLogin());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());

                params.put("reference_no", payments.getReferenceNumber());
                params.put("amount-paid", payments.getAmountToBePaid());
                params.put("paid_by", payments.getPaidBy());
                params.put("cheque_no", payments.getChequeNumber());
                params.put("pcc_no", payments.getCcNumber());
                params.put("pcc_holder", payments.getCcHolderName());
                params.put("pcc_month", payments.getCcMonth());
                params.put("pcc_year", payments.getCcYear());
                params.put("pcc_type", payments.getCcType());
                params.put("'note", payments.getNote());


            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(AddPaymentActivity.this, UrlController.ADD_PAYMENT_AGAINST_INVOICE, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("ADD_PAYMENT_AGAINST_INV", response.toString());

                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage ", response.getString("message"));
                                Toast.makeText(AddPaymentActivity.this, "" + response.getString("message"), Toast.LENGTH_SHORT).show();
                                finish();
                               // SettingsMain.reload(getApplicationContext(), "SalesmanInvoicesFragment");   //reload fragment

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
                    Log.d("ADD_PAYMENT_AGAINST_INV", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("ADD_PAYMENT_AGAINST_INV", errorResponse.toString() + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", responseString.toString() + throwable);
                    SettingsMain.hideDilog();
                }

            });

        }else{
            Log.d("ADD_PAYMENT_AGAINST_INV", "no internet connection");
            Toast.makeText(AddPaymentActivity.this, "Internet error", Toast.LENGTH_SHORT).show();
        }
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

    public Payments getValues(SalesOrder salesOrder) {
        Payments payments = null;
        try{

            SettingsMain settingsMain = new SettingsMain(AddPaymentActivity.this);

            payments = new Payments();

            payments.setSaleID(salesOrder.getInvoiceNo());
            payments.setReferenceNumber(txtrefernceNumber.getText().toString());
            payments.setAmountToBePaid(Double.parseDouble(txtPendingAmount.getText().toString()));
            payments.setPaidByPosition(spinnerPayingBy.getSelectedItemPosition());
            payments.setPaidBy(spinnerPayingBy.getSelectedItem().toString());
            payments.setCompanyID(Integer.parseInt(settingsMain.getSalesPersonCompnyId()));
            payments.setSalesmanID(Integer.parseInt(settingsMain.getUserLogin()));

            //0 = cash
            //1 = credit card
            //2 = cheque
            //3 = other
            if(spinnerPayingBy.getSelectedItemPosition() == 0){

            }else if(spinnerPayingBy.getSelectedItemPosition() == 1){
                payments.setCcNumber(creditCardNo.getText().toString());
                payments.setCcHolderName(creditCardHolderName.getText().toString());
                payments.setCcMonth((creditCardValidityMonth.getText().toString()));
                payments.setCcYear(creditCardValidityYear.getText().toString());
                payments.setCcType(spinnerCreditCardType.getSelectedItem().toString());
            }else if(spinnerPayingBy.getSelectedItemPosition() == 2){
                payments.setChequeNumber(txtChequeNo.getText().toString());

            }else if((spinnerPayingBy.getSelectedItemPosition() == 3)){

            }

        }catch (Exception e){
            e.printStackTrace();
        }

        return payments;
    }
}
