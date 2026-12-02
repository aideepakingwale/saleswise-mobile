package com.logicowise.lwsaleswise.home;

import android.Manifest;
import android.app.ActivityManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.AndroidLocationServices;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.about_company.AboutCompanyActivity;
import com.logicowise.lwsaleswise.about_lwsaleswise.AboutLwSaleswiseActivity;
import com.logicowise.lwsaleswise.admin_activities.dashboard.DashBoardFragment;
import com.logicowise.lwsaleswise.admin_activities.my_customers.MyCustomersFragment;
import com.logicowise.lwsaleswise.admin_activities.my_salesmans.MySalesmansFragment;
import com.logicowise.lwsaleswise.admin_activities.my_salesmans.SalesmanRoutesFragment;
import com.logicowise.lwsaleswise.admin_activities.salesman_invoices.SalesmanInvoicesFragment;
import com.logicowise.lwsaleswise.dbmodel.DatabaseHandler;
import com.logicowise.lwsaleswise.dbmodel.LocationDAO;
import com.logicowise.lwsaleswise.delivery_person_activities.DeliveryPersonsOrdersFragment;
import com.logicowise.lwsaleswise.salesman_activities.add_customers.AddCustomersFragment;
import com.logicowise.lwsaleswise.salesman_activities.adv_sample_distribution.AdvSampleDistributionFragment;
import com.logicowise.lwsaleswise.salesman_activities.my_expenses.AddExpensesFragment;
import com.logicowise.lwsaleswise.salesman_activities.my_expenses.MyExpensesFragment;
import com.logicowise.lwsaleswise.salesman_activities.my_orders.Myorders;
import com.logicowise.lwsaleswise.pojo.Bits;
import com.logicowise.lwsaleswise.salesman_activities.profile.FragmentProfile;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.RecordActivity;
import com.logicowise.lwsaleswise.salesman_activities.record_activity.RouteLocationServices;
import com.logicowise.lwsaleswise.salesman_activities.sync_offline_data.SyncProductsAndCustomersFragment;
import com.logicowise.lwsaleswise.signinorup.LoginActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class HomeActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {


    TextView textViewUserName;
    // ImageView imageViewProfile;   //profile imageview
    SettingsMain settingsMain;

    //service intent
    Intent androidLocationServiceIntent = null;

    //select profile image
    private String userChoosenTask;
    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;

    //permission callback
    String[] permissionsRequired = new String[]{
            // Manifest.permission.CAMERA,
            // Manifest.permission.READ_PHONE_STATE,
            //  Manifest.permission.CALL_PHONE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE};

    private static final int PERMISSION_CALLBACK_CONSTANT = 100;
    private static final int REQUEST_PERMISSION_SETTING = 101;

    private boolean sentToSettings = false;

    private SharedPreferences permissionStatus;

    //navigation view
    NavigationView navigationView;

    //db operations
    DatabaseHandler databaseHandler;

    //icon lists
    int[] mySalesmanIconList = new int[]{R.drawable.ic_home_black_24dp,
            R.drawable.ic_person_outline_black_24dp,
            R.drawable.ic_event_note_black_24dp,
            R.drawable.ic_my_location_black_24dp,
            R.drawable.ic_directions_run_black_24dp,
            R.drawable.ic_expenses_on_black_24dp,
            R.drawable.ic_distribution_black_24dp,
            R.drawable.ic_sync_black_24dp,   //sync offline data
            R.drawable.ic_customer_add_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_about_lwsaleswise_black_24dp,
            R.drawable.ic_about_lwsaleswise_black_24dp,
            R.drawable.ic_exit_to_app_black_24dp
    };

    int[] myAdminIconList = new int[]{R.drawable.ic_home_black_24dp,
            R.drawable.ic_event_note_black_24dp,
            R.drawable.ic_my_location_black_24dp,
            R.drawable.ic_person_outline_black_24dp,
            // R.drawable.ic_event_note_black_24dp,
            // R.drawable.ic_directions_run_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_about_lwsaleswise_black_24dp,
            R.drawable.ic_exit_to_app_black_24dp
    };

    int[] myDeliveryPersonIconList = new int[]{
            R.drawable.ic_event_note_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_about_lwsaleswise_black_24dp,
            R.drawable.ic_exit_to_app_black_24dp
    };

    int[] mySalesManagerIconList = new int[]{R.drawable.ic_home_black_24dp,
            R.drawable.ic_person_outline_black_24dp,
            R.drawable.ic_event_note_black_24dp,
            R.drawable.ic_person_outline_black_24dp,
            R.drawable.ic_my_location_black_24dp,
            R.drawable.ic_directions_run_black_24dp,
            R.drawable.ic_expenses_on_black_24dp,
            R.drawable.ic_distribution_black_24dp,
            R.drawable.ic_sync_black_24dp,   //sync offline data
            R.drawable.ic_customer_add_black_24dp,
            R.drawable.ic_info_outline_black_24dp,
            R.drawable.ic_about_lwsaleswise_black_24dp,
            R.drawable.ic_exit_to_app_black_24dp
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //create database
        DatabaseHandler.getHelper(HomeActivity.this);

        try {
            //start location update service
            androidLocationServiceIntent = new Intent(HomeActivity.this,  AndroidLocationServices.class);
            startService(androidLocationServiceIntent);   //start location service
            //end
        }catch (Exception e){
            e.printStackTrace();
        }
        settingsMain = new SettingsMain(HomeActivity.this);
        permissionStatus = getSharedPreferences("permissionStatus", MODE_PRIVATE);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        //navigation view
        navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        /*Menu m = navigationView.getMenu();
       // SubMenu topChannelMenu = m.addSubMenu("");
        m.add(0, Menu.FIRST, 1, "first").setIcon(R.drawable.ic_menu_share);
        m.add(1, Menu.FIRST+1, 1, "second").setIcon(R.drawable.ic_menu_share);*/


        View header = navigationView.getHeaderView(0);

        if (header != null) {
            TextView textViewUserEmail = header.findViewById(R.id.textView);
            textViewUserName = header.findViewById(R.id.username);
            //imageViewProfile = header.findViewById(R.id.imageView);

            textViewUserEmail.setText("");
            textViewUserName.setText(settingsMain.getUserName());

            /*if (!TextUtils.isEmpty(settingsMain.getUserImage())) {
                Picasso.with(HomeActivity.this).load(settingsMain.getUserImage())
                        .transform(new CircleTransform())
                        .error(R.drawable.placeholder)
                        .placeholder(R.drawable.placeholder)
                        .into(imageViewProfile);
            }*/
        }

        initview();

    }

    private void initview() {
        //proceedAfterPermission();
        chkPermissson();
    }

    private void proceedAfterPermission(){
        getMenuLists();
    }

    private void startFragment(Fragment someFragment, String tag) {
        FragmentManager fm = getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);

        if(fragment == null){
            fragment = someFragment;
            fm.beginTransaction().add(R.id.frameContainer, fragment, tag).commitAllowingStateLoss();   //add first fragment
        }
    }

    @Override
    public void onBackPressed() {
        Fragment f = HomeActivity.this.getSupportFragmentManager().findFragmentById(R.id.frameContainer);
        Log.d("fragment name " , f.getClass().getName().toLowerCase());

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == 1) {    //home
            FragmentManager fm = HomeActivity.this.getSupportFragmentManager();
            for (int i = 0; i < fm.getBackStackEntryCount(); ++i) {
                fm.popBackStack();
            }
        } else if (id == 8) {    //logout



            AlertDialog.Builder alert = new AlertDialog.Builder(HomeActivity.this);
            alert.setTitle(settingsMain.getAlertDialogTitle("info"));
            alert.setCancelable(false);
            alert.setMessage(settingsMain.getAlertDialogMessage("confirmMessage"));
            alert.setPositiveButton(settingsMain.getAlertOkText(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog,
                                    int which) {

                    updateLoginStatus();

                    dialog.dismiss();
                }
            });
            alert.setNegativeButton(settingsMain.getAlertCancelText(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                }
            });
            alert.show();
        }else if (id == 2) {   //profile
            replaceFragment(new FragmentProfile(), "FragmentProfile");
            //replaceFragment(new PlaceOrderFragment(), "PlaceOrderFragment");
        }else if(id == 4){    //record activity
            Intent intent = new Intent(HomeActivity.this, RecordActivity.class);
            startActivity(intent);
        }else if(id == 3){    //my orders
            replaceFragment(new Myorders(), "Myorders");
        }else if(id == 5){    //my routes
            SalesmanRoutesFragment salesmanRoutesFragment = new SalesmanRoutesFragment();
            Bundle args = new Bundle();
            args.putInt(Utils.SALESMAN_ROUTE_KEY, Utils.SALESMAN_VALUE);
            salesmanRoutesFragment.setArguments(args);
            replaceFragment(salesmanRoutesFragment, "salesmanRoutesFragment");
        }else if(id == 7){   //about company
            Intent intent = new Intent(HomeActivity.this, AboutCompanyActivity.class);
            startActivity(intent);
        }else if(id == 6){   //about lwsaleswise
            // replaceFragment(new AboutLwSalesWiseFragment(), "AboutLwSalesWiseFragment");
            Intent intent = new Intent(HomeActivity.this, AboutLwSaleswiseActivity.class);
            startActivity(intent);
        }else if(id == 13){   //my daily expenses
            //  replaceFragment(new AddExpensesFragment(), "AddExpensesFragment");
            replaceFragment(new MyExpensesFragment(), "MyExpensesFragment");
        }else if(id == 14){   //advertising / marketing materials distributions
            replaceFragment(new AdvSampleDistributionFragment(), "AdvSampleDistributionFragment");
        }else if(id == 15){   //SyncProductsAndCustomersFragment
            replaceFragment(new SyncProductsAndCustomersFragment(), "SyncProductsAndCustomersFragment");
        }else if(id == 17){   //add customer fragment
            replaceFragment(new AddCustomersFragment(), "AddCustomersFragment");
        }


        //admin menus clicks  //
        else if(id == 11){   //all salesman list shows to amdin
            replaceFragment(new MySalesmansFragment(), "MySalesmansFragment");
        }
        else if(id == 10){   //salesman invoices to admin
            replaceFragment(new SalesmanInvoicesFragment(), "SalesmanInvoicesFragment");
        }
        else if(id == 12){   //customers list
            replaceFragment(new MyCustomersFragment(), "MyCustomersFragment");
        }else if(id == 9){   //admin dashboard
            FragmentManager fm = HomeActivity.this.getSupportFragmentManager();
            for (int i = 0; i < fm.getBackStackEntryCount(); ++i) {
                fm.popBackStack();
            }
        }else if(id == 16){
            FragmentManager fm = HomeActivity.this.getSupportFragmentManager();
            for (int i = 0; i < fm.getBackStackEntryCount(); ++i) {
                fm.popBackStack();
            }
        }

        // sales manager menu clicks
        else if(id == 18){   //home
            FragmentManager fm = HomeActivity.this.getSupportFragmentManager();
            for (int i = 0; i < fm.getBackStackEntryCount(); ++i) {
                fm.popBackStack();
            }
        }
        else if(id == 19){   //profile
            replaceFragment(new FragmentProfile(), "FragmentProfile");
        }
        else if(id == 20){   //orders
            replaceFragment(new Myorders(), "MyOrders");
        }
        else if(id == 21){   //salesmans
            replaceFragment(new MySalesmansFragment(), "MySalesmansFragment");
        }
        else if(id == 22){   //record activity
            Intent intent = new Intent(HomeActivity.this, RecordActivity.class);
            startActivity(intent);
        }
        else if(id == 23){   //my routes
            SalesmanRoutesFragment salesmanRoutesFragment = new SalesmanRoutesFragment();
            Bundle args = new Bundle();
            args.putInt(Utils.SALESMAN_ROUTE_KEY, Utils.SALESMAN_VALUE);
            salesmanRoutesFragment.setArguments(args);
            replaceFragment(salesmanRoutesFragment, "salesmanRoutesFragment");
        }
        else if(id == 24){   //my expenses
            replaceFragment(new MyExpensesFragment(), "MyExpensesFragment");
        }
        else if(id == 25){   //sample distribution
            replaceFragment(new AdvSampleDistributionFragment(), "AdvSampleDistributionFragment");
        }
        else if(id == 26){   //sync offline data
            replaceFragment(new SyncProductsAndCustomersFragment(), "SyncProductsAndCustomersFragment");
        }
        else if(id == 27){   //add customer
            replaceFragment(new AddCustomersFragment(), "AddCustomersFragment");
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public void replaceFragment(Fragment someFragment, String tag) {

        FragmentManager fm = getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);
        Fragment fragment2 = fm.findFragmentById(R.id.frameContainer);

        if (fragment != fragment2) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(R.anim.right_enter, R.anim.left_out, R.anim.left_enter, R.anim.right_out);
            transaction.replace(R.id.frameContainer, someFragment, tag);
            transaction.addToBackStack(tag);
            transaction.commit();
        }
    }

    private void chkPermissson() {

        if (ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[0]) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[1]) != PackageManager.PERMISSION_GRANTED)
        //|| ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[2]) != PackageManager.PERMISSION_GRANTED
        //|| ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[3]) != PackageManager.PERMISSION_GRANTED
        //|| ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[4]) != PackageManager.PERMISSION_GRANTED)
        {
            if (ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[0])
                    || ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[1]))
            // || ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[2])
            //|| ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[3])
            //|| ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[4]))
            {
                //Show Information about why you need the permission
                AlertDialog.Builder builder = new AlertDialog.Builder(HomeActivity.this);
                builder.setTitle("Need Multiple Permissions");
                //builder.setMessage("This app needs Camera and Location permissions.");
                builder.setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        ActivityCompat.requestPermissions(HomeActivity.this, permissionsRequired, PERMISSION_CALLBACK_CONSTANT);
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        HomeActivity.this.finish();
                        dialog.cancel();
                    }
                });
                builder.show();
            } else if (permissionStatus.getBoolean(permissionsRequired[0], false)) {
                //Previously Permission Request was cancelled with 'Dont Ask Again',
                // Redirect to Settings after showing Information about why you need the permission
                AlertDialog.Builder builder = new AlertDialog.Builder(HomeActivity.this);
                builder.setTitle("Need Multiple Permissions");
                //builder.setMessage("This app needs Camera and Location permissions.");
                builder.setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        sentToSettings = true;
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivityForResult(intent, REQUEST_PERMISSION_SETTING);
                        Toast.makeText(getBaseContext(), "Go to Permissions to Grant  Camera and Location", Toast.LENGTH_LONG).show();
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                        HomeActivity.this.finish();
                    }
                });
                builder.show();
            } else {
                //just request the permission
                ActivityCompat.requestPermissions(HomeActivity.this, permissionsRequired, PERMISSION_CALLBACK_CONSTANT);
            }

            SharedPreferences.Editor editor = permissionStatus.edit();
            editor.putBoolean(permissionsRequired[0], true);
            editor.apply();
        } else {
            //You already have the permission, just go ahead.
            proceedAfterPermission();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PERMISSION_SETTING) {
            if (ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[0]) == PackageManager.PERMISSION_GRANTED) {
                //Got Permission
                proceedAfterPermission();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CALLBACK_CONSTANT) {
            //check if all permissions are granted
            boolean allgranted = false;
            for (int grantResult : grantResults) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    allgranted = true;
                } else {
                    allgranted = false;
                    break;
                }
            }

            if (allgranted) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        proceedAfterPermission();
                    }
                }, 500);
            } else if (ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[0])
                    || ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[1])) {
                //|| ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[2])
                //|| ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[3])
                //|| ActivityCompat.shouldShowRequestPermissionRationale(HomeActivity.this, permissionsRequired[4])
                AlertDialog.Builder builder = new AlertDialog.Builder(HomeActivity.this);
                builder.setTitle("Need Multiple Permissions");
                //builder.setMessage("This app needs Camera and Location permissions.");
                builder.setPositiveButton("Grant", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        ActivityCompat.requestPermissions(HomeActivity.this, permissionsRequired, PERMISSION_CALLBACK_CONSTANT);
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                        HomeActivity.this.finish();
                    }
                });
                builder.show();
            } else {
                Toast.makeText(getBaseContext(), "Unable to get Permission", Toast.LENGTH_LONG).show();
            }
        }
    }


    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (sentToSettings) {
            if (ActivityCompat.checkSelfPermission(HomeActivity.this, permissionsRequired[0]) == PackageManager.PERMISSION_GRANTED) {
                //Got Permission
                proceedAfterPermission();
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d("onStop", "onStop");
        //Toast.makeText(this, "onStop", Toast.LENGTH_SHORT).show();
        //updateSalesmanStatus(0);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
       // Log.d("onDestroy", "onDestroy");
       // Toast.makeText(this, "onDestroy", Toast.LENGTH_SHORT).show();
        //databaseHandler.close();
        updateSalesmanStatus(0);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d("onPause", "onPause");
        //Toast.makeText(this, "onPause", Toast.LENGTH_SHORT).show();
        //updateSalesmanStatus(0);
    }

    //update salesmna status
    private void updateSalesmanStatus(int status) {    // 0 for 'offline'
        // and 1 for 'online'

        if(SettingsMain.isConnectingToInternet(getApplicationContext())){
            //  SettingsMain.showDilog(getActivity());

            RequestParams params = new RequestParams();
            try{

                SettingsMain settingsMain = new SettingsMain(getApplicationContext());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("status", status);
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getApplicationContext(), UrlController.UPDATE_SALESMAN_STATUS, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    // SettingsMain.hideDilog();
                    Log.d("Info SALESMAN_STATUS", response.toString());

                    try{
                        if(response.length() > 0){
                            if(response.getBoolean("success")){
                                Log.d("messsage in destoy", response.getString("message"));
                            }
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    // SettingsMain.hideDilog();
                    Log.d("Info", errorResponse.toString() + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info", errorResponse.toString() + throwable);
                    // SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info", responseString.toString() + throwable);
                    // SettingsMain.hideDilog();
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
            // SettingsMain.hideDilog();

        }else{
            Log.d("response", "no internet connection");
            //SettingsMain.hideDilog();
        }
    }




    //update login status
    private void updateLoginStatus() {

        if (SettingsMain.isConnectingToInternet(HomeActivity.this)) {

            SettingsMain.showDilog(HomeActivity.this);
            RequestParams params = new RequestParams();
            try{

                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("company_id", settingsMain.getSalesPersonCompnyId());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(HomeActivity.this, UrlController.LOG_OUT_STATUS, params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    SettingsMain.hideDilog();
                    Log.d("response in JSONObject ", response.toString());
                    if (response.length() > 0) {

                        try {
                            Log.d("response in object ", response.toString());

                            if (response.getBoolean("success")) {

                                updateSalesmanStatus(0);

                                settingsMain.setUserLogin("0");
                                settingsMain.setActAsDeliveryPerson(0);
                                settingsMain.setSalesPersonCompnyId("");   //company id
                                settingsMain.setUserName("");  // user name nothing but login details
                                settingsMain.setUserPhone("");  //contact number
                                //settingsMain.setUserEmail("");   //email id
                                settingsMain.setUserPassword("");   //password
                                Bits bits = null;
                                settingsMain.setTodaysBits(bits);

                                settingsMain.setMenuArray(null);
                                settingsMain.setMenuIDArray(null);

                                HomeActivity.this.finish();
                                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                                overridePendingTransition(R.anim.right_enter, R.anim.left_out);

                                try {
                                    //stop update location service intent
                                    stopService(androidLocationServiceIntent);
                                    if(Utils.isRouteLocationServicesRunning(HomeActivity.this)){  //check for service is running or not RouteLocationSevice
                                        //if starts stop it
                                        stopService(new Intent(HomeActivity.this, RouteLocationServices.class))      ;                              }

                                    //end
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                                Toast.makeText(HomeActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();

                            }else{
                                Toast.makeText(HomeActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("info on Login Failure", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("info", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("info", "" + responseString + throwable);
                    SettingsMain.hideDilog();
                }

            });

        }else{
            Toast.makeText(this, getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }

    private void getMenuLists() {

        if (SettingsMain.isConnectingToInternet(HomeActivity.this)) {

            SettingsMain.showDilog(HomeActivity.this);

            RequestParams params = new RequestParams();
            try{

                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("user_id", settingsMain.getUserLogin());

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_get(HomeActivity.this, UrlController.HOME, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            if (response.getBoolean("success")) {
                                Log.d("Info home object", response.toString());
                                HomeActivity.this.setTitle(response.getString("page_title"));

                                int[] myIconList;
                                if(response.getString("user_type").equals("sales person")) {   //id salesperson login then

                                    //icon lists

                                    myIconList = mySalesmanIconList;

                                    /*myIconList = new int[]{R.drawable.ic_home_black_24dp,
                                            R.drawable.ic_my_location_black_24dp,
                                            R.drawable.ic_person_outline_black_24dp,
                                            R.drawable.ic_event_note_black_24dp,
                                            R.drawable.ic_directions_run_black_24dp,
                                            R.drawable.ic_expenses_on_black_24dp,
                                            R.drawable.ic_distribution_black_24dp,
                                            R.drawable.ic_sync_black_24dp,
                                            R.drawable.ic_info_outline_black_24dp,
                                            R.drawable.ic_about_lwsaleswise_black_24dp,
                                            R.drawable.ic_exit_to_app_black_24dp
                                    };*/

                                    //update salesman login status
                                    updateSalesmanStatus(1);  //update status as online

                                }else if(response.getString("user_type").equals("customer admin")){
                                    //icon lists

                                    myIconList = myAdminIconList;

                                    /*myIconList = new int[]{R.drawable.ic_home_black_24dp,
                                            R.drawable.ic_event_note_black_24dp,
                                            R.drawable.ic_my_location_black_24dp,
                                            R.drawable.ic_person_outline_black_24dp,
                                           // R.drawable.ic_event_note_black_24dp,
                                           // R.drawable.ic_directions_run_black_24dp,
                                            R.drawable.ic_info_outline_black_24dp,
                                            R.drawable.ic_about_lwsaleswise_black_24dp,
                                            R.drawable.ic_exit_to_app_black_24dp
                                    };*/
                                }else if(response.getString("user_type").equals("sales person manager")){
                                    //icon lists

                                    myIconList = mySalesManagerIconList;

                                    /*myIconList = new int[]{R.drawable.ic_home_black_24dp,
                                            R.drawable.ic_event_note_black_24dp,
                                            R.drawable.ic_my_location_black_24dp,
                                            R.drawable.ic_person_outline_black_24dp,
                                           // R.drawable.ic_event_note_black_24dp,
                                           // R.drawable.ic_directions_run_black_24dp,
                                            R.drawable.ic_info_outline_black_24dp,
                                            R.drawable.ic_about_lwsaleswise_black_24dp,
                                            R.drawable.ic_exit_to_app_black_24dp
                                    };*/
                                }else{   // if(response.getString("user_type").equals("delivery person"){
                                    myIconList = myDeliveryPersonIconList;
                                }

                                JSONArray menuList = response.getJSONArray("menu");
                                JSONArray menusIDs = response.getJSONArray("$menusIDs");
                                Menu m = navigationView.getMenu();
                                for(int i=0;i<menuList.length();i++){
                                    Log.d("menuList at " + i, menuList.get(i).toString());
                                    Log.d("menusIDs at " + i, ""+ menusIDs.getInt(i));
                                    m.add(0, menusIDs.getInt(i), i, menuList.getString(i)).setIcon(myIconList[i]);

                                    StringBuffer menuNames = new StringBuffer();

                                    //if salemsan login then store menu in sharedpreference
                                    if(response.getString("user_type").equals("sales person") ||
                                            response.getString("user_type").equals("delivery person")) {
                                        settingsMain.setMenuArray(menuList);
                                        settingsMain.setMenuIDArray(menusIDs);
                                    }else{
                                        settingsMain.setMenuArray(null);
                                        settingsMain.setMenuIDArray(null);
                                    }
                                }
                                SettingsMain.hideDilog();

                                if(response.getString("user_type").equals("sales person")){   //if salesperson login then
                                    startFragment(new FragmentHome(), "FragmentHome");
                                }else if(response.getString("user_type").equals("customer admin")){   //and admin login go here
                                    startFragment(new DashBoardFragment(), "DashBoardFragment");
                                }else if(response.getString("user_type").equals("delivery person")){
                                    startFragment(new DeliveryPersonsOrdersFragment(), "DeliveryPersonsOrdersFragment");
                                }else if(response.getString("user_type").equals("sales person manager")){
                                    startFragment(new FragmentHome(), "FragmentHome");
                                }


                                /*HomeActivity.this.setTitle(response.getJSONObject("data").getString("page_title"));

                                menu.findItem(R.id.nav_home).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("home"));
                                menu.findItem(R.id.nav_profile).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("profile"));
                                menu.findItem(R.id.nav_my_orders).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("my_orders"));
                                menu.findItem(R.id.nav_record_activity).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("record_activity"));
                                menu.findItem(R.id.nav_my_routes).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("my_routes"));
                                menu.findItem(R.id.nav_about_company).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("about_company"));
                                menu.findItem(R.id.nav_about_lwsaleswise).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("about_saleswise"));
                                menu.findItem(R.id.nav_logout).setTitle(response.getJSONObject("data").getJSONObject("menu").getString("logout"));*/



                            } else {
                                Toast.makeText(HomeActivity.this, "" + response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    SettingsMain.hideDilog();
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

            });

        } else {
            Toast.makeText(HomeActivity.this, "Internet error", Toast.LENGTH_SHORT).show();
            // SettingsMain.hideDilog();

                if(settingsMain.getUserType().equals("sales person")) {

                    try{

                        JSONArray getMenuList = settingsMain.getMenuArray();
                        JSONArray getMenuIDList = settingsMain.getMenuIDArray();

                        Menu m = navigationView.getMenu();

                        if(getMenuList.length() == getMenuIDList.length() && getMenuList != null && getMenuIDList != null){

                            int[] myIconList = mySalesmanIconList;

                            for(int i=0;i<getMenuList.length();i++){
                                Log.d("getMenuList at " + i, getMenuList.get(i).toString());
                                m.add(0, getMenuIDList.getInt(i), i, getMenuList.getString(i)).setIcon(myIconList[i]);
                            }

                            startFragment(new FragmentHome(), "FragmentHome");

                    /*for(int i=0;i<menuList.length();i++){
                        Log.d("menuList at " + i, menuList.get(i).toString());
                        Log.d("menusIDs at " + i, ""+ menusIDs.getInt(i));

                    }*/
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }else if(settingsMain.getUserType().equals("delivery person")) {


                    try {
                        JSONArray getMenuList = settingsMain.getMenuArray();
                        JSONArray getMenuIDList = settingsMain.getMenuIDArray();

                        Menu m = navigationView.getMenu();

                        if (getMenuList.length() == getMenuIDList.length() && getMenuList != null && getMenuIDList != null) {

                            int[] myIconList = mySalesmanIconList;

                            for (int i = 0; i < getMenuList.length(); i++) {
                                Log.d("getMenuList at " + i, getMenuList.get(i).toString());
                                m.add(0, getMenuIDList.getInt(i), i, getMenuList.getString(i)).setIcon(myIconList[i]);
                            }

                            startFragment(new DeliveryPersonsOrdersFragment(), "DeliveryPersonsOrdersFragment");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
        }
    }



}
