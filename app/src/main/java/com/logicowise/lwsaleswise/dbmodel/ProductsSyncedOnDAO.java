package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.logicowise.lwsaleswise.pojo.ProductsSyncedOn;
import com.logicowise.lwsaleswise.utills.SettingsMain;

/**
 * Created by Piyush on 04/11/2018
 */

public class ProductsSyncedOnDAO {

    private static ProductsSyncedOnDAO instance;
  //  private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
   // SettingsMain settingsMain;

    // singleton
    private ProductsSyncedOnDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler.getHelper(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
       // this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static ProductsSyncedOnDAO open(Context context) {
        if (instance == null) {
            instance = new ProductsSyncedOnDAO(context);
        }
        return instance;
    }

    // insert record
    public void insert(ProductsSyncedOn productsSyncedOn) {

        try{

            ContentValues values = new ContentValues();
            values.put(DatabaseHandler.KEY_PRODUCT_SYNCED_ON_DATE, productsSyncedOn.getSyncedOnDate());

            db.insert(DatabaseHandler.TABLE_PRODUCT_SYNCED_ON, null, values);


        }catch (Exception e){
            e.printStackTrace();
        }
       // db.close();
    }


    //to get last record
    public ProductsSyncedOn getLastInsertedRecord() {

        ProductsSyncedOn productsSyncedOn = null;

        Cursor c = db.rawQuery("SELECT * FROM "+ DatabaseHandler.TABLE_PRODUCT_SYNCED_ON + " ORDER BY " + DatabaseHandler.KEY_PRODUCT_SYNCED_ON_ID + " DESC LIMIT 1 ",null);

        if(c.getCount() == 0) {
            System.out.println("no record found");
        }
        else {
            if (c.moveToFirst()) {
                do {
                    productsSyncedOn = new ProductsSyncedOn();
                    productsSyncedOn.setId(Integer.parseInt(c.getString(0)));
                    productsSyncedOn.setSyncedOnDate(c.getString(1));
                } while (c.moveToNext());
            }
        }
      //  db.close();
        return productsSyncedOn;
    }


}
