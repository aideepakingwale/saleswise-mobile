package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.Products;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 04/11/2018
 */

public class ProductsDAO {

    private static ProductsDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
   // SettingsMain settingsMain;

    // singleton
    private ProductsDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
        //this.settingsMain = new SettingsMain(context);
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static ProductsDAO open(Context context) {
        if (instance == null) {
            instance = new ProductsDAO(context);
        }
        return instance;
    }


    // Create New Product
    public void createProduct(Products product) {

        try{

            ContentValues values = new ContentValues();

            values.put(DatabaseHandler.KEY_PRODUCT_NAME, product.getProdName().toString().trim()); // Products Name
            values.put(DatabaseHandler.KEY_PRODUCT_MRP, product.getProdMRP()); // Products mrp
            values.put(DatabaseHandler.KEY_PRODUCT_CATEGORY_ID, product.getProdCategory());// Products Barcode

            values.put(DatabaseHandler.KEY_PRODUCT_UNIT_PRICE, product.getUnitSellPrice()); // Products Purchase Price
            values.put(DatabaseHandler.KEY_PRODUCT_DOZEN_PRICE, product.getDozenSellPrice()); // Products Purchase Price
            values.put(DatabaseHandler.KEY_PRODUCT_CASE_PRICE, product.getCaseSellPrice());// Products Selling Price
            values.put(DatabaseHandler.KEY_PRODUCT_CASE_SIZE, product.getNoOfProductsInCase()); // Products Description

            values.put(DatabaseHandler.KEY_PRODUCT_ITEM_CODE, product.getItemCode()); // Products min qty

            values.put(DatabaseHandler.KEY_PRODUCT_TAX_METHOD, product.getTaxMethod()); // Products type goods or service


            //if product id already present then update product values
            if(isProductPresent(product.getId())){
                db.update(DatabaseHandler.TABLE_PRODUCT, values, DatabaseHandler.KEY_PRODUCT_ID  + " =" + product.getId(),
                        null);
                Log.d("createProduct", "product updated");
            }else{    //insert new product
                values.put(DatabaseHandler.KEY_PRODUCT_ID, product.getId());// Products id from server.
                db.insert(DatabaseHandler.TABLE_PRODUCT, null, values);
                Log.d("createProduct", "new product inserted");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    // Get Product by ID
    public boolean isProductPresent(int id) {

        Cursor cursor = db.query(DatabaseHandler.TABLE_PRODUCT, new String[]{},
                DatabaseHandler.KEY_PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null, null);

        boolean isFound = false;

        if (cursor != null && cursor.getCount()>0) {
            isFound = true;
        }else{
            isFound = false;
        }
        return isFound;
    }

    //get all producs offline
    public List<Products> getAllProducts(String orderByClause) {
        List<Products> productsList = new ArrayList<Products>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_PRODUCT +" " + orderByClause;
        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("getAllProducts: ", selectQuery);
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                try {
                    Products products = new Products();
                    products.setId(Integer.parseInt(cursor.getString(1)));
                    products.setProdName(cursor.getString(4));
                    products.setProdCategory(cursor.getInt(9));
                    products.setTaxMethod(cursor.getInt(11));
                    products.setProdMRP((float) cursor.getDouble(16));
                    products.setItemCode(cursor.getInt(22));
                    products.setUnitSellPrice((float) cursor.getDouble(25));
                    products.setDozenSellPrice((float) cursor.getDouble(26));
                    products.setCaseSellPrice((float) cursor.getDouble(27));
                    products.setNoOfProductsInCase(cursor.getInt(28));

                    // Adding product to list
                    productsList.add(products);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return productsList;
    }



}
