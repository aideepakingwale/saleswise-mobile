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
import com.logicowise.lwsaleswise.helper.ExpensesItemClickListner;
import com.logicowise.lwsaleswise.pojo.Expense;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.List;

public class ItemExpensesAdapter extends RecyclerView.Adapter<ItemExpensesAdapter.CustomViewHolder>implements Filterable{

    private List<Expense> feedItemList;
    SettingsMain settingsMain;

    ExpensesItemClickListner onItemClickListner;

    public ItemExpensesAdapter(Context context, List<Expense> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context);
    }

    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.row_my_expense, null);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CustomViewHolder customViewHolder, int i) {
        final Expense feedItem = feedItemList.get(i);

        customViewHolder.txtExpenseDate.setText(feedItem.getDate());
        customViewHolder.txtExpenseCategory.setText(feedItem.getCategoryName());
        customViewHolder.txtAmount.setText("" + feedItem.getAmount());

        if(!feedItem.getAttchment().equals("")){
            customViewHolder.btnViewAttachment.setVisibility(View.VISIBLE);    //gone reasn btn
        }else {
            customViewHolder.btnViewAttachment.setVisibility(View.GONE);    //gone reasn btn
        }


        if(feedItem.getStatus().equals("null")){   //pending expense
            customViewHolder.txtStatus.setText("Pending");
            customViewHolder.btnRejectedReason.setVisibility(View.GONE);    //gone reasn btn
        }else if(feedItem.getStatus().equals("0")){    //rejected expsene
            customViewHolder.txtStatus.setText("Rejected");
            customViewHolder.btnRejectedReason.setVisibility(View.VISIBLE);
        }else if(feedItem.getStatus().equals("1")){   //allowded expense
            customViewHolder.txtStatus.setText("Allowded");
            customViewHolder.btnRejectedReason.setVisibility(View.GONE);    //gone reasn btn
        }

        //view attachme click listner
        final View.OnClickListener viewAttachmet = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem, 0);
            }
        };

        //reected reasons
        final View.OnClickListener viewRejectedReason = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClickListner.onItemClick(feedItem, 1);
            }
        };

        customViewHolder.btnViewAttachment.setOnClickListener(viewAttachmet);
        customViewHolder.btnRejectedReason.setOnClickListener(viewRejectedReason);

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
        TextView txtExpenseDate, txtExpenseCategory, txtAmount, txtStatus;
        TextView btnViewAttachment, btnRejectedReason;
        RelativeLayout row_layout;

        CustomViewHolder(View view) {
            super(view);
            this.txtExpenseDate=itemView.findViewById(R.id.txtExpenseDate);
            this.txtExpenseCategory=itemView.findViewById(R.id.txtExpenseCategory);
            this.txtAmount=itemView.findViewById(R.id.txtAmount);
            this.txtStatus=itemView.findViewById(R.id.txtStatus);
            this.btnViewAttachment=itemView.findViewById(R.id.btnViewAttachment);
            this.btnRejectedReason=itemView.findViewById(R.id.btnRejectedReason);
            this.row_layout=itemView.findViewById(R.id.row_layout);
        }
    }

    public void setOnItemClickListner(ExpensesItemClickListner onItemClickListner){
        this.onItemClickListner = onItemClickListner;

    }







}
