package com.logicowise.lwsaleswise.salesman_activities.my_expenses;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.Image;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.widget.NestedScrollView;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.ItemExpensesAdapter;
import com.logicowise.lwsaleswise.helper.ExpensesItemClickListner;
import com.logicowise.lwsaleswise.pojo.Expense;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.UrlController;
import com.logicowise.lwsaleswise.utills.Utils;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.conn.ConnectTimeoutException;


public class MyExpensesFragment extends Fragment {

    public MyExpensesFragment() {
        // Required empty public constructor
    }

    View view;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    //ui elements
    //date filter
    TextView from_date, to_date;
    CheckBox check_date_btn;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;
    private SimpleDateFormat dateFormatter;


    //ui elements
    RecyclerView expensesListView;
    SettingsMain settingsMain;
    TextView txtError;
    private ProgressBar progressBar;

    NestedScrollView scrollView;

    boolean isLoading = false, hasNextPage = false;
    int currentPage = 1, nextPage = 1, totalPage = 0;

    ArrayList<Expense> expenseArrayList = new ArrayList<Expense>();
    Button btnAddNewExpenses;

    ItemExpensesAdapter itemExpensesAdapter;

    TextView txtPendingAmount, txtAllowdedAmount, txtRejectedAmount;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_my_expenses, container, false);
        getActivity().setTitle("My Expenses");

        initView();


        btnAddNewExpenses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try{
                    replaceFragment(new AddExpensesFragment(), "AddExpensesFragment");
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        //load more function
        scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if ((scrollY >= (v.getChildAt(v.getChildCount() - 1).getMeasuredHeight() - v.getMeasuredHeight())) &&
                        scrollY > oldScrollY) {

                    try{
                        if (hasNextPage) {
                            if (!isLoading) {
                                isLoading = true;
                                progressBar.setVisibility(View.VISIBLE);
                                loadExpensesLoadMore();
                                Log.d("heeeeeeelo", nextPage + "==" + totalPage);
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                        }
                    }catch(Exception e){
                        e.printStackTrace();
                    }

                }
            }
        });


        //form date oncli
        from_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fromDatePickerDialog.show();
            }
        });

        //to date on click
        to_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toDatePickerDialog.show();
            }
        });

        check_date_btn.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // if (check_date_btn.isChecked()) {
                loadExpensesList();
                // } else {

                //}
            }
        });

        return view;
    }

    public void replaceFragment(Fragment someFragment, String tag) {

        FragmentManager fm = getActivity().getSupportFragmentManager();
        Fragment fragment = fm.findFragmentByTag(tag);
        Fragment fragment2 = fm.findFragmentById(R.id.frameContainer);

        if (fragment != fragment2) {
            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(R.anim.right_enter, R.anim.left_out, R.anim.left_enter, R.anim.right_out);
            transaction.replace(R.id.frameContainer, someFragment, tag);
            transaction.addToBackStack(tag);
            transaction.commit();
        }
    }

    //inititlate all ids
    private void initView() {

        try{
            btnAddNewExpenses = view.findViewById(R.id.btnAddNewExpenses);

            txtPendingAmount = view.findViewById(R.id.txtPendingAmount);
            txtAllowdedAmount = view.findViewById(R.id.txtAllowdedAmount);
            txtRejectedAmount = view.findViewById(R.id.txtRejectedAmount);

            dateFormatter = new SimpleDateFormat("dd-MM-yyyy");
            settingsMain = new SettingsMain(getActivity());

            expensesListView = view.findViewById(R.id.expensesListView);
            expensesListView.setHasFixedSize(true);

            final LinearLayoutManager MyLayoutManager = new LinearLayoutManager(getActivity());
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            expensesListView.setLayoutManager(MyLayoutManager);

            progressBar = view.findViewById(R.id.pb_print_web_page_progress_bar);
            scrollView = view.findViewById(R.id.scrollView);
            check_date_btn = view.findViewById(R.id.check_date_btn);

            txtError = view.findViewById(R.id.txtError);
            txtError.setVisibility(View.GONE);

            from_date = view.findViewById(R.id.from_date);
            to_date = view.findViewById(R.id.to_date);

            //set date to todate and fromdate
            Calendar c = Calendar.getInstance();
            String data = dateFormatter.format(c.getTime());
            to_date.setText(data);
            c.add(Calendar.DAY_OF_MONTH, -1);
            from_date.setText(dateFormatter.format(c.getTime()));

            //open datepicker dialog
            Calendar newCalendar = Calendar.getInstance();
            fromDatePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {

                public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                    Calendar newDate = Calendar.getInstance();
                    newDate.set(year, monthOfYear, dayOfMonth);
                    from_date.setText(dateFormatter.format(newDate.getTime()));
                }

            }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

            toDatePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {

                public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                    Calendar newDate = Calendar.getInstance();
                    newDate.set(year, monthOfYear, dayOfMonth);
                    to_date.setText(dateFormatter.format(newDate.getTime()));
                    //call route list
                    loadExpensesList();
                }

            }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));


            // load initial list of expenses salesmans
            loadExpensesList();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //get expense list
    private void loadExpensesList() {
        if (SettingsMain.isConnectingToInternet(getActivity())) {

            isLoading = false;
            hasNextPage = false;
            currentPage = 1;
            nextPage = 1;
            totalPage = 0;

            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("page", nextPage);

                if (check_date_btn.isChecked()) {
                    params.put("fromDate", Utils.getDateInFormat(from_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                    params.put("toDate", Utils.getDateInFormat(to_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                }else{
                    params.put("fromDate", "");
                    params.put("toDate", "");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_EXPENSES_BY_SALESMAN, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_EXPENSES_BY_SALESM ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    JSONArray exp_list = response.getJSONObject("data").getJSONArray("exp_list");
                                    Log.d("expenses  size ", "" + exp_list.length());

                                    int countOfExpense = exp_list.length();
                                    Log.d("countOfExpense" , "" +  exp_list);

                                    if(countOfExpense < 10){
                                        hasNextPage = false;
                                    }else{
                                        hasNextPage = true;
                                        currentPage ++;
                                        nextPage = currentPage;
                                        Log.d("nextPage " , "" +  nextPage);
                                    }

                                    Expense expense = null;
                                    expenseArrayList.clear();

                                    for (int i = 0; i < exp_list.length(); i++) {
                                        JSONObject expObj = exp_list.getJSONObject(i);
                                        Log.d("expObj at " + i, expObj.toString());

                                        expense = new Expense();
                                        expense.setId(expObj.getInt("id"));
                                        expense.setDate(expObj.getString("date"));    //date
                                        expense.setCatId(expObj.getInt("expense_cat_id"));    // category id
                                        expense.setLatitude(expObj.getDouble("lat"));
                                        expense.setLongitude(expObj.getDouble("lng"));
                                        expense.setAmount(expObj.getDouble("amount"));
                                        expense.setAmount(expObj.getDouble("amount"));
                                        expense.setNote(expObj.getString("note"));
                                        expense.setAttchment(expObj.getString("attchment"));
                                        expense.setAttchmentPath(expObj.getString("attchment_path"));
                                        expense.setStatus(expObj.getString("status"));
                                        expense.setReason(expObj.getString("reason"));
                                        expense.setCategoryName(expObj.getString("name"));

                                        expenseArrayList.add(expense);
                                    }

                                    /*txtAllowdedAmount.setText("" + response.getJSONObject("data").getDouble("pending_amt"));
                                    txtRejectedAmount.setText("" + response.getJSONObject("data").getDouble("rejected_amt"));
                                    txtPendingAmount.setText("" + response.getJSONObject("data").getDouble("allowded_amt"));*/

                                    txtAllowdedAmount.setText("" + response.getJSONObject("data").getDouble("allowded_amt"));
                                    txtRejectedAmount.setText("" + response.getJSONObject("data").getDouble("rejected_amt"));
                                    txtPendingAmount.setText("" + response.getJSONObject("data").getDouble("pending_amt"));


                                    expensesListView.setVisibility(View.VISIBLE);
                                    txtError.setVisibility(View.GONE);
                                    showExpensesList(expenseArrayList);

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                                expensesListView.setVisibility(View.GONE);
                                txtError.setVisibility(View.VISIBLE);
                                txtError.setText("" + response.get("message").toString());
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }

                        } catch (Exception e) {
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
                    Log.d("GET_EXPENSES_BY_SALESM", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("GET_EXPENSES_BY_SALESM", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Log.d("GET_EXPENSES_BY_SALESM", responseString);
                }
            });
        } else {
//            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadExpensesLoadMore() {
        if (SettingsMain.isConnectingToInternet(getActivity())) {
            SettingsMain.showDilog(getActivity());
            RequestParams params = new RequestParams();
            try {
                params.put("company_id", settingsMain.getSalesPersonCompnyId());
                params.put("salesman_id", settingsMain.getUserLogin());
                params.put("email", settingsMain.getUserName());
                params.put("password", settingsMain.getUserPassword());
                params.put("page", nextPage);

                if (check_date_btn.isChecked()) {
                    params.put("fromDate", Utils.getDateInFormat(from_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                    params.put("toDate", Utils.getDateInFormat(to_date.getText().toString(), "dd-MM-yyyy", "yyyy-MM-dd"));
                }else{
                    params.put("fromDate", "");
                    params.put("toDate", "");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            UrlController.saleswise_post(getActivity(), UrlController.GET_EXPENSES_BY_SALESMAN, params, new JsonHttpResponseHandler() {

                @Override
                public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                    super.onSuccess(statusCode, headers, response);

                    if (response.length() > 0) {
                        try {
                            Log.d("GET_EXPENSES_BY_SALESM ", "" + response.toString());

                            if (response.getBoolean("success")) {
                                try {
                                    JSONArray exp_list = response.getJSONObject("data").getJSONArray("exp_list");
                                    Log.d("expenses  size ", "" + exp_list.length());

                                    int countOfExpense = exp_list.length();
                                    Log.d("countOfExpense" , "" +  countOfExpense);
                                    if(countOfExpense < 10){
                                        hasNextPage = false;
                                    }else{
                                        hasNextPage = true;
                                        currentPage ++;
                                        nextPage = currentPage;
                                        Log.d("nextPage " , "" +  nextPage);
                                    }

                                    Expense expense = null;
                                    //salesmanRoutesArrayList.clear();

                                    for (int i = 0; i < exp_list.length(); i++) {
                                        JSONObject expObj = exp_list.getJSONObject(i);
                                        Log.d("expObj at " + i, expObj.toString());

                                        expense = new Expense();
                                        expense.setId(expObj.getInt("id"));
                                        expense.setDate(expObj.getString("date"));    //date
                                        expense.setCatId(expObj.getInt("expense_cat_id"));    // category id
                                        expense.setLatitude(expObj.getDouble("lat"));
                                        expense.setLongitude(expObj.getDouble("lng"));
                                        expense.setAmount(expObj.getDouble("amount"));
                                        expense.setAmount(expObj.getDouble("amount"));
                                        expense.setNote(expObj.getString("note"));
                                        expense.setAttchment(expObj.getString("attchment"));
                                        expense.setAttchmentPath(expObj.getString("attchment_path"));
                                        expense.setStatus(expObj.getString("status"));
                                        expense.setReason(expObj.getString("reason"));
                                        expense.setCategoryName(expObj.getString("name"));

                                        expenseArrayList.add(expense);
                                    }

                                    txtAllowdedAmount.setText("" + response.getJSONObject("data").getDouble("allowded_amt"));
                                    txtRejectedAmount.setText("" + response.getJSONObject("data").getDouble("rejected_amt"));
                                    txtPendingAmount.setText("" + response.getJSONObject("data").getDouble("pending_amt"));


                                    expensesListView.setAdapter(itemExpensesAdapter);
                                    itemExpensesAdapter.notifyDataSetChanged();


                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                            } else {
                               // expensesListView.setVisibility(View.GONE);
                               // txtError.setVisibility(View.VISIBLE);
                               // txtError.setText("" + response.get("message").toString());
                                Toast.makeText(getActivity(), response.get("message").toString(), Toast.LENGTH_SHORT).show();
                            }
                            progressBar.setVisibility(View.GONE);

                        } catch (Exception e) {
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
                    Log.d("GET_EXPENSES_BY_SALESM", String.valueOf(throwable instanceof ConnectTimeoutException));
                    Toast.makeText(getActivity(), String.valueOf(throwable instanceof ConnectTimeoutException), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    super.onFailure(statusCode, headers, responseString, throwable);
                    SettingsMain.hideDilog();
                    Log.d("GET_EXPENSES_BY_SALESM", String.valueOf(throwable instanceof ConnectTimeoutException));
                    //Log.d("SALESMAN_ROUTES", responseString);
                }
            });
        } else {
            SettingsMain.hideDilog();
            Toast.makeText(getActivity(), "Internet error", Toast.LENGTH_SHORT).show();
        }
    }



    public void showExpensesList(ArrayList<Expense> data) {
        itemExpensesAdapter = new ItemExpensesAdapter(getActivity(), data);

        if (data.size() > 0 & expensesListView != null) {
            Log.d("item size", "" + data.size());
            expensesListView.setAdapter(itemExpensesAdapter);
        }

        itemExpensesAdapter.setOnItemClickListner(new ExpensesItemClickListner() {
            @Override
            public void onItemClick(Expense expense, int clickOn) {
                if(clickOn == 0){   //view attchment
                    Log.d("attachment", expense.getAttchment());
                    if(!expense.getAttchment().equals("")){
                        showExpenseDetails(expense, clickOn);
                    }else{
                        Toast.makeText(getActivity(), "No Attchment Found", Toast.LENGTH_SHORT).show();
                    }

                }else if(clickOn == 1){    //read rejected reaso
                    if(!expense.getReason().equals("")){
                        showExpenseDetails(expense, clickOn);
                    }else{
                        Toast.makeText(getActivity(), "No Reason Found", Toast.LENGTH_SHORT).show();
                    }

                }
            }
        });

    }


    //show details
    void showExpenseDetails(Expense expense, int clickOn) {

        try{
            final Dialog dialog = new Dialog(getActivity(), R.style.customDialog);
            dialog.setCanceledOnTouchOutside(true);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.alert_view_expense_details);
            dialog.setTitle("Package Details");

            //noinspection ConstantConditions
            //dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.parseColor("#00000000")));

            TextView details = dialog.findViewById(R.id.txtRejectedReason);
            TextView dialogHeading = dialog.findViewById(R.id.txtheading);
            Button Cancel = dialog.findViewById(R.id.btnCancel);
            ImageView viewAttchment = dialog.findViewById(R.id.imgViewAttchment);
            ScrollView scrollView = dialog.findViewById(R.id.scrollView);

            if(clickOn == 0){   //view attchment
                dialogHeading.setText("Expense Attachment");

                viewAttchment.setVisibility(View.VISIBLE);
                scrollView.setVisibility(View.GONE);

                if(!expense.getAttchment().equals("")){
                    Log.d("attchment path", expense.getAttchmentPath());
                    if (!TextUtils.isEmpty(expense.getAttchmentPath())) {
                        Picasso.with(getActivity()).load(expense.getAttchmentPath())
                                .error(R.mipmap.ic_launcher)
                                .into(viewAttchment);
                    }else{
                        Toast.makeText(getActivity(), "No Attchment Found", Toast.LENGTH_SHORT).show();
                    }
                }else{
                    Toast.makeText(getActivity(), "No Attchment Found", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }

                
            }else if(clickOn == 1){   //read rejectde reason

                dialogHeading.setText("Expense Rejected Reason");
                viewAttchment.setVisibility(View.GONE);
                scrollView.setVisibility(View.VISIBLE);

                details.setText("" + expense.getReason());
            }

            Cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    dialog.dismiss();
                }
            });

            dialog.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }





}
