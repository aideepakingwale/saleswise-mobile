package com.logicowise.lwsaleswise.utills;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.salesman_activities.offline_customers.OfflineCustomersActivity;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.MySSLSocketFactory;
import com.loopj.android.http.RequestParams;

import org.json.JSONObject;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.concurrent.Executors;

import cz.msebera.android.httpclient.entity.StringEntity;

public class UrlController {

  // private static String IP_ADDRESS = "http://" + "192.168.0.18/lwsaleswise1";


  //  private static String IP_ADDRESS = "http://" + "192.168.43.144/lwsaleswise1";
   // private static String IP_ADDRESS = "http://" + "192.168.0.11/harshad/lwsaleswise";
  //  private static String IP_ADDRESS = "http://" + "192.168.225.130/lwsaleswise1";
   //private static String IP_ADDRESS = "http://" + "192.168.43.140/saleswise";
   // private static String IP_ADDRESS = "http://" + "www.logicowise.com/demos/lwsaleswise";
    // using
   // private static String IP_ADDRESS = "http://" + "www.saleswise.in";
   // private static String IP_ADDRESS = "http://" + "test.saleswise.in";
  //private static String IP_ADDRESS = "http://" + "192.168.3.71/saleswisenew";
  private static String IP_ADDRESS = "http://" + "restowise.com/saleswisenew";
    private static String IP_ADDRESS_VER = "/rest_api/";

    public static String LOGIN = IP_ADDRESS + IP_ADDRESS_VER + "login_api/login_process";
    public static String HOME = IP_ADDRESS + IP_ADDRESS_VER  + "home_api/home_menu";
    public static String GET_CUSTOMERS = IP_ADDRESS + IP_ADDRESS_VER + "customer_api/getCustomers";
    public static String STORE_ROUTE = IP_ADDRESS + IP_ADDRESS_VER + "login_api/store_saleman_route";
    public static String GET_PROFILE = IP_ADDRESS + IP_ADDRESS_VER + "profile_api/getProfile";
    public static String UPDATE_PROFILE = IP_ADDRESS + IP_ADDRESS_VER + "profile_api/updateProfile";
    public static String GET_PRODUCTS = IP_ADDRESS + IP_ADDRESS_VER + "place_order_api/getProducts";
    public static String PLACE_ORDER = IP_ADDRESS + IP_ADDRESS_VER + "place_order_api/place_order";
    public static String My_ORDERS = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/getAllSalesRecordsBySalesmanID";
    public static String UPDATE_LOCATION = IP_ADDRESS + IP_ADDRESS_VER + "salesmanCurrentLocation_api/updateSalesmanLocation";
    public static String GET_BEATS = IP_ADDRESS + IP_ADDRESS_VER + "bit_api/getBits";
    public static String UPDATE_SALESMAN_STATUS = IP_ADDRESS + IP_ADDRESS_VER + "salesmanCurrentLocation_api/updateSalesmanStatus";
    public static String GETSALESRECORD = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/getInvoiceDetailsByInvoiceId";
    public static String LOG_OUT_STATUS = IP_ADDRESS + IP_ADDRESS_VER + "login_api/updateLoginStatus";
    public static String COMPANY_DETAILS = IP_ADDRESS + IP_ADDRESS_VER + "company_api/getCompanyDetails";
    public static String SALESMAN_ROUTES = IP_ADDRESS + IP_ADDRESS_VER + "salesmanRoute_api/getSalesmanRoutes";
    public static String ADD_DAILY_EXPENSES = IP_ADDRESS + IP_ADDRESS_VER + "daily_Expenses_api/addDailyExpenses";
    public static String GET_EXPENSE_CATEGORIES = IP_ADDRESS + IP_ADDRESS_VER + "daily_Expenses_api/getAllExpenseCategories";
    public static String GET_MATERIALS_DATA = IP_ADDRESS + IP_ADDRESS_VER + "adv_Material_api/getMaterialsData";
    public static String ADD_DISTRIBUTION_MATERIALS = IP_ADDRESS + IP_ADDRESS_VER + "adv_Material_api/addDistributionMaterials";
    public static String GET_PRODUCTS_SYNCED_DATA = IP_ADDRESS + IP_ADDRESS_VER + "products_api/getProductsSyncedsData";
    public static String GET_EXPENSES_BY_SALESMAN = IP_ADDRESS + IP_ADDRESS_VER + "daily_Expenses_api/getAllExpenseBySalesman";
    public static String FORGOT_PASSWORD = IP_ADDRESS + IP_ADDRESS_VER + "login_api/forgot_pasword";
    public static String RESET_PASSWORD = IP_ADDRESS + IP_ADDRESS_VER + "profile_api/resetPassword";
    public static String ADD_CUSTOMER = IP_ADDRESS + IP_ADDRESS_VER + "customer_api/addCustomer";
    public static String ADD_CUSTOMER_ARRAY = IP_ADDRESS + IP_ADDRESS_VER + "customer_api/addCustomerJSONArray";
    public static String GET_CSV = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/generatrCSVBySaleId";


    //admin apis rest_api/salesman_api/getSalesmansData
    public static String GET_SALESMANS = IP_ADDRESS + IP_ADDRESS_VER + "salesman_api/getSalesmansData";
    public static String GET_SALESMANS_CURR_LOCATION = IP_ADDRESS + IP_ADDRESS_VER + "salesman_api/getSalesmansCurrentLocation";
    public static String GET_SALES_RECORD_BY_COMPANY = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/getAllSalesRecordsByCompanyID";
    public static String UPDATE_INVOICE_DELIVERY_STATUS = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/UpdateInvoiceDeliveryStatus";
    public static String ADD_PAYMENT_AGAINST_INVOICE = IP_ADDRESS + IP_ADDRESS_VER + "payment_api/addPayment";
    public static String GET_PAYMENTS_AGAINST_INVOICE = IP_ADDRESS + IP_ADDRESS_VER + "payment_api/getPaymentsAgainstInvoice";
    public static String GET_CUSTOMERS_BY_COMPANY_ID = IP_ADDRESS + IP_ADDRESS_VER + "customer_api/getCustomersByCompanyId";
    public static String GET_SALES_RECORD_BY_CUSTOMER = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/getAllSalesRecordsByCustomerID";
    public static String GET_SALES_DATA_DASHBOARD = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/getTotalSaleAndSaleTaxAmount";


    //delivery eson apis  getAssignedSaleOrdersByPerson
    public static String GET_ASSIGNED_PERSONS_ORDERS = IP_ADDRESS + IP_ADDRESS_VER + "deliveryPerson_api/getAssignedSaleOrdersByPerson";
    public static String UPDATE_MULTIPLE_DELIVERY_STATUS = IP_ADDRESS + IP_ADDRESS_VER + "sales_api/UpdateMultipleInvoiceDeliveryStatus";
    public static String ADD_MULTI_PAYMENTS = IP_ADDRESS + IP_ADDRESS_VER + "payment_api/addMultiplePayment";

    //rest_api/login_api/updateLoginStatus
    //http://192.168.0.18/lwsaleswise1/rest_api/profile_api/updateProfile
    //http://192.168.0.18/lwsaleswise1/rest_api/login_api/store_saleman_route

    private static AsyncHttpClient client = new AsyncHttpClient();

    //get any data using get method to server using json paramas. and with basic authorization
    public static void saleswise_get(Context context,  String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {

        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("url in saleswise_get 1" , url);
        Log.d("params in " + url + " ", params.toString());
        try {
            client.get(context, url, params, responseHandler);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //get any data using get method to server using json paramas. and with basic authorization
    public static void saleswise_get(Context context, String username, String password, String url, AsyncHttpResponseHandler responseHandler) {
        client.setBasicAuth(username, password);
        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("url in saleswise_get 2" , url);
        client.get(context, url, responseHandler);
    }

    //get any data using get method from server using json paramas. and without basic authorization
    public static void saleswise_get(Context context, String url, AsyncHttpResponseHandler responseHandler) {
        client.setMaxConnections(50);
        client.setTimeout(600000);
        saleswise_setInfo();
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("url in saleswise_get 3" , url);
        client.get(context, url, responseHandler);
    }

    //send any data using post method to server using json paramas. and with basic authorization
    public static void saleswise_post(Context context, String username, String password, String url, JSONObject params, AsyncHttpResponseHandler responseHandler) {

        client.setBasicAuth(username, password);
        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("params in " + url + " ", params.toString());
        Log.d("url in saleswise_posts" , url);
        client.post(context, url, new StringEntity(params.toString(), "UTF-8"), "application/json", responseHandler);
    }

    //upload images to server using RequestParams with basic authorization
    public static void saleswise_post_images(Context context, String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {

        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("url in saleswise_images" , url);
        client.post(context, url, params, responseHandler);
    }

    //Del anything from server using Jsonobject with basic authorization

    public static void saleswise_delete(Context context, String username, String password, String url, JSONObject params, AsyncHttpResponseHandler responseHandler) {
        client.setBasicAuth(username, password);
        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("params in " + url + " ", params.toString());
        Log.d("url in saleswise_delete" , url);
        client.delete(context, url, new StringEntity(params.toString(), "UTF-8"), "application/json", responseHandler);
    }

    //sending any data to server using json parameters and without basic authorization
    public static void saleswise_post(Context context, String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {

        client.setMaxConnections(50);
        client.setTimeout(600000);
        client.setThreadPool(Executors.newCachedThreadPool());
        Log.d("url in saleswise_post" , url);
        Log.d("params in " + url + " ", params.toString());
        client.post(context, url, new StringEntity(params.toString(), "UTF-8"), "application/x-www-form-urlencoded", responseHandler);
    }

    public static void saleswise_setInfo() {
        KeyStore trustStore = null;
        try {
            trustStore = KeyStore.getInstance(KeyStore.getDefaultType());

            trustStore.load(null, null);
            MySSLSocketFactory socketFactory = new MySSLSocketFactory(trustStore);
            socketFactory.setHostnameVerifier(MySSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);

            client.setTimeout(600000);
            client.setSSLSocketFactory(socketFactory);

        } catch (IOException e) {
            e.printStackTrace();
        } catch (CertificateException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (UnrecoverableKeyException e) {
            e.printStackTrace();
        } catch (KeyManagementException e) {
            e.printStackTrace();
        } catch (KeyStoreException e) {
            e.printStackTrace();
        }
    }

    public static void alert_InternetNotFound(final Activity activity){

        SettingsMain settingsMain = new SettingsMain(activity);

        final android.app.AlertDialog alert = new android.app.AlertDialog.Builder(activity).create();
        LayoutInflater lf = LayoutInflater.from(activity);
        View view = lf.inflate(R.layout.alert_no_internet_found, null);
        alert.setView(view);
        alert.setCancelable(false);
       // alert.setTitle(settingsMain.getAlertDialogTitle("error"));

        /*final AlertDialog.Builder alert = new AlertDialog.Builder(activity);
        alert.setTitle(settingsMain.getAlertDialogTitle("error"));
        alert.setCancelable(false);
        LayoutInflater layoutInflater = LayoutInflater.from(activity);
        View view = layoutInflater.inflate(R.layout.alert_no_internet_found,null);
        alert.setView(view);*/

        TextView txtAlertMsg = view.findViewById(R.id.txtAlertMsg);
        Button btn_GoOffline = view.findViewById(R.id.btn_GoOffline);
        Button btn_Retry = view.findViewById(R.id.btn_Retry);

        txtAlertMsg.setText("" + settingsMain.getAlertDialogMessage("internetMessage"));

        if(settingsMain.getUserLogin().equals("0")){
            btn_GoOffline.setVisibility(View.GONE);
        }else{
            btn_GoOffline.setVisibility(View.VISIBLE);
        }

        //recreate activity ehtn clik on retry
        btn_Retry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alert.dismiss();
                activity.recreate();
            }
        });

        //go to offline mode
        btn_GoOffline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(activity, OfflineCustomersActivity.class);
                activity.startActivity(intent);
            }
        });

       /*// alert.setMessage(settingsMain.getAlertDialogMessage("internetMessage"));
        alert.setPositiveButton(settingsMain.getAlertOkText(), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog,
                                int which) {

            }
        });*/
        alert.show();
    }
}
