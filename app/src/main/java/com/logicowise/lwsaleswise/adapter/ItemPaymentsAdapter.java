package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.List;

public class ItemPaymentsAdapter extends RecyclerView.Adapter<ItemPaymentsAdapter.CustomViewHolder> {

    private List<Payments> feedItemList;

    SettingsMain settingsMain;

    public ItemPaymentsAdapter(Context context1, List<Payments> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public ItemPaymentsAdapter.CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_payments, null);
        return new ItemPaymentsAdapter.CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ItemPaymentsAdapter.CustomViewHolder customViewHolder, int i) {
        final Payments feedItem = feedItemList.get(i);
        Log.d("size in adapter " , "" + feedItemList.size());

        customViewHolder.txtPaymentsDate.setText("" + feedItem.getCurrDate());
        customViewHolder.txtPaymentsReferenceNo.setText("" + feedItem.getReferenceNumber());
        customViewHolder.txtAmount.setText("" + Utils.round((float) feedItem.getAmountToBePaid(),2));
        customViewHolder.txtPaidBy.setText( "" + feedItem.getPaidBy());

        /*customViewHolder.txtPaymentsDate.setText("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" );
        customViewHolder.txtPaymentsReferenceNo.setText("bbbbbbbbbbbbbbbbbbbbbbbbbb");
        customViewHolder.txtAmount.setText("ccccccccccccccccccccccccccccccccccccc");
        customViewHolder.txtPaidBy.setText( "dddddddddddddddddddddddddd");*/

    }

    @Override
    public int getItemCount() {
        return (null != feedItemList ? feedItemList.size() : 0);
    }

    class CustomViewHolder extends RecyclerView.ViewHolder {
        TextView txtPaymentsDate, txtPaymentsReferenceNo, txtAmount, txtPaidBy;


        CustomViewHolder(View view) {
            super(view);

            //layoutView = view;
            this.txtPaymentsDate = view.findViewById(R.id.txtPaymentsDate);
            this.txtPaymentsReferenceNo = view.findViewById(R.id.txtPaymentsReferenceNo);
            this.txtAmount = view.findViewById(R.id.txtAmount);
            this.txtPaidBy = view.findViewById(R.id.txtPaidBy);

        }
    }

}
