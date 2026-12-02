package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.ProdCategory;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 04/11/2018
 */

public class ProdCategoryDAO {

    private static ProdCategoryDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    //SettingsMain settingsMain;

    // singleton
    private ProdCategoryDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
       // this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static ProdCategoryDAO open(Context context) {
        if (instance == null) {
            instance = new ProdCategoryDAO(context);
        }
        return instance;
    }


    // Create New Product
    public void insertCategory(ProdCategory prodCategory) {

        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_PROD_CATEGORY_ID, prodCategory.getId());
            values.put(DatabaseHandler.KEY_PROD_CATEGORY_NAME, prodCategory.getProdCategoryName());

            //insert customer
            db.insert(DatabaseHandler.TABLE_PRODUCT_CATEGORY, null, values);

            Log.d("insertCategory", "new insertCategory");

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //delete  custokmers table
    public void deleteCategories() {
        db.delete(DatabaseHandler.TABLE_PRODUCT_CATEGORY, "1", null);
    }

    //get all Customers offline
    public List<ProdCategory> getAllCategories(String orderByClause) {

        List<ProdCategory> prodCategoryList = new ArrayList<ProdCategory>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_PRODUCT_CATEGORY +" " + orderByClause;
        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("ProdCategory: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    ProdCategory prodCategory = new ProdCategory();

                    prodCategory.setId(cursor.getInt(1));
                    prodCategory.setProdCategoryName(cursor.getString(2));

                    // Adding Customers to list
                    prodCategoryList.add(prodCategory);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return prodCategoryList;
    }

}
