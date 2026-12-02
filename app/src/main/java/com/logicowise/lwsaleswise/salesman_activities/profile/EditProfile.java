package com.logicowise.lwsaleswise.salesman_activities.profile;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import cz.msebera.android.httpclient.Header;

public class EditProfile extends Fragment {

    public EditProfile() {
        // Required empty public constructor
    }

    View view;

    //alyout elemets
    SettingsMain settingsMain;
    //TextView  textViewUserName;
    TextView textViewfName, textViewlName, textViewdob,  textViewPhone, textViewEmail, textViewAddress, textViewAadharNo, textViewPanNo;
    Button btnCancel, btnSend;
    EditText editTextfName, editTextlName, editTextdob, editTextPhone, editTextEmail, editTextAddress, editTexAadharNo, editTextPanNo;

    //dob date picker dialog elements
    private DatePickerDialog datePickerDialog;
    private SimpleDateFormat dateFormatter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_edit_profile, container, false);
        getActivity().setTitle("My Profile");
        intiView();
        setAllViewsText();

        editTextdob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                datePickerDialog.show();
            }
        });


        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getActivity().onBackPressed();
            }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData();
               // setAllViewsText();
            }
        });



        return view;
    }

    private void setAllViewsText() {

        //check for internet connectivity
        if(SettingsMain.isConnectingToInternet(getActivity())){

            SettingsMain.showDilog(getActivity());

            RequestParams param = new RequestParams();

            try{
                param.put("saleman_id", settingsMain.getUserLogin());
                param.put("email", settingsMain.getUserName());
                param.put("password", settingsMain.getUserPassword());
            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_PROFILE, param, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("Info getprofile ", response.toString());

                    try {
                        JSONObject jsonObject = response.getJSONObject("data").getJSONObject("profile");
                        Log.d("Profile object", jsonObject.toString());

                       // textViewUserName.setText(jsonObject.getJSONObject("email").getString("value"));
                        //editProfBtn.setText(response.getJSONObject("data").getJSONObject("extra_text").getString("profile_edit_title"));

                        //fname
                        textViewfName.setText(jsonObject.getJSONObject("fname").getString("key"));
                        editTextfName.setText(jsonObject.getJSONObject("fname").getString("value"));
                        editTextfName.setTag(jsonObject.getJSONObject("fname").getString("field_name"));
                        //lname
                        textViewlName.setText(jsonObject.getJSONObject("lname").getString("key"));
                        editTextlName.setText(jsonObject.getJSONObject("lname").getString("value"));
                        editTextlName.setTag(jsonObject.getJSONObject("lname").getString("field_name"));
                        //dob
                        textViewdob.setText(jsonObject.getJSONObject("dob").getString("key"));
                        editTextdob.setText(jsonObject.getJSONObject("dob").getString("value"));
                        editTextdob.setTag(jsonObject.getJSONObject("dob").getString("field_name"));
                        //mobile
                        textViewPhone.setText(jsonObject.getJSONObject("mobile").getString("key"));
                        editTextPhone.setText(jsonObject.getJSONObject("mobile").getString("value"));
                        editTextPhone.setTag(jsonObject.getJSONObject("mobile").getString("field_name"));
                        //email
                        textViewEmail.setText(jsonObject.getJSONObject("email").getString("key"));
                        editTextEmail.setText(jsonObject.getJSONObject("email").getString("value"));
                        editTextEmail.setTag(jsonObject.getJSONObject("email").getString("field_name"));
                        //address
                        textViewAddress.setText(jsonObject.getJSONObject("address").getString("key"));
                        editTextAddress.setText(jsonObject.getJSONObject("address").getString("value"));
                        editTextAddress.setTag(jsonObject.getJSONObject("address").getString("field_name"));
                        //aadhar card
                        textViewAadharNo.setText(jsonObject.getJSONObject("aadhar_no").getString("key"));
                        editTexAadharNo.setText(jsonObject.getJSONObject("aadhar_no").getString("value"));
                        editTexAadharNo.setTag(jsonObject.getJSONObject("aadhar_no").getString("field_name"));
                        //pan card details
                        textViewPanNo.setText(jsonObject.getJSONObject("pan_no").getString("key"));
                        editTextPanNo.setText(jsonObject.getJSONObject("pan_no").getString("value"));
                        editTextPanNo.setTag(jsonObject.getJSONObject("pan_no").getString("field_name"));

                        //button
                        btnCancel.setText(response.getJSONObject("data").getJSONObject("extra_text").getString("cancel_data_btn"));
                        btnSend.setText(response.getJSONObject("data").getJSONObject("extra_text").getString("send_data_btn"));

                    }catch (Exception e){
                        e.printStackTrace();
                    }


                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info getprofile ", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info getprofile ", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info getprofile ", "" + responseString + throwable);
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
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }
    }

    private void intiView() {

        settingsMain = new SettingsMain(getActivity());

        //keys
       // textViewUserName = view.findViewById(R.id.text_viewName);
        textViewfName = view.findViewById(R.id.textViewfName);
        textViewlName = view.findViewById(R.id.textViewlName);
        textViewdob = view.findViewById(R.id.textViewdob);
        textViewPhone = view.findViewById(R.id.textViewPhone);
        textViewEmail = view.findViewById(R.id.textViewEmail);
        textViewAddress = view.findViewById(R.id.textViewAddress);
        textViewAadharNo = view.findViewById(R.id.textViewAadharNo);
        textViewPanNo = view.findViewById(R.id.textViewPanNo);

        //buttons
        btnCancel = view.findViewById(R.id.textViewCancel);
        btnSend = view.findViewById(R.id.textViewSend);

        //edittexts
        editTextfName = view.findViewById(R.id.editTextfName);
        editTextlName = view.findViewById(R.id.editTextlName);
        editTextdob = view.findViewById(R.id.editTextdob);;
        editTextPhone = view.findViewById(R.id.editTextPhone);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextEmail.setEnabled(false);
        editTextAddress = view.findViewById(R.id.editTextAddress);
        editTexAadharNo = view.findViewById(R.id.editTexAadharNo);
        editTextPanNo = view.findViewById(R.id.editTextPanNo);
        dateFormatter = new SimpleDateFormat("yyyy-dd-MM");
        //initialize date picker
        Calendar newCalendar = Calendar.getInstance();
        datePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                editTextdob.setText(dateFormatter.format(newDate.getTime()));
            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));


    }


    private void sendData() {

        //check for internet connectivity
        if(SettingsMain.isConnectingToInternet(getActivity())){

            SettingsMain.showDilog(getActivity());

            RequestParams param = new RequestParams();

            try{

                //lastname=person&pan_no=SD&dob=1993-10-11&company_id=4&mobile=9096230024&
                //email=piyushjangle10@gmail.com&salesman_id=12&firstname=sales&aadhar_no=123
                param.put("email", settingsMain.getUserName());
                param.put("password", settingsMain.getUserPassword());
                param.put("saleman_id", settingsMain.getUserLogin());
                param.put("company_id", settingsMain.getSalesPersonCompnyId());
                param.put(editTextfName.getTag().toString(), editTextfName.getText().toString());
                param.put(editTextlName.getTag().toString(), editTextlName.getText().toString());
                param.put(editTextdob.getTag().toString(), editTextdob.getText().toString());
                param.put(editTextPhone.getTag().toString(), editTextPhone.getText().toString());
                param.put(editTextEmail.getTag().toString(), editTextEmail.getText().toString());
                param.put(editTextAddress.getTag().toString(), editTextAddress.getText().toString());
                param.put(editTexAadharNo.getTag().toString(), editTexAadharNo.getText().toString());
                param.put(editTextPanNo.getTag().toString(), editTextPanNo.getText().toString());


            }catch (Exception e){
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.UPDATE_PROFILE, param, new JsonHttpResponseHandler(){
                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    Log.d("Info updateProfile ", response.toString());
                    if (response.length() > 0) {

                        try {
                            if (response.getBoolean("success")) {
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                                SettingsMain.reload(getActivity(), "EditProfile");
                            } else {
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            SettingsMain.hideDilog();
                        }
                    }
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info updateProfile 1 ", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                    super.onFailure(statusCode, headers, throwable, errorResponse);
                    Log.d("Info updateProfile 2 ", "" + errorResponse + throwable);
                    SettingsMain.hideDilog();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    Log.d("Info updateProfile 3", "" + responseString + throwable);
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
            Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
        }
    }



}
