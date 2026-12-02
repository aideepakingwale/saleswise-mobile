package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.SalesmanRouteItemClickListner;
import com.logicowise.lwsaleswise.helper.SalesmansItemClickListner;
import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.pojo.Salesmans;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.List;

public class ItemSalesmansAdapter extends RecyclerView.Adapter<ItemSalesmansAdapter.CustomViewHolder>implements Filterable{

    private List<Salesmans> feedItemList;
    SettingsMain settingsMain;

    SalesmansItemClickListner onItemClickListner;

    public ItemSalesmansAdapter(Context context1, List<Salesmans> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.salesmans_row, null);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder customViewHolder, int i) {
        final Salesmans feedItem = feedItemList.get(i);

        customViewHolder.txtSalesmanName.setText(feedItem.getSalesmanName());
        customViewHolder.txtSalesmanEmail.setText(feedItem.getEmail());
        customViewHolder.txtSalesmanLoginStatus.setText(feedItem.getLoginStatus());

        final View.OnClickListener location=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem, 0);
            }
        };

        final View.OnClickListener routes=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem, 1);
            }
        };

        customViewHolder.btnGETLocation.setOnClickListener(location);
        customViewHolder.btnGETRoutes.setOnClickListener(routes);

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
        TextView txtSalesmanName, txtSalesmanEmail, txtSalesmanLoginStatus, btnGETLocation, btnGETRoutes;

        CustomViewHolder(View view) {
            super(view);
            this.txtSalesmanName = itemView.findViewById(R.id.txtSalesmanName);
            this.txtSalesmanEmail = itemView.findViewById(R.id.txtSalesmanEmail);
            this.txtSalesmanLoginStatus = itemView.findViewById(R.id.txtSalesmanLoginStatus);
            this.btnGETLocation = itemView.findViewById(R.id.btnGETLocation);
            this.btnGETRoutes = itemView.findViewById(R.id.btnGETRoutes);
        }
    }

    public void setOnItemClickListner(SalesmansItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;

    }







}
