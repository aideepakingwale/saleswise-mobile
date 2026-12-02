package com.logicowise.lwsaleswise.signinorup;

import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.home.HomeActivity;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cz.msebera.android.httpclient.Header;

/**
 * A login screen that offers login via email/password.
 */
public class LoginActivity extends AppCompatActivity {

        // UI references.
    private AutoCompleteTextView mEmailView;
    private EditText mPasswordView;

    private View mLoginFormView;
    SettingsMain settingsMain;
    private Button mEmailSignInButton;
    LinearLayout email_login_form;
    private static Animation shakeAnimation;
    TextView forgot_password;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        // Set up the login form.
        initView();
        mEmailSignInButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                saleswise_checkValidation();
            }
        });

        //forgot_password btn click
        forgot_password.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgotPassAlert();
            }
        });

    }

    private void initView() {

        mEmailView = (AutoCompleteTextView) findViewById(R.id.email);
        mPasswordView = (EditText) findViewById(R.id.password);
        mEmailSignInButton = (Button) findViewById(R.id.email_sign_in_button);
        email_login_form = findViewById(R.id.email_login_form);
        mLoginFormView = findViewById(R.id.login_form);
        forgot_password = findViewById(R.id.forgot_password);

        settingsMain = new SettingsMain(LoginActivity.this);
        // Load ShakeAnimation
        shakeAnimation = AnimationUtils.loadAnimation(LoginActivity.this,
                R.anim.shake);
    }


    private void proceedLogin(final String emailId, final String pswd) {
        Log.d("entries are ", emailId + " And " + pswd);

        if (SettingsMain.isConnectingToInternet(LoginActivity.this)) {

            SettingsMain.showDilog(LoginActivity.this);
            RequestParams params = new RequestParams();
            try{

                params.put("email", emailId);//username
                params.put("password", pswd);

            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(LoginActivity.this, UrlController.LOGIN, params, new JsonHttpResponseHandler(){

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    SettingsMain.hideDilog();
                    Log.d("response in JSONObject ", response.toString());
                    if (response.length() > 0) {

                        try {
                            Log.d("response in object ", response.toString());

                            if (response.getBoolean("success")) {

                                Toast.makeText(LoginActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();

                                settingsMain.setUserLogin(response.getJSONObject("data").getString("user_id"));   //user id
                                settingsMain.setActAsDeliveryPerson(response.getJSONObject("data").getInt("as_delivery_person"));   //as_delivery_person
                                settingsMain.setSalesPersonCompnyId(response.getJSONObject("data").getString("company_id"));   //company id
                               // settingsMain.setUserImage(response.getJSONObject("data").getString("profile_img"));
                                settingsMain.setUserName(emailId);  // user name nothing but login details
                                settingsMain.setUserPhone(response.getJSONObject("data").getString("mobile"));  //contact number
                                //settingsMain.setUserEmail(response.getJSONObject("data").getString("email"));   //email id
                                settingsMain.setUserPassword(response.getJSONObject("data").getString("password"));   //password
                                settingsMain.setUserType(response.getJSONObject("data").getString("usertype"));   //usertype  sales_person or customer_admin

                                //set company details
                                settingsMain.setCompanyName(response.getJSONObject("company_details").getString("company_name") + "\n");
                                String address = response.getJSONObject("company_details").getString("address") + "\n" +
                                        response.getJSONObject("company_details").getString("city") + "\n" +
                                        response.getJSONObject("company_details").getString("state") + "\n" +
                                        "CONTACT: " + response.getJSONObject("company_details").getString("mobile") + "\n" +
                                        "GSTIN: " + response.getJSONObject("company_details").getString("gst_number") + "\n" +
                                        "FSSAI: " + response.getJSONObject("company_details").getString("fssai_number");
                                settingsMain.setCompanyAddress(address);


                                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                startActivity(intent);
                                LoginActivity.this.overridePendingTransition(R.anim.right_enter, R.anim.left_out);

                                LoginActivity.this.finish();
                            }else{
                                Toast.makeText(LoginActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();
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


/*
            UrlController.saleswise_get(LoginActivity.this, UrlController.login, params, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);
                    Log.d("Response JSONObject", response.toString());
                    SettingsMain.hideDilog();
                }

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                    super.onSuccess(statusCode, headers, response);
                    SettingsMain.hideDilog();
                    Log.d("Response JSONArray", response.toString());
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);

                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onSuccess(int statusCode, Header[] headers, String responseString) {
                    super.onSuccess(statusCode, headers, responseString);
                    SettingsMain.hideDilog();
                }
            });
*/

        }else{
            Toast.makeText(this, getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }

    }


    private void saleswise_checkValidation() {
        // Get email id and password
        String getEmailId = mEmailView.getText().toString();
        String getPassword = mPasswordView.getText().toString();

        // Check patter for phone
        Pattern p = Pattern.compile(Utils.regEx);

        Matcher m = p.matcher(getEmailId);

        // Check for both field is empty or not
        if (getEmailId.equals("") || getEmailId.length() == 0
                || getPassword.equals("") || getPassword.length() == 0) {
            email_login_form.startAnimation(shakeAnimation);
            mEmailView.setError("!");
            mPasswordView.setError("!");
        }
        // Check if emails number is valid or not
        /*else if (!m.find()) {
            mEmailView.setError("Enter correct contact number!");
        }*/
        // Else do bapp_login and do your stuff
        else {
            proceedLogin(getEmailId, getPassword);
        }

    }

    private void showForgotPassAlert(){

        final android.app.AlertDialog alert = new android.app.AlertDialog.Builder(LoginActivity.this).create();
        LayoutInflater lf = LayoutInflater.from(LoginActivity.this);
        View view = lf.inflate(R.layout.alert_forgot_password, null);
        alert.setView(view);
        alert.setCancelable(false);

        //alert.setTitle("Forgot Password");

        final EditText registered_emailid = view.findViewById(R.id.registered_emailid);
        TextView backToLoginBtn = view.findViewById(R.id.backToLoginBtn);
        TextView forgot_button = view.findViewById(R.id.forgot_button);
        TextView txtError = view.findViewById(R.id.txtError);

        txtError.setVisibility(View.GONE);

        //forgot password btn
        forgot_button.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                forgotBtnTask(registered_emailid);
            }
        });

        //cancel btn
        backToLoginBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                alert.dismiss();
            }
        });

        alert.show();

    }


    private void forgotBtnTask(EditText emailId) {
        String getEmailId = emailId.getText().toString();

        // Pattern for email id validation
        Pattern p = Pattern.compile(Utils.regEx);

        // Match the pattern
        Matcher m = p.matcher(getEmailId);

        // First check if email id is not null else show error toast
        if (getEmailId.equals("") || getEmailId.length() == 0) {
            emailId.setError("email id is not valid");
            // Check if email id is valid or not
        }else if (!m.find()) {
            emailId.setError("email id is not valid");
            // Else submit email id and fetch passwod or do your stuff
        }else {
            chngePswrd(getEmailId);
        }
    }


    private void chngePswrd(String emilId) {

        if (SettingsMain.isConnectingToInternet(LoginActivity.this)) {

            SettingsMain.showDilog(LoginActivity.this);

            RequestParams params = new RequestParams();
            try {
                params.put("email", emilId);
            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(LoginActivity.this, UrlController.FORGOT_PASSWORD, params, new JsonHttpResponseHandler() {
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    // If the response is JSONObject instead of expected JSONArray

                    if (response.length() > 0) {

                        try {
                            Log.d("FORGOT_PASSWORD", response.toString());
                            if (response.getBoolean("success")) {
                                Toast.makeText(LoginActivity.this, response.get("message").toString(), Toast.LENGTH_LONG).show();
                                SettingsMain.hideDilog();
                                //emailId.setText("");

                            } else {
                                Toast.makeText(LoginActivity.this, response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            SettingsMain.hideDilog();
                        }
                    }
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable
                        throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("info", "" + errorResponse + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String
                        responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("info", "" + responseString + throwable);
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray
                        errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    SettingsMain.hideDilog();
                    Log.d("info", "" + errorResponse + throwable);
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
        } else

        {
           // SettingsMain.hideDilog();
            Toast.makeText(LoginActivity.this, "Internet error", Toast.LENGTH_SHORT).show();
        }


    }




}

