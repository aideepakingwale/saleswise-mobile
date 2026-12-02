package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.Payments;
import com.logicowise.lwsaleswise.pojo.SalesOrder;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 06/10/2018
 */

public class PaymentDAO {

    private static PaymentDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    //SettingsMain settingsMain;

    // singleton
    private PaymentDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
       // this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static PaymentDAO open(Context context) {
        if (instance == null) {
            instance = new PaymentDAO(context);
        }
        return instance;
    }


    // Create order
    public Long addOfflinePayment(Payments payments) {
        Long insertedId = null;
        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_SALE_PAYMENT_SERVER_ID, payments.getServerPaymentId());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_DATE, payments.getCurrDate());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_SERVER_SALE_ID, payments.getSaleID());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_OFFLINE_SALE_ID, payments.getOfflineSaleID());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_REFERENCE_NUMBER, payments.getReferenceNumber());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_AMOUNT, payments.getAmountToBePaid());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_PAID_BY, payments.getPaidBy());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CHEQUE_NUMBER, payments.getChequeNumber());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CC_NO, payments.getCcNumber());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CC_HOLDER, payments.getCcHolderName());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CC_MONTH, payments.getCcMonth());    //salesman id from settingmain
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CC_YEAR, payments.getCcYear());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_CC_TYPE, payments.getCcType());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_COMPANY_ID, payments.getCompanyID());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_IS_SYNC, payments.getIsSync());
            values.put(DatabaseHandler.KEY_SALE_PAYMENT_SALESMAN_ID, payments.getSalesmanID());

            //insert customer
            insertedId = db.insert(DatabaseHandler.TABLE_SALE_PAYMENT, null, values);

            Log.d("addOfflinePayment", "new inserted " + insertedId);

        }catch (Exception e){
            e.printStackTrace();
        }

        return insertedId;
    }


    public List<Payments> getAllPaymentsAgainstInvoice(int invoiceId, String orderByClause) {


        List<Payments> paymentsList = new ArrayList<Payments>();

        // Select All Query    //1 -> synced      //0 -> unsynced
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE_PAYMENT +" WHERE "
                + DatabaseHandler.KEY_SALE_PAYMENT_SERVER_SALE_ID
                + " = " + invoiceId + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("PaymentsPayments query", selectQuery);

        Payments payments;

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {

                    payments = new Payments();

                    payments.setOfflinePaymentPKID(cursor.getInt(0));
                    payments.setServerPaymentId(cursor.getInt(1));
                    payments.setCurrDate(cursor.getString(2));
                    payments.setSaleID(cursor.getInt(3));
                    payments.setOfflineSaleID(cursor.getInt(4));
                    payments.setReferenceNumber(cursor.getString(5));
                    payments.setAmountToBePaid(cursor.getDouble(6));
                    payments.setPaidBy(cursor.getString(7));
                    payments.setChequeNumber(cursor.getString(8));
                    payments.setCcNumber(cursor.getString(9));
                    payments.setCcHolderName(cursor.getString(10));
                    payments.setCcMonth(cursor.getString(11));
                    payments.setCcYear(cursor.getString(12));
                    payments.setCcType(cursor.getString(13));
                    payments.setCompanyID(cursor.getInt(14));
                    payments.setIsSync(cursor.getInt(15));
                    payments.setSalesmanID(cursor.getInt(16));

                    // Adding to list
                    paymentsList.add(payments);

                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return paymentsList;
    }




    //get all delivery orders
    public List<Payments> getAllUnSyncPayments( String orderByClause) {


        List<Payments> paymentsList = new ArrayList<Payments>();

        // Select All Query    //1 -> synced      //0 -> unsynced
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALE_PAYMENT +" WHERE "
                + DatabaseHandler.KEY_SALE_PAYMENT_IS_SYNC
                + " = 0" + " " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("PaymentsPayments query", selectQuery);

        Payments payments;

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {

                    payments = new Payments();

                    payments.setOfflinePaymentPKID(cursor.getInt(0));
                    payments.setServerPaymentId(cursor.getInt(1));
                    payments.setCurrDate(cursor.getString(2));
                    payments.setSaleID(cursor.getInt(3));
                    payments.setOfflineSaleID(cursor.getInt(4));
                    payments.setReferenceNumber(cursor.getString(5));
                    payments.setAmountToBePaid(cursor.getDouble(6));
                    payments.setPaidBy(cursor.getString(7));
                    payments.setChequeNumber(cursor.getString(8));
                    payments.setCcNumber(cursor.getString(9));
                    payments.setCcHolderName(cursor.getString(10));
                    payments.setCcMonth(cursor.getString(11));
                    payments.setCcYear(cursor.getString(12));
                    payments.setCcType(cursor.getString(13));
                    payments.setCompanyID(cursor.getInt(14));
                    payments.setIsSync(cursor.getInt(15));
                    payments.setSalesmanID(cursor.getInt(16));

                    // Adding to list
                    paymentsList.add(payments);

                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return paymentsList;
    }


    public int updateSyncPaymentStatus(int paymentId, int status, int serverPaymentId, String companyId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_SALE_PAYMENT_IS_SYNC, status);       //1 -> synced      //0 -> unsynced
        values.put(DatabaseHandler.KEY_SALE_PAYMENT_SERVER_ID, serverPaymentId);

        Log.d("updateSyncCustomerSta" , " record updated in db");

        // updating status row
        return db.update(DatabaseHandler.TABLE_CUSTOMER, values, DatabaseHandler.KEY_SALE_PAYMENT_ID  + " = ? AND "
                        + DatabaseHandler.KEY_SALE_PAYMENT_COMPANY_ID + " = ? ",
                new String[] {String.valueOf(paymentId), companyId});
    }


    public void deletePayments() {
        //1 -> synced      //0 -> unsynced
        db.delete(DatabaseHandler.TABLE_SALE_PAYMENT,
                null,
                null);
    }


}
