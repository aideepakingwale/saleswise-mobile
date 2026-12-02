package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 06/10/2018
 */

public class OfflinePlaceOrderDAO {

    private static OfflinePlaceOrderDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    //SettingsMain settingsMain;

    // singleton
    private OfflinePlaceOrderDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
       // this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static OfflinePlaceOrderDAO open(Context context) {
        if (instance == null) {
            instance = new OfflinePlaceOrderDAO(context);
        }
        return instance;
    }


    // Create order
    public Long createOrder(OfflinePlaceOrder offlinePlaceOrder) {
        Long insertedId = null;
        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_SALE_CUSTOMER_ID, offlinePlaceOrder.getCustId());
            values.put(DatabaseHandler.KEY_SALE_OFFLINE_CUSTOMER_ID, offlinePlaceOrder.getOfflineCustId());
            values.put(DatabaseHandler.KEY_SALE_CUSTOMER_NAME, offlinePlaceOrder.getCustomerNm());
            values.put(DatabaseHandler.KEY_SALE_BILLER_ID, offlinePlaceOrder.getSalesmanId());    //salesman id from settingmain
            values.put(DatabaseHandler.KEY_SALE_DATE, offlinePlaceOrder.getDate());
            values.put(DatabaseHandler.KEY_SALE_TOTAL_ITEMS, offlinePlaceOrder.getTotalItemsInSale());
            values.put(DatabaseHandler.KEY_SALE_OFFLINE_CUSTOMER_ID, offlinePlaceOrder.getOfflineCustId());
            values.put(DatabaseHandler.KEY_SALE_LATITUDE, "" + offlinePlaceOrder.getLatitude());
            values.put(DatabaseHandler.KEY_SALE_LONGITUDE, "" + offlinePlaceOrder.getLongitude());


            //insert customer
            insertedId = db.insert(DatabaseHandler.TABLE_SALE, null, values);

            Log.d("createProduct", "new product inserted");

        }catch (Exception e){
            e.printStackTrace();
        }

        return insertedId;
    }

    //get all OfflinePlaceOrder
    public List<OfflinePlaceOrder> getAllSaleRecords(String salesmanId, String orderByClause) {
        List<OfflinePlaceOrder> offlinePlaceOrderList = new ArrayList<OfflinePlaceOrder>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE +" WHERE " + DatabaseHandler.KEY_SALE_BILLER_ID + " = " + salesmanId + " " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("OfflinePlaceOrder li: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    OfflinePlaceOrder offlinePlaceOrder = new OfflinePlaceOrder();
                    offlinePlaceOrder.setOrderId(cursor.getInt(0));
                    offlinePlaceOrder.setDate(cursor.getString(1));
                    offlinePlaceOrder.setCustId(cursor.getInt(2));
                    offlinePlaceOrder.setCustomerNm(cursor.getString(3));
                    offlinePlaceOrder.setSalesmanId(cursor.getString(4));
                    offlinePlaceOrder.setTotalItemsInSale(cursor.getInt(12));
                    offlinePlaceOrder.setOfflineCustId(cursor.getInt(19));


                    offlinePlaceOrder.setLatitude(cursor.getDouble(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LATITUDE)));
                    offlinePlaceOrder.setLongitude(cursor.getDouble(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LONGITUDE)));
                    Log.d("colindex", String.valueOf(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LATITUDE)));

                    // Adding product to list
                    offlinePlaceOrderList.add(offlinePlaceOrder);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return offlinePlaceOrderList;
    }

    public List<OfflinePlaceOrder> getAllSaleRecordsByID(String query) {
        List<OfflinePlaceOrder> offlinePlaceOrderList = new ArrayList<OfflinePlaceOrder>();
        // Select All Query
       // String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE +" WHERE " + DatabaseHandler.KEY_SALE_BILLER_ID + " = " + salesmanId +" AND " +DatabaseHandler.KEY_SALE_ID+"="+id +" " + orderByClause;

        String selectQuery=query;
        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("OfflinePlaceOrder li: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    OfflinePlaceOrder offlinePlaceOrder = new OfflinePlaceOrder();
                    offlinePlaceOrder.setOrderId(cursor.getInt(0));
                    offlinePlaceOrder.setDate(cursor.getString(1));
                    offlinePlaceOrder.setCustId(cursor.getInt(2));
                    offlinePlaceOrder.setCustomerNm(cursor.getString(3));
                    offlinePlaceOrder.setSalesmanId(cursor.getString(4));
                    offlinePlaceOrder.setTotalItemsInSale(cursor.getInt(12));
                    offlinePlaceOrder.setOfflineCustId(cursor.getInt(19));


                    offlinePlaceOrder.setLatitude(cursor.getDouble(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LATITUDE)));
                    offlinePlaceOrder.setLongitude(cursor.getDouble(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LONGITUDE)));
                    Log.d("colindex", String.valueOf(cursor.getColumnIndex(DatabaseHandler.KEY_SALE_LATITUDE)));

                    // Adding product to list
                    offlinePlaceOrderList.add(offlinePlaceOrder);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return offlinePlaceOrderList;
    }


    //delete order by id
    public void deleteOrders(int orderId) {
        db.delete(DatabaseHandler.TABLE_SALE, DatabaseHandler.KEY_SALE_ID + " = ?",
                new String[] {String.valueOf(orderId)});

    }

    //update synced status of route
    public int updaOfflineCustIdToServerId(int serverCustID, int offlineCustID, String companyId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_CUSTOMER_ID, serverCustID);

        Log.d("updaOfflineCustIdToServ" , " record updaOfflineCustIdToServerId in db");

        // updating status row
        return db.update(DatabaseHandler.TABLE_SALE, values, DatabaseHandler.KEY_SALE_OFFLINE_CUSTOMER_ID  + " = ?",
                new String[] {String.valueOf(offlineCustID)});
    }

}
