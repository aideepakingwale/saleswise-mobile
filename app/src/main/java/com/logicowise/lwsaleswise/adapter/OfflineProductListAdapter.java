package com.logicowise.lwsaleswise.adapter;

/**
 * Created by logicowise on 5/4/18.
 */

import android.app.Activity;
import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.salesman_activities.offline_orders.OfflineOrderFragment;
import com.logicowise.lwsaleswise.salesman_activities.offline_orders.OfflinePlaceOrderActivity;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.List;

public class OfflineProductListAdapter extends RecyclerView.Adapter<OfflineProductListAdapter.MyViewHolder> {

    private Context mContext;
    private List<Products> prodList;

    public class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView btn_plus, btn_minus;
        TextView product_name;
        TextView quantity, txtProductMrp;
        RadioGroup rgProductUnit;
        // TextView selling_price;
        RadioButton rbUnit, rbDozen, rbCase;

        public MyViewHolder(View view) {
            super(view);
            //find all ids
            btn_plus = view.findViewById(R.id.btn_plus);   // image
            product_name = view.findViewById(R.id.txtproductname);   // name
            //txtProductMrp = view.findViewById(R.id.txtProductMrp);   // name
            quantity =  view.findViewById(R.id.txttotalnoofproducts);   // no of products
            btn_minus = view.findViewById(R.id.btn_minus);   //minus button
            rgProductUnit = view.findViewById(R.id.rgProdUnits);   //radio group
            rbUnit = view.findViewById(R.id.rbUnit);   //radio button
            rbDozen = view.findViewById(R.id.rbDozen);   //radio button
            rbCase = view.findViewById(R.id.rbCase);   //radio button
        }
    }

    public OfflineProductListAdapter(Context mContext, List<Products> albumList) {
        this.mContext = mContext;
        this.prodList = albumList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_select_product, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int position) {

        try{

            holder.product_name.setText("" + OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName() + "(" + OfflinePlaceOrderActivity.offlineProdList.get(position).getItemCode() + ")" + " ( MRP RS. " + OfflinePlaceOrderActivity.offlineProdList.get(position).getProdMRP() +" )");    // prod name
            //holder.txtProductMrp.setText("MRP RS. " + OfflinePlaceOrderActivity.offlineProdList.get(position).getProdMRP());    // prod name

            Log.d("set prod name " , OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName());
            Log.d("this prod name " , prodList.get(position).getProdName());

            if(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdQtyUnit().equals("unit")){
                holder.rbUnit.setChecked(true);
            }else if(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdQtyUnit().equals("case")){
                holder.rbCase.setChecked(true);
            }else if(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdQtyUnit().equals("dozen")){
                holder.rbDozen.setChecked(true);
            }

            //if cart list size is 0
            if (OfflinePlaceOrderActivity.offlineCartList.size() == 0){
                holder.quantity.setText("" + OfflinePlaceOrderActivity.offlineProdList.get(position).getNoOfProducts());   // no of products
            }else{
                holder.quantity.setText("" + OfflinePlaceOrderActivity.offlineProdList.get(position).getNoOfProducts());
            }

            //set radio buttin texts with price
            if(OfflinePlaceOrderActivity.offlineProdList.get(position).getUnitSellPrice() != 0){
                holder.rbUnit.setText("Unit (RS. " + OfflinePlaceOrderActivity.offlineProdList.get(position).getUnitSellPrice() +")(Profit "+ Utils.round(OfflinePlaceOrderActivity.offlineProdList.get(position).getUnitProfitMargin(),2 ) + "%)");
            }else{
                holder.rbUnit.setVisibility(View.GONE);
            }

            //set radio buttin texts with price
            if(OfflinePlaceOrderActivity.offlineProdList.get(position).getDozenSellPrice() != 0){
                holder.rbDozen.setText("Dozen (Rs. " + OfflinePlaceOrderActivity.offlineProdList.get(position).getDozenSellPrice() +")(Profit "+ Utils.round(OfflinePlaceOrderActivity.offlineProdList.get(position).getDozenProfitMargin(),2 ) + "%)" );
            }else{
                holder.rbDozen.setVisibility(View.GONE);
            }

            //set radio buttin texts with price
            if(OfflinePlaceOrderActivity.offlineProdList.get(position).getCaseSellPrice() != 0){
                holder.rbCase.setText("Case(Per case:" + OfflinePlaceOrderActivity.offlineProdList.get(position).getNoOfProductsInCase() + ") (RS. " + OfflinePlaceOrderActivity.offlineProdList.get(position).getCaseSellPrice() +") (Profit "+ Utils.round(OfflinePlaceOrderActivity.offlineProdList.get(position).getCaseProfitMargin(),2 ) + "%)");
            }else{
                holder.rbCase.setVisibility(View.GONE);
            }

        }catch (Exception e){
            e.printStackTrace();
        }


        holder.rgProductUnit.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if(checkedId == R.id.rbUnit){
                    OfflinePlaceOrderActivity.offlineProdList.get(position).setProdQtyUnit("unit");
                }else if(checkedId == R.id.rbDozen){
                    OfflinePlaceOrderActivity.offlineProdList.get(position).setProdQtyUnit("dozen");
                }else if(checkedId == R.id.rbCase){
                    OfflinePlaceOrderActivity.offlineProdList.get(position).setProdQtyUnit("case");
                }

                OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                //  Activity activity  = (Activity) context;
                Utils.showOfflineCartProductList(mContext, OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);
            }
        });

        //check for cartlist and set noofprodutcs to number of products
        for (int i = 0; i < OfflinePlaceOrderActivity.offlineCartList.size(); i++) {
            if (OfflinePlaceOrderActivity.offlineCartList.get(i).getProdName().equals(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName())) {
                holder.quantity.setText("" + OfflinePlaceOrderActivity.offlineCartList.get(i).getNoOfProducts());
                OfflinePlaceOrderActivity.offlineProdList.get(position).setNoOfProducts(OfflinePlaceOrderActivity.offlineCartList.get(i).getNoOfProducts());
                System.out.println("Matched at id " + i);// no of products
            }
        }

        System.out.println("noofproducts are :: " + OfflinePlaceOrderActivity.offlineProdList.get(position).getNoOfProducts());

        holder.btn_minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int number = Integer.parseInt(holder.quantity.getText().toString()) - 1;
                Log.d("number in minus " , "" + number);

                //add product to card list
                if (number <= 0) {
                    number = 0;
                    holder.quantity.setText(String.valueOf(number));
                    OfflinePlaceOrderActivity.offlineProdList.get(position).setNoOfProducts(number);

                    //check product is available or not in list if present remove from cart list
                    for (int i = 0; i < OfflinePlaceOrderActivity.offlineCartList.size(); i++) {
                        if (OfflinePlaceOrderActivity.offlineCartList.get(i).getProdName().equals(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName())) { // if present
                            System.out.println("Product matched");
                            OfflinePlaceOrderActivity.offlineCartList.remove(i);
                        } else {    // if not present
                            System.out.println("Not matched");
                        }
                    }

                    OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                    //  Activity activity  = (Activity) context;
                    Utils.showOfflineCartProductList(mContext, OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);

                } else {

                    OfflinePlaceOrderActivity.offlineProdList.get(position).setNoOfProducts(number);

                    holder.quantity.setText(String.valueOf(number));
                    System.out.println("pos::" + position);
                    System.out.println("NewInvoiceFragment.prodList.get(pos)" + OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName());

                    //check product is available or not in list if present remove from cart list
                    for (int i = 0; i < OfflinePlaceOrderActivity.offlineCartList.size(); i++) {
                        if (OfflinePlaceOrderActivity.offlineCartList.get(i).getProdName().equals(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName())) { // if present
                            System.out.println("Product matched");
                            OfflinePlaceOrderActivity.offlineCartList.remove(i);
                        } else {    // if not present
                            System.out.println("Not matched");
                        }
                    }

                    OfflinePlaceOrderActivity.offlineCartList.add(OfflinePlaceOrderActivity.offlineProdList.get(position));
                    System.out.println("Size of cart list is :: " + OfflinePlaceOrderActivity.offlineCartList.size());
                    Activity activty = (Activity) mContext;
                   // BillUtils.showSnackBar(activty.getWindow().getDecorView().getRootView(), activty, "Product Added Successfully", BillUtils.SUCCESS);

                    OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                    //  Activity activity  = (Activity) context;
                    Utils.showOfflineCartProductList(mContext, OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);
                }
            }
        });

        holder.btn_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // Toast.makeText(mContext, "clicked on " + position, Toast.LENGTH_SHORT).show();
                Log.d("select item quantity " ,""+ OfflinePlaceOrderActivity.offlineProdList.get(position).getNoOfProducts());

                try{

                    int number = Integer.parseInt(holder.quantity.getText().toString()) + 1;
                    holder.quantity.setText(String.valueOf(number));

                    OfflinePlaceOrderActivity.offlineProdList.get(position).setNoOfProducts(number);

                    //add product to cart list
                    if (number <= 0) {    // if quantity is less than zeros
                        System.out.println("Please enter quantity");
                        Toast.makeText(mContext, "Please enter quantity", Toast.LENGTH_SHORT).show();
                    } else {

                        System.out.println("pos::" + position);
                        System.out.println("NewInvoiceFragment.prodList.get(pos)" + OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName());

                        //check product is available or not in list if present remove from cart list
                        for (int i = 0; i < OfflinePlaceOrderActivity.offlineCartList.size(); i++) {
                            if (OfflinePlaceOrderActivity.offlineCartList.get(i).getProdName().equals(OfflinePlaceOrderActivity.offlineProdList.get(position).getProdName())) { // if present
                                System.out.println("Product matched");
                                OfflinePlaceOrderActivity.offlineCartList.remove(i);
                            } else {    // if not present
                                System.out.println("Not matched");
                            }
                        }

                        OfflinePlaceOrderActivity.offlineCartList.add(OfflinePlaceOrderActivity.offlineProdList.get(position));
                        System.out.println("Size of cart list is :: " + OfflinePlaceOrderActivity.offlineCartList.size());
                        Activity activty = (Activity) mContext;
                      //  BillUtils.showSnackBar(activty.getWindow().getDecorView().getRootView(), activty, "Product Added Successfully", BillUtils.SUCCESS);

                        OfflinePlaceOrderActivity.tabLayout.getTabAt(1).setText("Your Order" + "(" + OfflinePlaceOrderActivity.offlineCartList.size() + ")");
                        //  Activity activity  = (Activity) context;
                        Utils.showOfflineCartProductList(mContext, OfflinePlaceOrderActivity.offlineCartList, OfflineOrderFragment.offlineProductCartListview);
                    }

                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });

    }


    @Override
    public int getItemCount() {
        return prodList.size();
    }
}