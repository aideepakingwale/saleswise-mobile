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
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.helper.SalesmanRouteItemClickListner;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

public class ItemSalesmanRoutesAdapter extends RecyclerView.Adapter<ItemSalesmanRoutesAdapter.CustomViewHolder>implements Filterable{

    private List<SalesmanRoutes> feedItemList;
    SettingsMain settingsMain;

    SalesmanRouteItemClickListner onItemClickListner;

    public ItemSalesmanRoutesAdapter(Context context1, List<SalesmanRoutes> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.salesman_routes_row, null);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder customViewHolder, int i) {
        final SalesmanRoutes feedItem = feedItemList.get(i);

        customViewHolder.routeDate.setText(feedItem.getStartDate());
        customViewHolder.txtEndDate.setText(feedItem.getRouteDate());
        customViewHolder.txtStartAddress.setText(feedItem.getStartAddress());
        customViewHolder.txtEndAddress.setText(feedItem.getLastAddress());

        final View.OnClickListener detail=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem);
            }
        };

        customViewHolder.rowLayout.setOnClickListener(detail);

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
        TextView routeDate, txtStartAddress, txtEndAddress, txtEndDate;
        RelativeLayout rowLayout;

        CustomViewHolder(View view) {
            super(view);
            this.routeDate=itemView.findViewById(R.id.txtDate);
            this.txtEndDate=itemView.findViewById(R.id.txtEndDate);
            this.txtEndAddress=itemView.findViewById(R.id.txtEndAddress);
            this.txtStartAddress=itemView.findViewById(R.id.txtStartAddress);
            this.rowLayout=itemView.findViewById(R.id.row_layout);
        }
    }

    public void setOnItemClickListner(SalesmanRouteItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;

    }







}
