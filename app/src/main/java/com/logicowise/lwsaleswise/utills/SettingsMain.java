package com.logicowise.lwsaleswise.utills;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.widget.TextView;

import com.google.gson.Gson;
import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Bits;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class SettingsMain {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    public static final String PREF_NAME = "com.lwsaleswise";

    private static Dialog dialog1;

    // Constructor
    @SuppressLint("CommitPrefEdits")
    public SettingsMain(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public String getAlertDialogMessage(String type) {
        setAlertDialogMessage("waitMessage", "Please wait...");
        return pref.getString(type, "You Are Not Connected To Internet. Please Check Your Internet Connection and Try Again");
    }

    public void setAlertDialogMessage(String type, String msg) {
        editor.putString(type, msg);
        editor.commit();
    }

    public void setRecordingMessage(String msg){
        editor.putString("recordingMsg",msg);
        editor.commit();
    }

    public String getRecodingMsg(){
        return pref.getString("recordingMsg","");
    }

    public String getKey(String name) {
        return pref.getString(name, "");
    }

    public void setKey(String name, String value) {
        editor.putString(name, value);
        editor.commit();
    }

    public String getAlertDialogTitle(String type) {
        return pref.getString(type, "Logout");
    }

    public void setAlertDialogTitle(String type, String title) {
        editor.putString(type, title);
        editor.commit();
    }

    public String getAlertOkText() {
        return pref.getString("AlertOkText", "OK");
    }

    public void setAlertOkText(String msg) {
        editor.putString("AlertOkText", msg);
        editor.commit();
    }

    public String getAlertCancelText() {
        return pref.getString("AlertCancelText", "CANCEL");
    }

    public void setAlertCancelText(String msg) {
        editor.putString("AlertCancelText", msg);
        editor.commit();
    }

    public void setSalesPersonCompnyId(String company_id) {
        editor.putString("company_id", company_id);
        editor.commit();
    }

    public String getSalesPersonCompnyId() {
        return pref.getString("company_id", "0");
    }

    public void setUserPhone(String userPhone) {
        editor.putString("phone", userPhone);
        editor.commit();
    }

    public String getUserphone() {
        return pref.getString("phone", "0");
    }


    public String getUserImage() {
        return pref.getString("image", "0");
    }

    public void setUserImage(String userImage) {
        editor.putString("image", userImage);
        editor.commit();
    }

    public String getUserLogin() {
        return pref.getString("login", "0");
    }

    public void setUserLogin(String userLogin) {
        editor.putString("login", userLogin);
        editor.commit();
    }

    public String getMainColor() {
        return pref.getString("mainColor", "000000");
    }

    public void setMainColor(String mainColor) {
        editor.putString("mainColor", mainColor);
        editor.commit();
    }

    public String getUserName() {
        return pref.getString("username", "UserName");
    }

    public void setUserName(String userName) {
        editor.putString("username", userName);
        editor.commit();

    }

    /*public String getUserEmail() {
        return pref.getString("useremail", "UserEmail");
    }

    public void setUserEmail(String userEmail) {
        editor.putString("useremail", userEmail);
        editor.commit();
    }*/

    public void setUserType(String UserType) {
        editor.putString("userType", UserType);
        editor.commit();
    }

    public String getUserType() {
        return pref.getString("userType", "0");
    }


    public String getUserPassword() {
        return pref.getString("userPassword", "0");
    }

    public void setUserPassword(String UserPassword) {
        editor.putString("userPassword", UserPassword);
        editor.commit();
    }

    public void setMyOTP(String otp){
        editor.putString("myOTP", otp);
        editor.commit();
    }

    public String getMyOTP() {
        return pref.getString("myOTP", "");
    }

    public void setCurrentMillis(){
        editor.putLong("ExpiredTime", System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30));
        Log.d("setCurrent in setting", "" + System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30));
        editor.commit();
    }

    //set company deatils
    public void setCompanyName(String companyName) {
        editor.putString("company_name", companyName.toUpperCase());
        editor.commit();
    }

    public String getCompanyName() {
        return pref.getString("company_name", "Logicowise Systems Pvt. Ltd.".toUpperCase());
    }

    public void setCompanyAddress(String address) {
        editor.putString("company_address", address.toUpperCase());
        editor.commit();
    }

    public String getCompanyAddress() {
        return pref.getString("company_address", "Dange chowk, Pune".toUpperCase());
    }


    public Long getCurrentMillies(){
        return pref.getLong("ExpiredTime", -1);
    }

    //set todays beat/area id
    public void setTodaysBits(Bits beat) {

        Gson gson = new Gson();
        String json = gson.toJson(beat);
        editor.putString("todays_bits", json);
        editor.commit();
    }

    //get todays bits/area id
    public Bits getTodaysBits() {
        Gson gson = new Gson();
        String json = pref.getString("todays_bits", "");
        Bits obj = gson.fromJson(json, Bits.class);
        return obj;
    }

    /* Checking Internet Connection */
    public static boolean isConnectingToInternet(Context context) {
        ConnectivityManager connectivity = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) {
            NetworkInfo[] info = connectivity.getAllNetworkInfo();
            if (info != null)
                for (NetworkInfo anInfo : info)
                    if (anInfo.getState() == NetworkInfo.State.CONNECTED) {

                        return true;
                    }
        }
        return false;
    }

    public static void showDilog(Context context) {
        SettingsMain settingsMain = new SettingsMain(context);

        Log.d("context for dialog" , context.getPackageName().getClass().getName() );
        //System.out.println("waitMessage :: " + settingsMain.getAlertDialogMessage("waitMessage"));

        dialog1 = new Dialog(context, R.style.AppTheme);
        dialog1.setContentView(R.layout.dilog_progressbar);
        dialog1.setCancelable(false);
        TextView textView = dialog1.findViewById(R.id.id_title);
        textView.setText(settingsMain.getAlertDialogMessage("waitMessage"));
        dialog1.show();
    }

    public static void hideDilog() {
        dialog1.dismiss();
    }

    public static final int MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 123;

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
    public static boolean checkPermission(final Context context) {
        int currentAPIVersion = Build.VERSION.SDK_INT;
        if (currentAPIVersion >= android.os.Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    AlertDialog.Builder alertBuilder = new AlertDialog.Builder(context);
                    alertBuilder.setCancelable(true);
                    alertBuilder.setTitle("Permission necessary");
                    alertBuilder.setMessage("External storage permission is necessary");
                    alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                        }
                    });
                    AlertDialog alert = alertBuilder.create();
                    alert.show();

                } else {
                    ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE);
                }
                return false;
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    public static Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.PNG, 50, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        Log.d("path in settingmain", path);
        return Uri.parse(path);
    }

    public static String getRealPathFromURI(Context inContext, Uri uri) {
        @SuppressLint("Recycle") Cursor cursor = inContext.getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            Log.d("idx", "" + cursor.getString(idx));
            return cursor.getString(idx);

        }
        return "";
    }

    public static void reload(Context context, String tag) {
        try{
            Log.d("reload", tag);
            Fragment frg;
            FragmentManager manager = ((AppCompatActivity) context).getSupportFragmentManager();

            frg = manager.findFragmentByTag(tag);
            final FragmentTransaction ft = manager.beginTransaction();
            ft.detach(frg);
            ft.attach(frg);
            ft.commit();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void setFireBaseId(String value){
        editor.putString("firebaseid", value);
        editor.commit();
    }
    public String getFireBaseId() {
        return pref.getString("firebaseid", "");
    }

    public void setServiceStartTime(){
        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String format = s.format(new Date());

        editor.putString("RouteLocationServices", format);
        Log.d("setCurrent in setting", format);
        editor.commit();
    }

    public String getServiceStartTime(){
        return pref.getString("RouteLocationServices", "");
    }


    public void setMenuArray(JSONArray menuArray){

        if(menuArray != null ){
            editor.putString("menuArray", menuArray.toString());
        }else{
            editor.putString("menuArray", "");
        }

        editor.commit();
    }

    public JSONArray getMenuArray() {

        JSONArray menuArray = null;
        try{

            if(!pref.getString("menuArray", "").equals("")){
                menuArray =  new JSONArray(pref.getString("menuArray", ""));
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        return menuArray;
    }

    public void setMenuIDArray(JSONArray menusIDs){
        if(menusIDs != null){
            editor.putString("menuIDArray", menusIDs.toString());
        }else{
            editor.putString("menuIDArray", "");
        }
        editor.commit();
    }

    public JSONArray getMenuIDArray() {

        JSONArray menuArray = null;
        try{

            if(!pref.getString("menuIDArray", "").equals("")){
                menuArray =  new JSONArray(pref.getString("menuIDArray", ""));
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        return menuArray;
    }

    //as_delivery_person
    public int getActAsDeliveryPerson() {      //  0 - can not act as delivery person , 1 -> act as delivery prson
        return pref.getInt("can_act_as_delivery_person", 0);
    }

    public void setActAsDeliveryPerson(int actAsValue) {   //  0 - can not act as delivery person , 1 -> act as delivery prson
        editor.putInt("can_act_as_delivery_person", actAsValue);
        editor.commit();
    }

}