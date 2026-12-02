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
import com.logicowise.lwsaleswise.utills.Utils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by logicowise on 1/9/17.
 */

public class InvoiceAdapter extends ArrayAdapter<Products> implements Filterable {

    List<Products> productList;
    Products productDetails;
    Context context;
    DecimalFormat df;
    String custName = "";
    boolean isSameState;

    public InvoiceAdapter(Context context, int textViewResourceId,
                          List<Products> productList, boolean isSameState) {
        super(context, textViewResourceId, productList);
        this.productList = new ArrayList<Products>();
        this.productList.addAll(productList);
        this.context = context;
        this.df = new DecimalFormat("0.00");
        this.custName = custName;
        this.isSameState = isSameState;
    }

    private class ViewHolder {
        TextView product_name;
        TextView quantity;
        TextView purchase_price,txtInvoiceMRP;
        TextView total;
        TextView txtgsttaxtype,txtgsttaxamount;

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
            InvoiceAdapter.ViewHolder holder = null;
            Log.v("ConvertView", String.valueOf(position));
            if (convertView == null) {
                LayoutInflater vi = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = vi.inflate(R.layout.row_invoice, null);
                holder = new InvoiceAdapter.ViewHolder();
                holder.product_name = convertView.findViewById(R.id.txtInvoiceProdName);
                holder.quantity =  convertView.findViewById(R.id.txtInvoiceQuantity);
                holder.purchase_price = convertView.findViewById(R.id.txtInvoicePrice);
                holder.txtInvoiceMRP = convertView.findViewById(R.id.txtInvoiceMRP);
                holder.total = convertView.findViewById(R.id.txtInvoiceTotal);
                holder.txtgsttaxamount = convertView.findViewById(R.id.txtgsttaxamount);
                holder.txtgsttaxtype = convertView.findViewById(R.id.txtgsttaxtype);
                convertView.setTag(holder);

            } else {
                holder = (InvoiceAdapter.ViewHolder) convertView.getTag();
            }

            productDetails = productList.get(position);

            holder.product_name.setText(productDetails.getProdName());
            holder.quantity.setText("" + productDetails.getNoOfProducts()+" "+ productDetails.getUnitName() +"\n" +
                            productDetails.getProdQtyUnit().substring(0,3));
            holder.purchase_price.setText("" + Utils.round((float) productDetails.getPurchaseRate(),2));
            holder.txtInvoiceMRP.setText("" + Utils.round((float) productDetails.getProdMRP(),2));
            holder.total.setText("" + Utils.round(productDetails.getTotal_amt(),2));

            //gst tax rate

            StringBuffer strGSTTaxTypeAndValue = new StringBuffer();
            StringBuffer strGSTTaxAmount = new StringBuffer();
            String strProdCodeType = "";

            if(productDetails.getProdQtyUnit().equals("case")){
                strGSTTaxTypeAndValue.append("Products in case " + productDetails.getNoOfProductsInCase());
                strGSTTaxAmount.append("");
                strGSTTaxTypeAndValue.append("\n");
                strGSTTaxAmount.append("\n");
            }else if(productDetails.getProdQtyUnit().equals("dozen")){
                strGSTTaxTypeAndValue.append("Products in dozen " + productDetails.getNoOfProductsInDozen());
                strGSTTaxAmount.append("");
                strGSTTaxTypeAndValue.append("\n");
                strGSTTaxAmount.append("\n");
            }

            strGSTTaxTypeAndValue.append("" + strProdCodeType + " " + productDetails.getTAXCode());
            strGSTTaxAmount.append("");
            strGSTTaxTypeAndValue.append("\n");
            strGSTTaxAmount.append("\n");

            Log.d("isSameState" ,"" + isSameState);

            String taxMethodName = "Incl.";
            if(productDetails.getTaxMethod() == 0){   //inclusive tax method
                taxMethodName = "Incl.";
            }else{    // for exclusive
                taxMethodName = "Excl.";
            }

            if(isSameState){
                strGSTTaxTypeAndValue.append(taxMethodName + "CGST @ " + Utils.round((float) productDetails.getCGSTTaxRATE(), 2) + "%");
                strGSTTaxAmount.append(Utils.round((float) productDetails.getCGSTTaxAmount(),2));
                strGSTTaxTypeAndValue.append("\n");
                strGSTTaxAmount.append("\n");
                strGSTTaxTypeAndValue.append(taxMethodName +"SGST @ " + Utils.round((float) productDetails.getSGSTTaxRATE(),2) + "%");
                strGSTTaxAmount.append(Utils.round((float) productDetails.getSGSTTaxAmount(),2));
            }else{
                strGSTTaxTypeAndValue.append(taxMethodName +"IGST @ " + Utils.round((float) productDetails.getIGSTTaxRate(),2) + "%");
                strGSTTaxAmount.append(Utils.round((float) productDetails.getIGSTTaxAmount(),2));
            }

            if(productDetails.getCESSTaxRate() != 0){//
                strGSTTaxTypeAndValue.append("\n");
                strGSTTaxAmount.append("\n");
                strGSTTaxTypeAndValue.append("CESS @ " + Utils.round((float) productDetails.getCESSTaxRate(),2) + "%");
                strGSTTaxAmount.append(Utils.round((float) productDetails.getCESSTaxAmount(),2));
            }

            holder.txtgsttaxtype.setText("" + strGSTTaxTypeAndValue);
            holder.txtgsttaxamount.setText("" + strGSTTaxAmount);

        }catch(Exception e) {
            e.printStackTrace();
        }

        return convertView;
    }
}


