package com.logicowise.lwsaleswise.salesman_activities.offline_orders;


import android.app.Activity;
import android.os.Bundle;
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
import com.logicowise.lwsaleswise.adapter.OfflineProductListAdapter;
import com.logicowise.lwsaleswise.dbmodel.ProdCategoryDAO;
import com.logicowise.lwsaleswise.dbmodel.ProductsDAO;
import com.logicowise.lwsaleswise.pojo.ProdCategory;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 */
public class OfflineProductListFragment extends Fragment {


    public OfflineProductListFragment() {
        // Required empty public constructor
    }

    View view;
    SettingsMain settingsMain;
    public static AutoCompleteTextView search_prod_name;
    public static Spinner search_category_spinner;

    //category elements
    ArrayList<Integer> actualCatIdList = new ArrayList<>();

    //products elements
    List<String> productsNamesList = new ArrayList<>();
    public static List<Products> allOfflineProducts;
    public static RecyclerView offlineProductsRecyclerView;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_offline_product_list, container, false);

        intiview();
        getAllData();


        //onclik listner of autocomplete textview
        search_prod_name.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
                final int index = productsNamesList.indexOf(search_prod_name.getText().toString());
                Products getProd = OfflinePlaceOrderActivity.offlineProdList.get(index);
                OfflinePlaceOrderActivity.offlineProdList.clear();

                OfflinePlaceOrderActivity.offlineProdList.add(getProd);
                showOfflineProductList(getActivity());
            }
        });

        //add on text chnaged listner of textview
        search_prod_name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                OfflinePlaceOrderActivity.offlineProdList.clear();

                for(int i=0;i< allOfflineProducts.size();i++){
                    OfflinePlaceOrderActivity.offlineProdList.add(allOfflineProducts.get(i));
                }
                showOfflineProductList(getActivity());
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        //search category spinner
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
            offlineProductsRecyclerView = view.findViewById(R.id.recyclerView);
            offlineProductsRecyclerView.setHasFixedSize(true);
            offlineProductsRecyclerView.setNestedScrollingEnabled(false);

            allOfflineProducts = new ArrayList<>();

            final GridLayoutManager MyLayoutManager = new GridLayoutManager(getActivity(), 1);
            MyLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            offlineProductsRecyclerView.setLayoutManager(MyLayoutManager);

        }catch (Exception e){
            e.printStackTrace();
        }
    }


    private void getAllData() {
        try{
            List<Products> offlineProducts = ProductsDAO.open(getActivity()).getAllProducts("");
            loadProducts(offlineProducts);


            List<ProdCategory> offlineCategories = ProdCategoryDAO.open(getActivity()).getAllCategories("");
            loadCategorySpinner(offlineCategories);

            showOfflineProductList(getActivity());


        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void loadProducts(final List<Products> offlineProducts) {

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

                allOfflineProducts.add(products);

                productsNamesList.add(offlineProducts.get(i).getItemCode() + " " + offlineProducts.get(i).getProdName());
                OfflinePlaceOrderActivity.offlineProdList.add(products);
            }

            Log.d("prodList size ", ""+ OfflinePlaceOrderActivity.offlineProdList.size());

        }catch (Exception e){
            e.printStackTrace();
        }

        //create and set adapter to autocompletetextview
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_dropdown_item_1line, productsNamesList);
        search_prod_name.setAdapter(adapter);


    }

    //calculate profit margin
    private float calculateProfitMargin(float sellPrice, float MRP){
        float margin = 0;

        margin = (MRP - sellPrice)/sellPrice * 100;

        return margin;
    }

    public static void showOfflineProductList(Activity activity) {
        if (!OfflinePlaceOrderActivity.offlineProdList.isEmpty()){
            OfflineProductListAdapter adapter = new OfflineProductListAdapter(activity, OfflinePlaceOrderActivity.offlineProdList);
            offlineProductsRecyclerView.setAdapter(adapter);
        }
    }


    private void loadCategorySpinner(final List<ProdCategory> prodCategoryList) {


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

        OfflinePlaceOrderActivity.offlineProdList.clear();
        if(categoryid == 0){

            for(int i=0;i<allOfflineProducts.size();i++){
                OfflinePlaceOrderActivity.offlineProdList.add(allOfflineProducts.get(i));
            }

            showOfflineProductList(activity);

        }else {
            for (int i = 0; i < allOfflineProducts.size(); i++) {
                if (allOfflineProducts.get(i).getProdCategory() == categoryid) {
                    OfflinePlaceOrderActivity.offlineProdList.add(allOfflineProducts.get(i));
                }
            }
            System.out.println("Size of prodList is :: " + OfflinePlaceOrderActivity.offlineProdList.size() );

            if(OfflinePlaceOrderActivity.offlineProdList.size() == 0){
                Toast.makeText(activity, "No Products found for selected category", Toast.LENGTH_SHORT).show();
                System.out.println("No items in list");
                for(int i=0;i<allOfflineProducts.size();i++){
                    OfflinePlaceOrderActivity.offlineProdList.add(allOfflineProducts.get(i));
                }
                search_category_spinner.setSelection(0);
                //  showList(getActivity());
            }else {

                showOfflineProductList(activity);

                OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                //  Activity activity  = (Activity) context;
                Utils.showOfflineCartProductList(activity, OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);
                System.out.println("Cart size id" + OfflinePlaceOrderActivity.offlineCartList.size());
            }
        }
    }


}
