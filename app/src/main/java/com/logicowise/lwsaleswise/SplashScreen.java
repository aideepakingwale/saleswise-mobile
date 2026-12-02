package com.logicowise.lwsaleswise;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.widget.Toast;

import com.logicowise.lwsaleswise.home.HomeActivity;
import com.logicowise.lwsaleswise.signinorup.LoginActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.Base64;
import com.loopj.android.http.JsonHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

public class SplashScreen extends AppCompatActivity {

    Activity activity;
    SettingsMain setting;

    // Splash screen timer
    private static int SPLASH_TIME_OUT = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        activity = this;
        setting = new SettingsMain(this);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        if (!prefs.getBoolean("firstTime", false)) {

            setting.setUserLogin("0");

            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("firstTime", true);
            editor.apply();
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setting.setAlertDialogMessage("confirmMessage","Are you sure you want to do this?");

        setting.setAlertDialogTitle("error", "Error");

        setting.setAlertDialogMessage("internetMessage", "Internet not found" );
        setting.setAlertOkText("Ok");
        setting.setAlertCancelText("Cancel");


       // if(SettingsMain.isConnectingToInternet(SplashScreen.this)){

            new Handler().postDelayed(new Runnable() {

			/*
			 * Showing splash screen with a timer. This will be useful when you
			 * want to show case your app logo / company
			 */

                @Override
                public void run() {
                    // This method will be executed once the timer is over
                    // Start your app main activity
                    if(setting.getUserLogin().equals("0")){   //for first time login
                        System.out.println("user not logged in ");
                        Intent intent = new Intent(SplashScreen.this, LoginActivity.class);
                        startActivity(intent);
                        overridePendingTransition(R.anim.right_enter, R.anim.left_out);

                    }else{   //goto home screen
                        System.out.println("user logged in ");
                        Intent intent = new Intent(SplashScreen.this, HomeActivity.class);
                        startActivity(intent);
                        overridePendingTransition(R.anim.right_enter, R.anim.left_out);
                    }

                    // close this activity
                    finish();
                }
            }, SPLASH_TIME_OUT);

        //}else{
         //   UrlController.alert_InternetNotFound(SplashScreen.this);
       // }
    }
}
