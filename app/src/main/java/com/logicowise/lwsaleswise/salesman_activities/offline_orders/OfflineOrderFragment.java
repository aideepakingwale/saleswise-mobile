package com.logicowise.lwsaleswise.salesman_activities.offline_orders;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.Fragment;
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
public class OfflineOrderFragment extends Fragment {


    public OfflineOrderFragment() {
        // Required empty public constructor
    }

    View view;

    //layout elemets
    public static ListView offlineProductCartListview;
    int prodPositionInProdList;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_offline_order, container, false);

        initView();

        offlineProductCartListview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
                //   Toast.makeText(RestoMainActivity.this, "clicked on "+ position, Toast.LENGTH_SHORT).show();
                editProductDetails(position);
            }
        });

        return view;
    }

    private void initView() {
        offlineProductCartListview = view.findViewById(R.id.product_cart_listview);

        //show cart list when ir calls from edit invoice
        /*if(OfflinePlaceOrderActivity.getCAllFromValue == Utils.EDIT_INVOICE_VALUE){
            System.out.println("Size of cart list is :: " + PlaceOrdersActivity.cartList.size());
            PlaceOrdersActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + PlaceOrdersActivity.cartList.size() + ")");
            Utils.showCartProductList(getActivity(), PlaceOrdersActivity.cartList, OrderListFragment.product_cart_listview);
        }*/

    }


    private void editProductDetails(final int prodPositionInCartList) {

        try {

            //get product details from cart list
            Products productDetails = OfflinePlaceOrderActivity.offlineCartList.get(prodPositionInCartList);
            System.out.println("prod name :: " + productDetails.getProdName());
            System.out.println("prod noofquantity :: " + productDetails.getNoOfProducts());

            //get product from prodList
            for(int i=0;i<OfflinePlaceOrderActivity.offlineProdList.size();i++){
                if(productDetails.getProdName().equals(OfflinePlaceOrderActivity.offlineProdList.get(i).getProdName())){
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
                                OfflinePlaceOrderActivity.offlineCartList.remove(prodPositionInCartList);
                                System.out.println("Porduct removed at pos :: " + prodPositionInCartList);

                                //set noofproduts and total price to prodlist and selling price if changed
                                OfflinePlaceOrderActivity.offlineProdList.get(finalProdPositionInProdList).setNoOfProducts(enteredQuantity);

                                OfflinePlaceOrderActivity.offlineCartList.add(OfflinePlaceOrderActivity.offlineProdList.get(finalProdPositionInProdList));
                                System.out.println("Size of cart list is :: " + OfflinePlaceOrderActivity.offlineCartList.size());

                                OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                                //  Activity activity  = (Activity) context;
                                Utils.showOfflineCartProductList(getActivity(), OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);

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

            alertDialog.setNegativeButton(getString(R.string.btn_cancel), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    //remove product from cart list
                    OfflinePlaceOrderActivity.offlineCartList.remove(prodPositionInCartList);
                    System.out.println("Size of cart list is :: " + OfflinePlaceOrderActivity.offlineCartList.size());
                    System.out.println("Porduct removed at pos :: " + prodPositionInCartList);

                    OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                    //  Activity activity  = (Activity) context;
                    Utils.showOfflineCartProductList(getActivity(), OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);

                    dialog.dismiss();
                }
            });

            alertDialog.show();
        }catch (Exception e){
            e.printStackTrace();
        }
    }


}
