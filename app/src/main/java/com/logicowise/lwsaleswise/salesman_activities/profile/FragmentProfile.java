package com.logicowise.lwsaleswise.salesman_activities.profile;


import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONArray;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

/**
 * A simple {@link Fragment} subclass.
 */
public class FragmentProfile extends Fragment {


    public FragmentProfile() {
        // Required empty public constructor
    }

    //layout elements
    SettingsMain settingsMain;
    TextView text_viewName, editProfBtn;

    //all keys
    TextView textViewfnamekey, textViewfNameValue, textViewlnamekey, textViewlNameValue, textViewdobkey, textViewdobValue,
            textViewPhoneKey, textViewPhoneValue, textViewEmailKey, textViewEmailValue, textViewAddressKey, textViewAddressValue,
            textViewAadharCardKey, textViewAadharCardValue, textViewPanCardKey, textViewPanCardValue;

    ImageView imageViewProfile;

    View view;

    //change password layout elements
    TextView btnChangePwd;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_profile, container, false);
        getActivity().setTitle("My Profile");
        initView();

        editProfBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                replaceFragment(new EditProfile(), "EditProfile");
            }
        });


        //change password clik listner
        btnChangePwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDilogChangePassword();
            }
        });

        return view;
    }

    private void initView() {

        settingsMain = new SettingsMain(getActivity());
        text_viewName = view.findViewById(R.id.text_viewName);   //view username
        editProfBtn = view.findViewById(R.id.editProfile);   //edit profile btn
       // imageViewProfile = view.findViewById(R.id.image_view);   //change user image profile

        //key values
        textViewfnamekey = view.findViewById(R.id.textViewfnamekey);
        textViewfNameValue = view.findViewById(R.id.textViewfNameValue);
        textViewlnamekey = view.findViewById(R.id.textViewlnamekey);
        textViewlNameValue = view.findViewById(R.id.textViewlNameValue);
        textViewdobkey = view.findViewById(R.id.textViewdobkey);
        textViewdobValue = view.findViewById(R.id.textViewdobValue);
        textViewPhoneKey = view.findViewById(R.id.textViewPhoneKey);
        textViewPhoneValue = view.findViewById(R.id.textViewPhoneValue);
        textViewEmailKey = view.findViewById(R.id.textViewEmailKey);
        textViewEmailValue = view.findViewById(R.id.textViewEmailValue);
        textViewAddressKey = view.findViewById(R.id.textViewAddressKey);
        textViewAddressValue = view.findViewById(R.id.textViewAddressValue);
        textViewAadharCardKey = view.findViewById(R.id.textViewAadharCardKey);
        textViewAadharCardValue = view.findViewById(R.id.textViewAadharCardValue);
        textViewPanCardKey = view.findViewById(R.id.textViewPanCardKey);
        textViewPanCardValue = view.findViewById(R.id.textViewPanCardValue);
        btnChangePwd = view.findViewById(R.id.textViewChangePwd);

        setAllViewsText();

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

                        text_viewName.setText(jsonObject.getJSONObject("email").getString("value"));
                        editProfBtn.setText(response.getJSONObject("data").getJSONObject("extra_text").getString("profile_edit_title"));

                        //fname
                        textViewfnamekey.setText(jsonObject.getJSONObject("fname").getString("key"));
                        textViewfNameValue.setText(jsonObject.getJSONObject("fname").getString("value"));
                        //lname
                        textViewlnamekey.setText(jsonObject.getJSONObject("lname").getString("key"));
                        textViewlNameValue.setText(jsonObject.getJSONObject("lname").getString("value"));
                        //dob
                        textViewdobkey.setText(jsonObject.getJSONObject("dob").getString("key"));
                        textViewdobValue.setText(jsonObject.getJSONObject("dob").getString("value"));
                        //mobile
                        textViewPhoneKey.setText(jsonObject.getJSONObject("mobile").getString("key"));
                        textViewPhoneValue.setText(jsonObject.getJSONObject("mobile").getString("value"));
                        //email
                        textViewEmailKey.setText(jsonObject.getJSONObject("email").getString("key"));
                        textViewEmailValue.setText(jsonObject.getJSONObject("email").getString("value"));
                        //address
                        textViewAddressKey.setText(jsonObject.getJSONObject("address").getString("key"));
                        textViewAddressValue.setText(jsonObject.getJSONObject("address").getString("value"));
                        //aadhar card
                        textViewAadharCardKey.setText(jsonObject.getJSONObject("aadhar_no").getString("key"));
                        textViewAadharCardValue.setText(jsonObject.getJSONObject("aadhar_no").getString("value"));
                        //pan card details
                        textViewPanCardKey.setText(jsonObject.getJSONObject("pan_no").getString("key"));
                        textViewPanCardValue.setText(jsonObject.getJSONObject("pan_no").getString("value"));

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

    public void replaceFragment(Fragment someFragment, String tag) {
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        transaction.setCustomAnimations(R.anim.right_enter, R.anim.left_out, R.anim.left_enter, R.anim.right_out);
        transaction.replace(R.id.frameContainer, someFragment, tag);
        transaction.addToBackStack(tag);
        transaction.commit();
    }


    void showDilogChangePassword() {

        final Dialog dialog = new Dialog(getActivity(), R.style.customDialog);
        dialog.setCanceledOnTouchOutside(true);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_change_password);
        //noinspection ConstantConditions

        Button Send = dialog.findViewById(R.id.send_button);
        Button Cancel = dialog.findViewById(R.id.cancel_button);

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.parseColor("#00000000")));


        final EditText editTextOld = dialog.findViewById(R.id.editText);
        final EditText editTextNew = dialog.findViewById(R.id.editText2);
        final EditText editTextConfirm = dialog.findViewById(R.id.editText3);

        Send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (!TextUtils.isEmpty(editTextOld.getText().toString()) &&
                        !TextUtils.isEmpty(editTextNew.getText().toString()) &&
                        !TextUtils.isEmpty(editTextConfirm.getText().toString())) {

                    if (editTextNew.getText().toString().equals(editTextConfirm.getText().toString())) {

                        if (SettingsMain.isConnectingToInternet(getActivity())) {

                            SettingsMain.showDilog(getActivity());

                            RequestParams params = new RequestParams();
                            try {
                                params.put("old_pass", editTextOld.getText().toString());
                                params.put("new_pass", editTextNew.getText().toString());
                                params.put("new_pass_con", editTextConfirm.getText().toString());
                                params.put("salesman_id", settingsMain.getUserLogin());
                                params.put("email", settingsMain.getUserName());
                                params.put("password", settingsMain.getUserPassword());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            UrlController.saleswise_post(getActivity(), UrlController.RESET_PASSWORD, params, new JsonHttpResponseHandler() {
                                @Override
                                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                                    // If the response is JSONObject instead of expected JSONArray

                                    Log.d("RESET_PASSWORD", response.toString());

                                    if (response.length() > 0) {

                                        try {
                                            if (response.getBoolean("success")) {
                                                dialog.dismiss();
                                                Log.d("nw pass", response.getJSONObject("data").getString("password"));
                                                settingsMain.setUserPassword(response.getJSONObject("data").getString("password"));
                                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                                            } else {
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
                                public void onFailure(int statusCode, Header[] headers, Throwable
                                        throwable, JSONObject errorResponse) {
                                    super.onFailure(statusCode, headers, throwable, errorResponse);
                                    SettingsMain.hideDilog();
                                    Log.d("info", "" + errorResponse + throwable);
                                    Toast.makeText(getActivity(), throwable.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                                    super.onFailure(statusCode, headers, responseString, throwable);
                                    SettingsMain.hideDilog();
                                    Log.d("info", "" + responseString + throwable);
                                    Toast.makeText(getActivity(), throwable.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                                    super.onFailure(statusCode, headers, throwable, errorResponse);
                                    SettingsMain.hideDilog();
                                    Toast.makeText(getActivity(), throwable.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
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
                        } else {
                            SettingsMain.hideDilog();
                            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        try {
                            Toast.makeText(getActivity(), "Password Does not match", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }else{
                    Toast.makeText(getActivity(), "Please Fill All Values", Toast.LENGTH_SHORT).show();
                }
            }
        });

        Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }


}
