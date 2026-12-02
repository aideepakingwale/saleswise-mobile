package com.logicowise.lwsaleswise.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.logicowise.lwsaleswise.R;
import com.logicowise.lwsaleswise.pojo.Products;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by logicowise on 31/05/18.
 */

public class ProductsCartAdapter extends ArrayAdapter<Products> implements Filterable {

    List<Products> productList;
    Products productDetails;
    Context context;
    DecimalFormat df;

    public ProductsCartAdapter(Context context, int textViewResourceId,
                               List<Products> productList) {
        super(context, textViewResourceId, productList);
        this.productList = new ArrayList<Products>();
        this.productList.addAll(productList);
        this.context = context;
    }

    private class ViewHolder {
        TextView product_name;
        TextView quantity, productMRP, qtyUnit;
    }

    @Override
    public Filter getFilter() {
        return myFilter;
    }

    Filter myFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults filterResults = new FilterResults();
            ArrayList<Products> tempList=new ArrayList<Products>();
            //constraint is the result from text you want to filter against.
            //objects is your data set you will filter from
            if(constraint != null && productList !=null) {
                int length= productList.size();
                int i=0;
                while(i<length){
                    Products item= productList.get(i);
                    //do whatever you wanna do here
                    //adding result set output array

                    tempList.add(item);

                    i++;
                }
                //following two lines is very important
                //as publish result can only take FilterResults objects
                filterResults.values = tempList;
                filterResults.count = tempList.size();
            }
            return filterResults;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence contraint, FilterResults results) {
            productList = (ArrayList<Products>) results.values;
            if (results.count > 0) {
                notifyDataSetChanged();
            } else {
                notifyDataSetInvalidated();
            }
        }
    };
    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {


        try {
            ProductsCartAdapter.ViewHolder holder = null;
            Log.v("ConvertView", String.valueOf(position));
            if (convertView == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = vi.inflate(R.layout.row_cart_invoice, null);
                holder = new ProductsCartAdapter.ViewHolder();
                holder.product_name = convertView.findViewById(R.id.invoiceproductname);
                holder.quantity = convertView.findViewById(R.id.invoicequantity);
                holder.productMRP = convertView.findViewById(R.id.invoiceProducrMRP);
                holder.qtyUnit = convertView.findViewById(R.id.invoiceQtyUnit);
                convertView.setTag(holder);

            } else {
                holder = (ProductsCartAdapter.ViewHolder) convertView.getTag();
            }

            productDetails = productList.get(position);

            holder.product_name.setText(productDetails.getProdName());
            holder.quantity.setText("" + productDetails.getNoOfProducts());
            holder.productMRP.setText("" + productDetails.getProdMRP());
            holder.qtyUnit.setText("" + productDetails.getProdQtyUnit().substring(0,4));

        }catch(Exception e) {
            e.printStackTrace();
        }
        return convertView;
    }
}


