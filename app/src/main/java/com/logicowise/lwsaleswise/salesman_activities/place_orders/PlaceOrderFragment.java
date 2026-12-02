package com.logicowise.lwsaleswise.salesman_activities.place_orders;


import android.app.Activity;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Spinner;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.adapter.CardViewAdapter;
import com.logicowise.lwsaleswise.dbmodel.ProdCategoryDAO;
import com.logicowise.lwsaleswise.dbmodel.ProductsDAO;
import com.logicowise.lwsaleswise.pojo.ProdCategory;
import com.logicowise.lwsaleswise.pojo.Products;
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

/**
 * A simple {@link Fragment} subclass.
 */
public class PlaceOrderFragment extends DialogFragment {


    public PlaceOrderFragment() {
        // Required empty public constructor
    }

    View view;
    SettingsMain settingsMain;
    public static AutoCompleteTextView search_prod_name;
    public static Spinner search_category_spinner;

    //category elements
    ArrayList<Integer> actualCatIdList = new ArrayList<>();
    JSONArray catsArray = null;

    //products elements
    JSONArray prodArray = null;
    List<String> productsNamesList = new ArrayList<>();
    public static List<Products> allProducts;
    public static RecyclerView recyclerView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_place_order, container, false);

        intiview();
        getAllData();


        //onclik listner of autocomplete textview
        search_prod_name.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                final int index = productsNamesList.indexOf(search_prod_name.getText().toString());
                Products getProd = allProducts.get(index);
                PlaceOrdersActivity.prodList.clear();

                PlaceOrdersActivity.prodList.add(getProd);
                showList(getActivity());
            }
        });

        //add on text chnaged listner of textview
        search_prod_name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                PlaceOrdersActivity.prodList.clear();

                for(int i=0;i< allProducts.size();i++){
                    PlaceOrdersActivity.prodList.add(allProducts.get(i));
                }
                showList(getActivity());
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        //categories spinner
        search_category_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedCatId = actualCatIdList.get(position);
                System.out.println("selected cat id is " + selectedCatId);
                filterData(selectedCatId, getActivity());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        return view;
    }

    private void intiview() {
        try {
            settingsMain = new SettingsMain(getActivity());
            search_prod_name = view.findViewById(R.id.search_prod_name);
            search_category_spinner = view.findViewById(R.id.search_category_spinner);
            recyclerView = view.findViewById(R.id.recyclerView);
            recyclerView.setHasFixedSize(true);
            recyclerView.setNestedScrollingEnabled(false);

            allProducts = new ArrayList<>();

            final GridLayoutManager MyLayoutManager = new GridLayoutManager(getActivity(), 1);
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            recyclerView.setLayoutManager(MyLayoutManager);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void getAllData() {

        try{

            List<Products> offlineProducts = ProductsDAO.open(getActivity()).getAllProducts("");
            List<ProdCategory> offlineCategories = ProdCategoryDAO.open(getActivity()).getAllCategories("");

            Log.d("offline list size ", " " + offlineProducts.size() + " offlineCategories size " + offlineCategories.size());

            if(offlineProducts.size() != 0 && offlineCategories.size() != 0){

                loadOfflineProducts(offlineProducts);
                loadOfflineCategorySpinner(offlineCategories);

            }else {

                if (SettingsMain.isConnectingToInternet(getActivity())) {

                    SettingsMain.showDilog(getActivity());

                    RequestParams params = new RequestParams();

                    try {
                        params.put("company_id", settingsMain.getSalesPersonCompnyId());
                        params.put("salesman_id", settingsMain.getUserLogin());
                        params.put("email", settingsMain.getUserName());
                        params.put("password", settingsMain.getUserPassword());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    UrlController.saleswise_post(getActivity(), UrlController.GET_PRODUCTS, params, new JsonHttpResponseHandler() {
                        @Override
                        public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                            super.onSuccess(statusCode, headers, response);

                            if (response.toString().length() > 0) {
                                try {

                                    if (response.getBoolean("success")) {

                                        if (response.getBoolean("isProductFound")) {
                                            Log.d("Info GET_PRODUCTS", response.toString());
                                            Log.d("Info Product array", response.getJSONObject("data").getJSONArray("products").toString());
                                            prodArray = response.getJSONObject("data").getJSONArray("products");


                                            Products products;
                                            for (int i = 0; i < prodArray.length(); i++) {
                                                JSONObject prodObj = prodArray.getJSONObject(i);
                                                Log.d("product at " + i, prodObj.toString());

                                                products = new Products();
                                                products.setId(prodObj.getInt("id"));
                                                products.setProdName(prodObj.getString("name"));
                                                products.setProdMRP((float) prodObj.getDouble("mrp"));
                                                products.setProdCategory(prodObj.getInt("category_id"));
                                               // if(!String.valueOf(prodObj.getInt("subcategory_id")).equals("null")) {
                                               // String subcategory= String.valueOf(prodObj.getInt("subcategory_id"));
                                              //  if(subcategory!=null) {
                                              //  if(prodObj.isNull(String.valueOf(prodObj.getInt("subcategory_id")))) {
                                               //     products.setProdSubCategory(prodObj.getInt("subcategory_id"));
                                               // }
                                             //   }
                                              // }else{
                                               //     products.setProdSubCategory(0);
                                              //  }


                                                //unit wise prices and
                                                products.setUnitSellPrice(prodObj.getInt("unit_price"));
                                                products.setDozenSellPrice(prodObj.getInt("dozen_price"));
                                                products.setCaseSellPrice(prodObj.getInt("case_price"));
                                                products.setNoOfProductsInCase(prodObj.getInt("case_size"));
                                                products.setProdQtyUnit("unit");
                                                products.setItemCode(prodObj.getInt("item_code"));

                                                //calculate margin
                                                products.setUnitProfitMargin(calculateProfitMargin(prodObj.getInt("unit_price"), (float) prodObj.getDouble("mrp")));
                                                products.setCaseProfitMargin(calculateProfitMargin(prodObj.getInt("case_price"), (float) prodObj.getDouble("mrp")));
                                                products.setDozenProfitMargin(calculateProfitMargin(prodObj.getInt("dozen_price"), (float) prodObj.getDouble("mrp")));

                                                Log.d("setUnitProfitMargin", "" + calculateProfitMargin(prodObj.getInt("unit_price"), (float) prodObj.getDouble("mrp")));
                                                Log.d("setCaseProfitMargin", "" + calculateProfitMargin(prodObj.getInt("case_price"), (float) prodObj.getDouble("mrp")));
                                                Log.d("setDozenProfitMargin", "" + calculateProfitMargin(prodObj.getInt("dozen_price"), (float) prodObj.getDouble("mrp")));
                                                allProducts.add(products);

                                              // productsNamesList.add(prodObj.getString("item_code") + " " +prodObj.getString("name"));
                                                productsNamesList.add(prodObj.getString("name") +" (MRP "+Math.round(prodObj.getDouble("mrp"))+")");
                                                PlaceOrdersActivity.prodList.add(products);
                                            }

                                            Log.d("prodList size ", ""+ PlaceOrdersActivity.prodList.size());

                                            //create and set adapter to autocompletetextview
                                            final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                                                    android.R.layout.simple_dropdown_item_1line, productsNamesList);
                                            search_prod_name.setAdapter(adapter);

                                            //loadProducts(prodArray);
                                        }

                                        if (response.getBoolean("isCategoryFound")) {
                                            Log.d("Info category array", response.getJSONObject("data").getJSONArray("categories").toString());
                                            catsArray = response.getJSONObject("data").getJSONArray("categories");

                                            final List<ProdCategory> categoriesList = new ArrayList<>();
                                            Log.d("catsArray", catsArray.toString());

                                            final List<String> lables = new ArrayList<String>();

                                            lables.add("All");
                                            actualCatIdList.add(0);

                                            //[{"id":"103","image":null,"company_id":"4","slug":null,"code":"","parent_id":"0","name":"test cat"},
                                            // {"id":"104","image":null,"company_id":"4","slug":null,"code":"","parent_id":"103","name":"test cat2"}]
                                            ProdCategory category;
                                            for (int i = 0; i < catsArray.length(); i++) {
                                                JSONObject catObj = catsArray.getJSONObject(i);
                                                Log.d("catobj", String.valueOf(catObj));
                                                category = new ProdCategory();
                                                category.setId(catObj.getInt("id"));
                                                category.setProdCategoryName(catObj.getString("name"));
                                                categoriesList.add(category);

                                                lables.add(catObj.getString("name"));
                                                actualCatIdList.add(catObj.getInt("id"));

                                            }

                                            System.out.println("size of labes ::" + lables.size());
                                            System.out.println("size of categorieslst ::" + categoriesList.size());

                                            // Creating adapter for cat spinner
                                            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, lables);
                                            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
                                            // attaching data adapter
                                            search_category_spinner.setAdapter(dataAdapter);




                                          //  loadCategorySpinner(catsArray);  //load all categories in spinner
                                        }

                                        showList(getActivity());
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
                            Log.d("Info GET_PRODUCTS", errorResponse.toString() + throwable);
                            SettingsMain.hideDilog();
                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                            super.onFailure(statusCode, headers, throwable, errorResponse);
                            Log.d("Info GET_PRODUCTS", errorResponse.toString() + throwable);
                            SettingsMain.hideDilog();
                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                            super.onFailure(statusCode, headers, responseString, throwable);
                            Log.d("Info GET_PRODUCTS", responseString.toString() + throwable);
                            SettingsMain.hideDilog();
                        }

                        @Override
                        public void onFinish() {
                            super.onFinish();
                            // SettingsMain.hideDilog();
                        }

                        @Override
                        public void onCancel() {
                            super.onCancel();
                            //SettingsMain.hideDilog();
                        }
                    });

                } else {
                    Toast.makeText(getActivity(), "" + getString(R.string.error_internet_not_found), Toast.LENGTH_SHORT).show();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private float calculateProfitMargin(float sellPrice, float MRP){
        float margin = 0;

        margin = (MRP - sellPrice)/sellPrice * 100;

        return margin;
    }


    private void loadOfflineProducts(final List<Products> offlineProducts) {

        try {

            Log.d("offlineProducts size ", "" + offlineProducts.size());

            Products products;
            for (int i = 0; i < offlineProducts.size(); i++) {

                products = new Products();
                products.setId(offlineProducts.get(i).getId());
                products.setProdName(offlineProducts.get(i).getProdName());
                products.setProdMRP((float) offlineProducts.get(i).getProdMRP());
                products.setProdCategory(offlineProducts.get(i).getProdCategory());
               // products.setProdSubCategory(offlineProducts.get(i).getProdSubCategory());

                //unit wise prices and
                products.setUnitSellPrice(offlineProducts.get(i).getUnitSellPrice());
                products.setDozenSellPrice(offlineProducts.get(i).getDozenSellPrice());
                products.setCaseSellPrice(offlineProducts.get(i).getCaseSellPrice());
                products.setNoOfProductsInCase(offlineProducts.get(i).getNoOfProductsInCase());
                // products.setProdQtyUnit(offlineProducts.get(i).getProdQtyUnit());
                products.setProdQtyUnit("unit");
                products.setItemCode(offlineProducts.get(i).getItemCode());

                //calculate margin
                products.setUnitProfitMargin(calculateProfitMargin(offlineProducts.get(i).getUnitSellPrice(), (float) offlineProducts.get(i).getProdMRP()));
                products.setCaseProfitMargin(calculateProfitMargin(offlineProducts.get(i).getCaseSellPrice(), (float) offlineProducts.get(i).getProdMRP()));
                products.setDozenProfitMargin(calculateProfitMargin(offlineProducts.get(i).getDozenSellPrice(), (float) offlineProducts.get(i).getProdMRP()));

                allProducts.add(products);
                PlaceOrdersActivity.prodList.add(products);
                productsNamesList.add(offlineProducts.get(i).getItemCode() + " " + offlineProducts.get(i).getProdName());

            }

            Log.d("prodList size ", ""+ PlaceOrdersActivity.prodList.size());

        }catch (Exception e){
            e.printStackTrace();
        }

        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, productsNamesList);
        search_prod_name.setAdapter(adapter);


    }




    //arse cats array and loa cateogry spinner
    private void loadOfflineCategorySpinner(final List<ProdCategory> prodCategoryList) {


        try {
            final List<ProdCategory> categoriesList = new ArrayList<>();
            Log.d("prodCategoryList", prodCategoryList.toString());

            final List<String> lables = new ArrayList<String>();

            lables.add("All");
            actualCatIdList.add(0);

            //[{"id":"103","image":null,"company_id":"4","slug":null,"code":"","parent_id":"0","name":"test cat"},
            // {"id":"104","image":null,"company_id":"4","slug":null,"code":"","parent_id":"103","name":"test cat2"}]
            ProdCategory category;
            for (int i = 0; i < prodCategoryList.size(); i++) {
                category = new ProdCategory();
                category.setId(prodCategoryList.get(i).getId());
                category.setProdCategoryName(prodCategoryList.get(i).getProdCategoryName());
                categoriesList.add(category);

                lables.add(prodCategoryList.get(i).getProdCategoryName());
                actualCatIdList.add(prodCategoryList.get(i).getId());

            }

            System.out.println("size of labes ::" + lables.size());
            System.out.println("size of categorieslst ::" + categoriesList.size());
            // Creating adapter for cat spinner
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getActivity(),R.layout.spinneritem, lables);
            dataAdapter.setDropDownViewResource(R.layout.checkedtextview);
            // attaching data adapter
            search_category_spinner.setAdapter(dataAdapter);


        }catch (Exception e){
            e.printStackTrace();
        }
    }


    //  Shown List of Product as per Category Choose
    public static void filterData(int categoryid, Activity activity) {

        PlaceOrdersActivity.prodList.clear();
        if(categoryid == 0){

            for(int i=0;i<allProducts.size();i++){
                PlaceOrdersActivity.prodList.add(allProducts.get(i));
            }

            showList(activity);
        }else {
            for (int i = 0; i < allProducts.size(); i++) {
                if (allProducts.get(i).getProdCategory() == categoryid /*|| allProducts.get(i).getProdSubCategory()==categoryid*/) {
                    PlaceOrdersActivity.prodList.add(allProducts.get(i));
                }
            }
            System.out.println("Size of prodList is :: " + PlaceOrdersActivity.prodList.size() );
            if(PlaceOrdersActivity.prodList.size() == 0){
                Toast.makeText(activity, "No Products found for selected category", Toast.LENGTH_SHORT).show();
                System.out.println("No items in list");
                for(int i=0;i<allProducts.size();i++){
                    PlaceOrdersActivity.prodList.add(allProducts.get(i));
                }
                search_category_spinner.setSelection(0);
                //  showList(getActivity());
            }else {

                showList(activity);

                PlaceOrdersActivity.tabLayout.getTabAt(1).setText("Your Order" + "("+ PlaceOrdersActivity.cartList.size() + ")");
                Utils.showCartProductList(activity, PlaceOrdersActivity.cartList, OrderListFragment.product_cart_listview);
                System.out.println("Cart size id" + PlaceOrdersActivity.cartList.size());
            }
        }
    }

    public static void showList(Activity activity) {
        if (!PlaceOrdersActivity.prodList.isEmpty()){
            CardViewAdapter adapter = new CardViewAdapter(activity, PlaceOrdersActivity.prodList);
            recyclerView.setAdapter(adapter);
        }
    }


}
