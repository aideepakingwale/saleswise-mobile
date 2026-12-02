package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.OfflinePlaceOrderItemClickListner;
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

public class OfflinePlacedOrderAdapter extends RecyclerView.Adapter<OfflinePlacedOrderAdapter.CustomViewHolder>implements Filterable{

    private List<OfflinePlaceOrder> feedItemList;
    SettingsMain settingsMain;
    OfflinePlaceOrderItemClickListner onItemClickListner;

    public OfflinePlacedOrderAdapter(Context context1, List<OfflinePlaceOrder> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.row_offline_orders, null);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder customViewHolder, int i) {
        final OfflinePlaceOrder feedItem = feedItemList.get(i);

        customViewHolder.txtDate.setText(feedItem.getDate());
        customViewHolder.txtCustomerNm.setText(""+feedItem.getCustomerNm());
        customViewHolder.txtNoOfProducts.setText(""+feedItem.getTotalItemsInSale());

        final View.OnClickListener uploadToServer = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem);
            }
        };

        customViewHolder.btnUploadToServer.setOnClickListener(uploadToServer);

    }

    @Override
    public int getItemCount() {
        return (null != feedItemList ? feedItemList.size() : 0);
    }

    @Override
    public Filter getFilter() {
        return null;
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {
        TextView txtDate, txtCustomerNm, txtNoOfProducts;
        RelativeLayout rowLayout;
        TextView btnUploadToServer;

        //View layoutView;
        CustomViewHolder(View view) {
            super(view);
            this.txtDate = itemView.findViewById(R.id.txtDate);
            this.txtCustomerNm = itemView.findViewById(R.id.txtCustomerNm);
            this.txtNoOfProducts = itemView.findViewById(R.id.txtNoOfProducts);
            this.rowLayout=itemView.findViewById(R.id.row_layout);

            this.btnUploadToServer = itemView.findViewById(R.id.btnUploadToServer);
        }
    }

    public void setOnItemClickListner(OfflinePlaceOrderItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;

    }







}
