package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.OfflinePlaceOrder;
import com.logicowise.lwsaleswise.pojo.SalesOrder;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 06/10/2018
 */

public class DeliveryPersonDAO {

    private static DeliveryPersonDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    //SettingsMain settingsMain;

    // singleton
    private DeliveryPersonDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
       // this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static DeliveryPersonDAO open(Context context) {
        if (instance == null) {
            instance = new DeliveryPersonDAO(context);
        }
        return instance;
    }


    // Create order
    public Long insertDeliveryOrder(SalesOrder salesOrder) {
        Long insertedId = null;
        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_ID, salesOrder.getAssignID());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_DATE, salesOrder.getAssignDate());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_PERSON_ID, salesOrder.getAssignPersonId());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_INVOICE_ID, salesOrder.getAssignInvoiceId());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_ID, salesOrder.getInvoiceNo());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_NUMBER, salesOrder.getInvoiceNumber());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_DATE, salesOrder.getDate());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_SERIAL_NUMBER, salesOrder.getInvoiceSerialNumber());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_CUSTOMER_ID, salesOrder.getCustId());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_CUSTOMER_NAME, salesOrder.getCustomerNm());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_BILLER_ID, salesOrder.getSalesmanId());    //salesman id from settingmain
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_BILLER_NAME, salesOrder.getSalesmanName());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_TOTAL_ITEMS, salesOrder.getTotalItems());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_GRAND_TOTAL, salesOrder.getTotalAmt());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_PAYMENT_STATUS, salesOrder.getPaymentStatus());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_COMPANY_ID, salesOrder.getCompanyId());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_DELIVERY_STATUS, salesOrder.getStatus());
            values.put(DatabaseHandler.KEY_SALE_DELIVERY_IS_DELIVERY_STATUS_UPDATED, salesOrder.getIsStatusUpdated());

            //insert customer
            insertedId = db.insert(DatabaseHandler.TABLE_SALE_FOR_DELIVERY, null, values);

            Log.d("insertDeliveryOrder", "new inserted");

        }catch (Exception e){
            e.printStackTrace();
        }

        return insertedId;
    }



    //get all delivery orders
    public List<SalesOrder> getAllSaleRecords(String salesmanId, String orderByClause) {


        List<SalesOrder> salesOrderList = new ArrayList<SalesOrder>();

        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE_FOR_DELIVERY +" WHERE " + DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_PERSON_ID
                + " = " + salesmanId + " " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("salesOrgetAll query", selectQuery);

        SalesOrder salesOrder;

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {

                    salesOrder = new SalesOrder();

                    salesOrder.setOfflineSaleDeveryId(cursor.getInt(0));    // pk
                    salesOrder.setAssignID(cursor.getInt(1));
                    salesOrder.setAssignDate(cursor.getString(2));
                    salesOrder.setAssignPersonId(cursor.getInt(3));
                    salesOrder.setAssignInvoiceId(cursor.getInt(4));
                    salesOrder.setInvoiceNo(cursor.getInt(5));
                    salesOrder.setInvoiceNumber(cursor.getString(6));
                    salesOrder.setDate(cursor.getString(7));
                    salesOrder.setInvoiceSerialNumber(cursor.getInt(8));
                    salesOrder.setCustId(cursor.getInt(9));
                    salesOrder.setCustomerNm(cursor.getString(10));
                    salesOrder.setSalesmanId(cursor.getInt(11));
                    salesOrder.setSalesmanName(cursor.getString(12));
                    salesOrder.setTotalAmt((float) cursor.getDouble(17));
                    salesOrder.setPaymentStatus(cursor.getString(18));
                    salesOrder.setTotalItems(cursor.getInt(19));
                    salesOrder.setCompanyId(cursor.getInt(24));
                    salesOrder.setStatus(cursor.getInt(25));  // delivery status
                    salesOrder.setIsStatusUpdated(cursor.getInt(26));  // delivery status


                    // Adding to list
                    salesOrderList.add(salesOrder);

                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return salesOrderList;
    }


    //update dlivery status of invoice
    public int updateDeliveStatus(int serverInvoiceId, int status) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_DELIVERY_STATUS, status);      // 0-placed/pending, 1-delivered, 2-confirm, 3-ready to dispatch, 4-cancel
        values.put(DatabaseHandler.KEY_SALE_DELIVERY_IS_DELIVERY_STATUS_UPDATED, 1);      // 0 -> not updated   1 -> updated

        Log.d("updateDeliveStatus" , " record updated in db");

        // updating status row
        return db.update(DatabaseHandler.TABLE_SALE_FOR_DELIVERY, values, DatabaseHandler.KEY_SALE_DELIVERY_INVOICE_ID  + " = ? ",
                new String[] {String.valueOf(serverInvoiceId)});
    }


    //get all unsync status records
    public List<SalesOrder> getAllUnSyncStatusRecords(String salesmanId, String orderByClause) {


        List<SalesOrder> salesOrderList = new ArrayList<SalesOrder>();

        // Select All Query    // 0 -> not updated   1 -> updated
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE_FOR_DELIVERY +" WHERE "
                + DatabaseHandler.KEY_SALE_DELIVERY_ASSIGN_PERSON_ID
                + " = " + salesmanId + " AND " + DatabaseHandler.KEY_SALE_DELIVERY_IS_DELIVERY_STATUS_UPDATED + " = 1 " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("salesOrgetAll query", selectQuery);

        SalesOrder salesOrder;

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {

                    salesOrder = new SalesOrder();

                    salesOrder.setOfflineSaleDeveryId(cursor.getInt(0));    // pk
                    salesOrder.setAssignID(cursor.getInt(1));
                    salesOrder.setAssignDate(cursor.getString(2));
                    salesOrder.setAssignPersonId(cursor.getInt(3));
                    salesOrder.setAssignInvoiceId(cursor.getInt(4));
                    salesOrder.setInvoiceNo(cursor.getInt(5));
                    salesOrder.setInvoiceNumber(cursor.getString(6));
                    salesOrder.setDate(cursor.getString(7));
                    salesOrder.setInvoiceSerialNumber(cursor.getInt(8));
                    salesOrder.setCustId(cursor.getInt(9));
                    salesOrder.setCustomerNm(cursor.getString(10));
                    salesOrder.setSalesmanId(cursor.getInt(11));
                    salesOrder.setSalesmanName(cursor.getString(12));
                    salesOrder.setTotalAmt((float) cursor.getDouble(17));
                    salesOrder.setPaymentStatus(cursor.getString(18));
                    salesOrder.setTotalItems(cursor.getInt(19));
                    salesOrder.setCompanyId(cursor.getInt(24));
                    salesOrder.setStatus(cursor.getInt(25));  // delivery status
                    salesOrder.setIsStatusUpdated(cursor.getInt(26));  // delivery status


                    // Adding to list
                    salesOrderList.add(salesOrder);

                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return salesOrderList;
    }



}
