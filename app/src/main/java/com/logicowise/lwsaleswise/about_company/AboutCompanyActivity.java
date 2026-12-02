package com.logicowise.lwsaleswise.about_company;

import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Bits;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;

public class AboutCompanyActivity extends AppCompatActivity {

    SettingsMain settingsMain;
    TextView textViewCmpNameKey, textViewCmpAddresskey, textViewCmpEmailkey, textViewCmpContactKey,
            textViewCmpGSTKey, textViewCmpFSSAIKey;
    TextView textViewCmpNameValue, textViewCmpAddressValue, textViewCmpEmailValue, textViewCmpContactValue,
            textViewCmpGSTValue, textViewCmpFSSAIValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_company);

        setTitle(getResources().getString(R.string.about_lwsalswise));

        //for back btn
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        initView();
        loadCompanyDetails();
    }


    public void initView(){
        settingsMain = new SettingsMain(AboutCompanyActivity.this);

        textViewCmpNameKey = findViewById(R.id.textViewCmpNameKey);
        textViewCmpNameValue = findViewById(R.id.textViewCmpNameValue);
        textViewCmpAddresskey = findViewById(R.id.textViewCmpAddresskey);
        textViewCmpAddressValue = findViewById(R.id.textViewCmpAddressValue);
        textViewCmpEmailkey = findViewById(R.id.textViewCmpEmailkey);
        textViewCmpEmailValue = findViewById(R.id.textViewCmpEmailValue);
        textViewCmpContactKey = findViewById(R.id.textViewCmpContactKey);
        textViewCmpContactValue = findViewById(R.id.textViewCmpContactValue);
        textViewCmpGSTKey = findViewById(R.id.textViewCmpGSTKey);
        textViewCmpGSTValue = findViewById(R.id.textViewCmpGSTValue);
        textViewCmpFSSAIKey = findViewById(R.id.textViewCmpFSSAIKey);
        textViewCmpFSSAIValue = findViewById(R.id.textViewCmpFSSAIValue);
    }

    //load all compan y info
    private void loadCompanyDetails(){
        if(SettingsMain.isConnectingToInternet(AboutCompanyActivity.this)){
            SettingsMain.showDilog(AboutCompanyActivity.this);
            RequestParams params = new RequestParams();
            try{
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(AboutCompanyActivity.this, UrlController.COMPANY_DETAILS, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("COMPANY_DETAILS ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                JSONObject jsonObject = response.getJSONObject("data").getJSONObject("company_details");
                                Log.d("company_details object", jsonObject.toString());

                                //company name
                                textViewCmpNameKey.setText(jsonObject.getJSONObject("company_name").getString("key"));
                                textViewCmpNameValue.setText(jsonObject.getJSONObject("company_name").getString("value"));

                                //address
                                textViewCmpAddresskey.setText(jsonObject.getJSONObject("address").getString("key"));
                                textViewCmpAddressValue.setText(jsonObject.getJSONObject("address").getString("value"));

                                //email
                                textViewCmpEmailkey.setText(jsonObject.getJSONObject("email").getString("key"));
                                textViewCmpEmailValue.setText(jsonObject.getJSONObject("email").getString("value"));

                                //contact
                                textViewCmpContactKey.setText(jsonObject.getJSONObject("mobile").getString("key"));
                                textViewCmpContactValue.setText(jsonObject.getJSONObject("mobile").getString("value"));

                                //gst number
                                textViewCmpGSTKey.setText(jsonObject.getJSONObject("gst_number").getString("key"));
                                textViewCmpGSTValue.setText(jsonObject.getJSONObject("gst_number").getString("value"));

                                //fssai number
                                textViewCmpFSSAIKey.setText(jsonObject.getJSONObject("fssai_number").getString("key"));
                                textViewCmpFSSAIValue.setText(jsonObject.getJSONObject("fssai_number").getString("value"));

                            }else {
                                Toast.makeText(AboutCompanyActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        }catch (Exception e){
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
                    Log.d("COMPANY_DETAILS", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(AboutCompanyActivity.this, String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("COMPANY_DETAILS", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Log.d("COMPANY_DETAILS", responseString);
                }
            });
        }else {
//            SettingsMain.hideDilog();
            Toast.makeText(AboutCompanyActivity.this, "Internet error", Toast.LENGTH_SHORT).show();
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


}
