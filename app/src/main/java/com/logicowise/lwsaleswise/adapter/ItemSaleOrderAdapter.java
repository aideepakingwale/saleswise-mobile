package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.SalesOrderItemClickListner;
import com.logicowise.lwsaleswise.pojo.SalesOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

public class ItemSaleOrderAdapter extends RecyclerView.Adapter<ItemSaleOrderAdapter.CustomViewHolder>implements Filterable{

    private List<SalesOrder> feedItemList;


    SettingsMain settingsMain;

    SalesOrderItemClickListner onItemClickListner;
    private List<ArrayList<String>> custList=null;
    private ArrayList<String>arrayList;
    CardView cardview;

    public ItemSaleOrderAdapter(Context context1, List<SalesOrder> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.myorder, null);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder customViewHolder, int i) {
        final SalesOrder feedItem = feedItemList.get(i);

        final int pos=i;

        customViewHolder.Customername.setText(feedItem.getCustomerNm());
        customViewHolder.Invoicenumber.setText(""+feedItem.getInvoiceNumber());
        customViewHolder.Totalamount.setText(""+feedItem.getTotalAmt());
        customViewHolder.Date.setText(feedItem.getDate());

        if(feedItem.getStatus() == 4){   //o for cancelled
            customViewHolder.Status.setText("Cancelled");
            customViewHolder.Status.setTextColor(Color.RED);
        }else if(feedItem.getStatus() == 2){   //2 for confirm
            customViewHolder.Status.setText("Confirmed");
            customViewHolder.Status.setTextColor(Color.RED);
        }else if(feedItem.getStatus() == 3){   //3 for Dispatch
            customViewHolder.Status.setText("Dispatched");
            customViewHolder.Status.setTextColor(Color.RED);
        }else if(feedItem.getStatus() == 1){   //1 for delivered
            customViewHolder.Status.setText("Delivered");
            customViewHolder.Status.setTextColor(Color.GREEN);
        }else {   //pending   0
            customViewHolder.Status.setText("Pending");
            customViewHolder.Status.setTextColor(Color.RED);

        }

        //0= click on invoice layout
        //1= update delivery status
        //2= add payment against invoice
        //3= view payments of invoice

        //update status click
        final View.OnClickListener updateStatusListner=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem,1);
            }
        };

        //add payment clicks
        final View.OnClickListener addPaymentListner=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem,2);
            }
        };

        //view  payment clicks
        final View.OnClickListener viewPaymentListner=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem,3);
            }
        };

        customViewHolder.checkBox.setChecked(feedItem.isSelected());

        customViewHolder.checkBox.setTag(feedItem);

        customViewHolder.checkBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                CheckBox cb = (CheckBox) v;
                SalesOrder salesOrder = (SalesOrder) cb.getTag();

                salesOrder.setSelected(cb.isChecked());
                feedItemList.get(pos).setSelected(cb.isChecked());

               // Toast.makeText(v.getContext(), "Clicked on Checkbox: " + cb.getText() + " is " + cb.isChecked(), Toast.LENGTH_LONG).show();
            }
        });

        customViewHolder.btnUpdateDeliveryStatus.setOnClickListener(updateStatusListner);
        customViewHolder.btnAddPayments.setOnClickListener(addPaymentListner);
        customViewHolder.btnViewPayments.setOnClickListener(viewPaymentListner);
       // customViewHolder.checkBox.setOnClickListener(checkListener);


        //row click for salesman
        final View.OnClickListener detail=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem,0 );
                System.out.println("clicked on ");
            }
        };



        //admin elements
        if(settingsMain.getUserType().equals("customer admin")){    //if customer admin then show add payment btn and update deblivery status
            customViewHolder.addBtnLayoutForAdmin.setVisibility(View.VISIBLE);
            customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.VISIBLE);
            customViewHolder.btnAddPayments.setVisibility(View.VISIBLE);
            customViewHolder.btnViewPayments.setVisibility(View.VISIBLE);

        }else if(settingsMain.getUserType().equals("sales person")){   //salesman objects

            if(settingsMain.getActAsDeliveryPerson() == 1){   //  0 - can not act as delivery person , 1 -> act as delivery prson
                customViewHolder.addBtnLayoutForAdmin.setVisibility(View.VISIBLE);
                customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.VISIBLE);
                customViewHolder.btnAddPayments.setVisibility(View.VISIBLE);
                customViewHolder.btnViewPayments.setVisibility(View.VISIBLE);
            }else{
                customViewHolder.addBtnLayoutForAdmin.setVisibility(View.GONE);
                customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.GONE);
                customViewHolder.btnAddPayments.setVisibility(View.GONE);
                customViewHolder.btnViewPayments.setVisibility(View.GONE);
            }

            //view invoice
            customViewHolder.rowLayout.setOnClickListener(detail);


        }else if(settingsMain.getUserType().equals("delivery person")){   //delivery person
            customViewHolder.addBtnLayoutForAdmin.setVisibility(View.VISIBLE);
            customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.VISIBLE);
            customViewHolder.btnAddPayments.setVisibility(View.VISIBLE);
            customViewHolder.btnViewPayments.setVisibility(View.VISIBLE);

            //view invoice
            customViewHolder.rowLayout.setOnClickListener(detail);

        }else if(settingsMain.getUserType().equals("sales person manager")) {   //sales manager

            if(settingsMain.getActAsDeliveryPerson() == 1){   //  0 - can not act as delivery person , 1 -> act as delivery prson
                customViewHolder.addBtnLayoutForAdmin.setVisibility(View.VISIBLE);
                customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.VISIBLE);
                customViewHolder.btnAddPayments.setVisibility(View.VISIBLE);
                customViewHolder.btnViewPayments.setVisibility(View.VISIBLE);
            }else{
                customViewHolder.addBtnLayoutForAdmin.setVisibility(View.GONE);
                customViewHolder.btnUpdateDeliveryStatus.setVisibility(View.GONE);
                customViewHolder.btnAddPayments.setVisibility(View.GONE);
                customViewHolder.btnViewPayments.setVisibility(View.GONE);
            }

            //view invoice
            customViewHolder.rowLayout.setOnClickListener(detail);
        }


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
        TextView Customername, Invoicenumber, Totalamount,Date,Status;
        TextView btnUpdateDeliveryStatus, btnAddPayments, btnViewPayments;
        RelativeLayout rowLayout;
        LinearLayout addBtnLayoutForAdmin;
        CheckBox checkBox;
        //View layoutView;
        CustomViewHolder(View view) {
            super(view);
            this.Customername=itemView.findViewById(R.id.txtCustomerNm);
            this.Invoicenumber=itemView.findViewById(R.id.txtInvoiceNo);
            this.Totalamount=itemView.findViewById(R.id.txtTotalAmt);
            this.Date=itemView.findViewById(R.id.txtDate);
            this.Status=itemView.findViewById(R.id.txtStatus);
            this.rowLayout=itemView.findViewById(R.id.row_layout);

            this.btnUpdateDeliveryStatus=itemView.findViewById(R.id.btnUpdateDeliveryStatus);
            this.btnAddPayments=itemView.findViewById(R.id.btnAddPayments);
            this.btnViewPayments=itemView.findViewById(R.id.btnViewPayments);
            this.addBtnLayoutForAdmin=itemView.findViewById(R.id.addBtnLayoutForAdmin);
            this.checkBox=itemView.findViewById(R.id.chekboxselect);

        }
    }

    public void setOnItemClickListner(SalesOrderItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;

    }

    public List<SalesOrder> getOrderList() {
        return feedItemList;
    }

    public List<SalesOrder> selectAll(){

        for (int i=0;i<feedItemList.size();i++) {
          feedItemList.get(i).setSelected(true);
        }

        notifyDataSetChanged();
        return feedItemList;

    }

    public List<SalesOrder> unSelectAll(){

        for (int i=0;i<feedItemList.size();i++) {
            feedItemList.get(i).setSelected(false);
        }

        notifyDataSetChanged();
        return feedItemList;

    }

}
