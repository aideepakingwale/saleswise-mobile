package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 04/11/2018
 */

public class CustomersDAO {

    private static CustomersDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    SettingsMain settingsMain;

    // singleton
    private CustomersDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
        this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static CustomersDAO open(Context context) {
        if (instance == null) {
            instance = new CustomersDAO(context);
        }
        return instance;
    }


    // Create New Product
    public void insertCustomer(Customers customers) {

        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_CUSTOMER_CONTACT_PERSON_NAME, customers.getName());
            values.put(DatabaseHandler.KEY_CUSTOMER_BUSINESS_NAME, customers.getBusinessName());
            values.put(DatabaseHandler.KEY_CUSTOMER_ADDRESS, customers.getAddress());

            values.put(DatabaseHandler.KEY_CUSTOMER_EMAIL, customers.getEmail());
            values.put(DatabaseHandler.KEY_CUSTOMER_PHONE, customers.getPhone());

            values.put(DatabaseHandler.KEY_CUSTOMER_LATITUDE, "" + customers.getLatitude());
            values.put(DatabaseHandler.KEY_CUSTOMER_LONGITUDE, "" + customers.getLongitude());

            values.put(DatabaseHandler.KEY_CUSTOMER_PIN_CODE, customers.getPostal_code());

            values.put(DatabaseHandler.KEY_CUSTOMER_CITY, customers.getCity());

            values.put(DatabaseHandler.KEY_CUSTOMER_ID, customers.getId());
            values.put(DatabaseHandler.KEY_CUSTOMER_GST_NO, customers.getGSTNo());
            values.put(DatabaseHandler.KEY_CUSTOMER_FSSAI_NO, customers.getFSSAINumber());
            values.put(DatabaseHandler.KEY_CUSTOMER_STATE, customers.getStateTinNo());
            values.put(DatabaseHandler.KEY_CUSTOMER_BIT_ID, customers.getBitId());
            values.put(DatabaseHandler.KEY_CUSTOMER_COMPANY_ID, customers.getCompanyId());
            values.put(DatabaseHandler.KEY_CUSTOMER_SALESMAN_ID, customers.getSalesmanId());
            values.put(DatabaseHandler.KEY_CUSTOMER_IS_SYNCED, customers.getIsSynced());    //1 -> synced      //0 -> unsynced


            //insert customer
            db.insert(DatabaseHandler.TABLE_CUSTOMER, null, values);

            Log.d("insertCustomer", "new Customer inserted");

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //delete  custokmers table
    public void deleteCustomers(String salesmanID) {
            //1 -> synced      //0 -> unsynced
        db.delete(DatabaseHandler.TABLE_CUSTOMER,
                DatabaseHandler.KEY_CUSTOMER_IS_SYNCED + " = 1 AND " + DatabaseHandler.KEY_CUSTOMER_SALESMAN_ID + " = " + salesmanID,
                null);

        //db.delete(DatabaseHandler.TABLE_CUSTOMER, "1", null);
    }

    //get all Customers offline
    public List<Customers> getAllCustomers(String company_id, String salesmanId, String orderByClause) {
        List<Customers> customersList = new ArrayList<Customers>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_CUSTOMER + " WHERE " + DatabaseHandler.KEY_CUSTOMER_SALESMAN_ID + " = " + salesmanId
                + " AND " + DatabaseHandler.KEY_CUSTOMER_COMPANY_ID + " = " + company_id + orderByClause;


        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("Customers: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    Customers customers = new Customers();

                    customers.setOfflineID(cursor.getInt(0));
                    customers.setId(cursor.getInt(1));
                    customers.setBusinessName(cursor.getString(5));
                    customers.setName(cursor.getString(6));
                    customers.setGSTNo(cursor.getString(7));
                    customers.setAddress(cursor.getString(8));
                    customers.setCity(cursor.getString(9));
                    customers.setStateTinNo(cursor.getInt(10));
                    customers.setPostal_code(cursor.getString(11));
                    customers.setPhone(cursor.getString(12));
                    customers.setEmail(cursor.getString(13));
                    customers.setLatitude(cursor.getDouble(14));
                    customers.setLongitude(cursor.getDouble(15));
                    customers.setBitId(cursor.getInt(17));
                    customers.setSalesmanId(cursor.getString(19));
                    customers.setIsSynced(cursor.getInt(20));

                    // Adding Customers to list
                    customersList.add(customers);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return customersList;
    }


    //get all Customers offline
    public List<Customers> getAllCustomersByBitID(String company_id, String salesmanId, String bitId,String orderByClause) {
        List<Customers> customersList = new ArrayList<Customers>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_CUSTOMER + " WHERE " + DatabaseHandler.KEY_CUSTOMER_SALESMAN_ID + " = " + salesmanId
                  + " AND " + DatabaseHandler.KEY_CUSTOMER_COMPANY_ID + " = " + company_id + " AND " + DatabaseHandler.KEY_CUSTOMER_BIT_ID + " = " + bitId + orderByClause;


        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("Customers: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    Customers customers = new Customers();

                    customers.setOfflineID(cursor.getInt(0));
                    customers.setId(cursor.getInt(1));
                    customers.setBusinessName(cursor.getString(5));
                    customers.setName(cursor.getString(6));
                    customers.setGSTNo(cursor.getString(7));
                    customers.setAddress(cursor.getString(8));
                    customers.setCity(cursor.getString(9));
                    customers.setStateTinNo(cursor.getInt(10));
                    customers.setPostal_code(cursor.getString(11));
                    customers.setPhone(cursor.getString(12));
                    customers.setEmail(cursor.getString(13));
                    customers.setLatitude(cursor.getDouble(14));
                    customers.setLongitude(cursor.getDouble(15));
                    customers.setBitId(cursor.getInt(17));
                    customers.setSalesmanId(cursor.getString(19));
                    customers.setIsSynced(cursor.getInt(20));

                    // Adding Customers to list
                    customersList.add(customers);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return customersList;
    }

    //get customer by ID
    public Customers getCustomerById(int customerId) {

        Customers customers = null;
        Cursor cursor = db.query(DatabaseHandler.TABLE_CUSTOMER,null,DatabaseHandler.KEY_CUSTOMER_ID + " = ?",new String[]{String.valueOf(customerId)},null,null,null,null);
        if(cursor.getCount() == 0) {
            // Toast.makeText(context,R.string.no_record_found,Toast.LENGTH_SHORT).show();
            System.out.println("no record found");
        }
        else {
            if (cursor.moveToFirst()) {
                do {
                    customers = new Customers();

                    customers.setOfflineID(cursor.getInt(0));
                    customers.setId(cursor.getInt(1));
                    customers.setBusinessName(cursor.getString(5));
                    customers.setName(cursor.getString(6));
                    customers.setGSTNo(cursor.getString(7));
                    customers.setAddress(cursor.getString(8));
                    customers.setCity(cursor.getString(9));
                    customers.setStateTinNo(cursor.getInt(10));
                    customers.setPostal_code(cursor.getString(11));
                    customers.setPhone(cursor.getString(12));
                    customers.setEmail(cursor.getString(13));
                    customers.setLatitude(cursor.getDouble(14));
                    customers.setLongitude(cursor.getDouble(15));
                    customers.setBitId(cursor.getInt(17));
                    customers.setSalesmanId(cursor.getString(19));
                    customers.setIsSynced(cursor.getInt(20));

                } while (cursor.moveToNext());
            }
        }
        return customers;
    }


    //update synced status of route
    public int updateSyncCustomerStatus(int custId, int status, int serverCustomerId, String companyId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_CUSTOMER_IS_SYNCED, status);       //1 -> synced      //0 -> unsynced
        values.put(DatabaseHandler.KEY_CUSTOMER_ID, serverCustomerId);

        Log.d("updateSyncCustomerSta" , " record updated in db");

        // updating status row
        return db.update(DatabaseHandler.TABLE_CUSTOMER, values, DatabaseHandler.KEY_CUSTOMER_PK_ID  + " = ? AND "
                        + DatabaseHandler.KEY_CUSTOMER_COMPANY_ID + " = ? ",
                new String[] {String.valueOf(custId), companyId});
    }

    //get all Customers offline
    public List<Customers> getAllUnSyncedCustomers(String company_id, String salesmaId, String orderByClause) {  //1 -> synced      //0 -> unsynced

        List<Customers> customersList = new ArrayList<Customers>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_CUSTOMER + " WHERE "
                + DatabaseHandler.KEY_CUSTOMER_COMPANY_ID + " = " + company_id + " AND "+ DatabaseHandler.KEY_CUSTOMER_IS_SYNCED + " = 0 "
                + " AND " + DatabaseHandler.KEY_CUSTOMER_SALESMAN_ID + " = " + salesmaId
                + orderByClause;


        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("Customers: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    Customers customers = new Customers();

                    customers.setOfflineID(cursor.getInt(0));
                    customers.setId(cursor.getInt(1));
                    customers.setBusinessName(cursor.getString(5));
                    customers.setName(cursor.getString(6));
                    customers.setGSTNo(cursor.getString(7));
                    customers.setAddress(cursor.getString(8));
                    customers.setCity(cursor.getString(9));
                    customers.setStateTinNo(cursor.getInt(10));
                    customers.setPostal_code(cursor.getString(11));
                    customers.setPhone(cursor.getString(12));
                    customers.setEmail(cursor.getString(13));
                    customers.setLatitude(cursor.getDouble(14));
                    customers.setLongitude(cursor.getDouble(15));
                    customers.setBitId(cursor.getInt(17));
                    customers.setSalesmanId(cursor.getString(19));
                    customers.setIsSynced(cursor.getInt(20));

                    // Adding Customers to list
                    customersList.add(customers);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return customersList;
    }

    //to get last customer pk id for customer id
    public int getLastCustomerId() {

        Cursor c = db.rawQuery("SELECT * FROM "+ DatabaseHandler.TABLE_CUSTOMER + " ORDER BY " + DatabaseHandler.KEY_CUSTOMER_PK_ID + " DESC LIMIT 1 ",null);

        int lastCustID = 0;

        if(c.getCount() == 0) {
            // Toast.makeText(context,R.string.no_record_found,Toast.LENGTH_SHORT).show();
            System.out.println("no record found");
        }
        else {
            if (c.moveToFirst()) {
                do {
                    lastCustID = c.getInt(0);
                } while (c.moveToNext());
            }
        }
        return lastCustID;
    }

    //get customer by email
    public Customers getCustomerByEmail(String email) {

        Customers customers = null;
        Cursor cursor = db.query(DatabaseHandler.TABLE_CUSTOMER,null, DatabaseHandler.KEY_CUSTOMER_EMAIL + " = ?"
                ,new String[]{email},null,null,null,null);

        if(cursor.getCount() == 0) {
           // Toast.makeText(context,R.string.no_record_found,Toast.LENGTH_SHORT).show();
        }
        else {
            if (cursor.moveToFirst()) {
                do {
                    customers = new Customers();
                    customers.setOfflineID(cursor.getInt(0));
                    customers.setId(cursor.getInt(1));
                    customers.setBusinessName(cursor.getString(5));
                    customers.setName(cursor.getString(6));
                    customers.setGSTNo(cursor.getString(7));
                    customers.setAddress(cursor.getString(8));
                    customers.setCity(cursor.getString(9));
                    customers.setStateTinNo(cursor.getInt(10));
                    customers.setPostal_code(cursor.getString(11));
                    customers.setPhone(cursor.getString(12));
                    customers.setEmail(cursor.getString(13));
                    customers.setLatitude(cursor.getDouble(14));
                    customers.setLongitude(cursor.getDouble(15));
                    customers.setBitId(cursor.getInt(17));
                    customers.setSalesmanId(cursor.getString(19));
                    customers.setIsSynced(cursor.getInt(20));
                } while (cursor.moveToNext());
            }
        }
        return customers;
    }


}
