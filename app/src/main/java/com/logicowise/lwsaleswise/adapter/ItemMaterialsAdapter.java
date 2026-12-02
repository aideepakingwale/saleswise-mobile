package com.logicowise.lwsaleswise.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.helper.CustomerItemClickListner;
import com.logicowise.lwsaleswise.helper.MaterialClickListner;
import com.logicowise.lwsaleswise.pojo.AdvMaterial;
import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.utills.SettingsMain;
import com.logicowise.lwsaleswise.utills.Utils;

import java.util.List;

public class ItemMaterialsAdapter extends RecyclerView.Adapter<ItemMaterialsAdapter.MaterialViewHolder> {

    private List<AdvMaterial> feedItemList;

    SettingsMain settingsMain;
    MaterialClickListner materialClickListner;


    public ItemMaterialsAdapter(Context context1, List<AdvMaterial> feedItemList) {
        this.feedItemList = feedItemList;
        settingsMain = new SettingsMain(context1);
    }

    @Override
    public ItemMaterialsAdapter.MaterialViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        @SuppressLint("InflateParams") View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_materials, null);
        return new ItemMaterialsAdapter.MaterialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ItemMaterialsAdapter.MaterialViewHolder customViewHolder, int i) {
        final AdvMaterial feedItem = feedItemList.get(i);
        Log.d("size in adapter " , "" + feedItemList.size());

        customViewHolder.txtMaterialsName.setText("" + feedItem.getMaterialName());
        customViewHolder.txtMaterialsQty.setText("" + feedItem.getQty());

        //click
        final View.OnClickListener materialOnClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                materialClickListner.onItemClick(feedItem);
            }
        };

        customViewHolder.headingLayout.setOnClickListener(materialOnClick);

    }

    @Override
    public int getItemCount() {
        return (null != feedItemList ? feedItemList.size() : 0);
    }

    class MaterialViewHolder extends RecyclerView.ViewHolder {
        TextView txtMaterialsName, txtMaterialsQty;
        LinearLayout headingLayout;

        MaterialViewHolder(View view) {
            super(view);

            //layoutView = view;
            this.txtMaterialsName = view.findViewById(R.id.txtMaterialsName);
            this.txtMaterialsQty = view.findViewById(R.id.txtMaterialsQty);
            this.headingLayout = view.findViewById(R.id.headingLayout);

        }
    }

    public void setOnItemClickListner(MaterialClickListner onItemClickListner){
        this.materialClickListner = onItemClickListner;
    }

}
