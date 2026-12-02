package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.List;

public class ItemCustomersAdapter extends RecyclerView.Adapter<ItemCustomersAdapter.CustomViewHolder> {

    private List<Customers> feedItemList;

    SettingsMain settingsMain;
    CustomerItemClickListner onItemClickListner;
    private int networkState;

    public ItemCustomersAdapter(Context context1, List<Customers> feedItemList, int networkState) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
        this.networkState = networkState;
    }

    @Override
    public ItemCustomersAdapter.CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_cutomers, null);
        return new ItemCustomersAdapter.CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ItemCustomersAdapter.CustomViewHolder customViewHolder, int i) {
        final Customers feedItem = feedItemList.get(i);
        Log.d("size in adapter " , "" + feedItemList.size());

        customViewHolder.name.setText(feedItem.getId() + " " + feedItem.getBusinessName());
        customViewHolder.address.setText(feedItem.getAddress());

        //direction click
        final View.OnClickListener directionTouchListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onItemClickListner.onItemClick(feedItem, "direction");
            }
        };

        //take order click
        final View.OnClickListener takeOrderTouchListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onItemClickListner.onItemClick(feedItem, "takeOrder");
            }
        };

        customViewHolder.imgDirection.setOnClickListener(directionTouchListener);
        customViewHolder.imgTakeOrder.setOnClickListener(takeOrderTouchListener);

        if(networkState == Utils.OFFLINE_VALUE){
            customViewHolder.imgDirection.setVisibility(View.GONE);
        }

        //check for usertype
        if(settingsMain.getUserType().equals("customer admin")){// if admin make visible to invoices
            customViewHolder.imgViewInvoices.setVisibility(View.VISIBLE);

            //view invoice click
            final View.OnClickListener viewInvoiceTouchListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onItemClickListner.onItemClick(feedItem, "viewInvoice");
                }
            };
            customViewHolder.imgViewInvoices.setOnClickListener(viewInvoiceTouchListener);


        }else{
            customViewHolder.imgViewInvoices.setVisibility(View.GONE);
        }

        //customViewHolder.layoutView.setOnClickListener(listener);

    }

    @Override
    public int getItemCount() {
        return (null != feedItemList ? feedItemList.size() : 0);
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {
        TextView name, address;
        //View layoutView;
        ImageView  imgTakeOrder, imgDirection, imgViewInvoices;
        CustomViewHolder(View view) {
            super(view);

            //layoutView = view;
            this.name = view.findViewById(R.id.cust_shop_name);
            this.address = view.findViewById(R.id.cust_shop_address);
            this.imgDirection = view.findViewById(R.id.imgDirection);
            this.imgTakeOrder = view.findViewById(R.id.imgTakeOrder);
            this.imgViewInvoices = view.findViewById(R.id.imgViewInvoices);

        }
    }

    public void setOnItemClickListner(CustomerItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;
    }

}
