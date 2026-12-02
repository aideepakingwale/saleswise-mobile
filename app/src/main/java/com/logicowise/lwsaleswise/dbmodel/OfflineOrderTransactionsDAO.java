package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 06/10/2018
 */

public class OfflineOrderTransactionsDAO {

    private static OfflineOrderTransactionsDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    //SettingsMain settingsMain;
    Context context;

    // singleton
    private OfflineOrderTransactionsDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
        this.context = context;
        //this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static OfflineOrderTransactionsDAO open(Context context) {
        if (instance == null) {
            instance = new OfflineOrderTransactionsDAO(context);
        }
        return instance;
    }


    // Create order
    public Long createOrderTransaction(Products products) {
        Long insertedId = null;
        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_SALE_TRANS_SALE_ID, products.getSaleId());
            values.put(DatabaseHandler.KEY_SALE_TRANS_PRODUCT_ID, products.getId());
            values.put(DatabaseHandler.KEY_SALE_TRANS_PRODUCT_QUANTITY, products.getQuantity());
            values.put(DatabaseHandler.KEY_SALE_TRANS_PRODUCT_UNIT_QTY, products.getProdQtyUnit());

            //insert customer
            insertedId = db.insert(DatabaseHandler.TABLE_SALE_TRANSACTION, null, values);

            Log.d("TABLE_SALE_TRANSACTION", "new transaction inserted");

        }catch (Exception e){
            e.printStackTrace();
        }

        return insertedId;
    }


    public List<Products> getOrdersTransactions(int orderId) {

        Products products;
        List<Products> productsList = new ArrayList<Products>();
        Cursor c = db.rawQuery("SELECT * FROM "+ DatabaseHandler.TABLE_SALE_TRANSACTION + " WHERE " + DatabaseHandler.KEY_SALE_TRANS_SALE_ID + " = " + orderId  ,null);

        if(c.getCount() == 0) {
            // Toast.makeText(context,R.string.no_record_found,Toast.LENGTH_SHORT).show();
            System.out.println("no record found");
        }
        else {
            if (c.moveToFirst()) {
                do {
                    products = new Products();
                    products.setId(c.getInt(2));
                    products.setNoOfProducts(c.getInt(8));
                    products.setProdQtyUnit(c.getString(15));


                    productsList.add(products);
                } while (c.moveToNext());
            }
        }
        return productsList;
    }


    //delete invoice by id
    public void deleteOrdersTransaction(int orderId) {
        db.delete(DatabaseHandler.TABLE_SALE_TRANSACTION, DatabaseHandler.KEY_SALE_TRANS_SALE_ID + " = ?",
                new String[] {String.valueOf(orderId)});

    }

}
