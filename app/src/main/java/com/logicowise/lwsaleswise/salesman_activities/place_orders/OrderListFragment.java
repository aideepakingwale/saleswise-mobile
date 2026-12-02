package com.logicowise.lwsaleswise.salesman_activities.place_orders;


import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.utills.Utils;

/**
 * A simple {@link Fragment} subclass.
 */
public class OrderListFragment extends Fragment {


    public OrderListFragment() {
        // Required empty public constructor
    }

    View view;

    //layout elemets
    public static ListView product_cart_listview;
    int prodPositionInProdList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_order_list, container, false);

        initView();

        product_cart_listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
                //   Toast.makeText(RestoMainActivity.this, "clicked on "+ position, Toast.LENGTH_SHORT).show();

                editProductDetails(position);
            }
        });

        return view;
    }

    private void initView() {
        product_cart_listview = view.findViewById(R.id.product_cart_listview);

        //show cart list when ir calls from edit invoice
        if(PlaceOrdersActivity.getCAllFromValue == Utils.EDIT_INVOICE_VALUE){
            System.out.println("Size of cart list is :: " + PlaceOrdersActivity.cartList.size());
            PlaceOrdersActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + PlaceOrdersActivity.cartList.size() + ")");
            Utils.showCartProductList(getActivity(), PlaceOrdersActivity.cartList, OrderListFragment.product_cart_listview);
        }

    }

    private void editProductDetails(final int prodPositionInCartList) {

        try {

            //get product details from cart list
            Products productDetails = PlaceOrdersActivity.cartList.get(prodPositionInCartList);
            System.out.println("prod name :: " + productDetails.getProdName());
            System.out.println("prod noofquantity :: " + productDetails.getNoOfProducts());

            //get product from prodList
            for(int i=0;i<PlaceOrdersActivity.prodList.size();i++){
                if(productDetails.getProdName().equals(PlaceOrdersActivity.prodList.get(i).getProdName())){
                    prodPositionInProdList = i;   // position in prod list
                    System.out.println("prod position in prod list is :: " + prodPositionInProdList);
                    break;
                }
            }

            AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
            LayoutInflater l = LayoutInflater.from(getActivity());
            final View details = l.inflate(R.layout.alert_for_product, null);

            alertDialog.setView(details);   // set view to dialog
            alertDialog.setCancelable(false);

            //find all ids in dialog
            final EditText prodName = (EditText) details.findViewById(R.id.editproductname);
            prodName.setEnabled(false);
            final EditText prodEnteredQuantity = (EditText) details.findViewById(R.id.editproductquantity);

            //set product details to dialog view
            prodName.setText("" + productDetails.getProdName());
            prodEnteredQuantity.setText("" + productDetails.getNoOfProducts());

            final int finalProdPositionInProdList = prodPositionInProdList;
            alertDialog.setPositiveButton(getString(R.string.btn_ok), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    //get quantity and selling price
                    if(prodEnteredQuantity.getText().toString().equals("") ) {
                        //Toast.makeText(getActivity(), "Please enter correct values 1", Toast.LENGTH_SHORT).show();
                    }else{

                        int enteredQuantity = Integer.parseInt(prodEnteredQuantity.getText().toString());

                        System.out.println("enteredQuantity :: " + enteredQuantity);
                        if(enteredQuantity!= 0) {

                            try {
                                //remove product from cart list
                                PlaceOrdersActivity.cartList.remove(prodPositionInCartList);
                                System.out.println("Porduct removed at pos :: " + prodPositionInCartList);

                                //set noofproduts and total price to prodlist and selling price if changed
                                PlaceOrdersActivity.prodList.get(finalProdPositionInProdList).setNoOfProducts(enteredQuantity);

                                PlaceOrdersActivity.cartList.add(PlaceOrdersActivity.prodList.get(finalProdPositionInProdList));
                                System.out.println("Size of cart list is :: " + PlaceOrdersActivity.cartList.size());

                                PlaceOrdersActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + PlaceOrdersActivity.cartList.size() + ")");
                                //  Activity activity  = (Activity) context;
                                Utils.showCartProductList(getActivity(), PlaceOrdersActivity.cartList, OrderListFragment.product_cart_listview);

                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }else{
                            //Toast.makeText(getActivity(), "Please enter correct values 2", Toast.LENGTH_SHORT).show();
                        }
                    }

                    dialog.dismiss();
                }
            });

            alertDialog.setNegativeButton(getString(R.string.btn_delete), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    //remove product from cart list
                    PlaceOrdersActivity.cartList.remove(prodPositionInCartList);
                    System.out.println("Size of cart list is :: " + PlaceOrdersActivity.cartList.size());
                    System.out.println("Porduct removed at pos :: " + prodPositionInCartList);
                    PlaceOrdersActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + PlaceOrdersActivity.cartList.size() + ")");
                    //  Activity activity  = (Activity) context;
                    Utils.showCartProductList(getActivity(), PlaceOrdersActivity.cartList, OrderListFragment.product_cart_listview);

                    dialog.dismiss();
                }
            });

            alertDialog.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }


}
