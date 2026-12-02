package com.logicowise.lwsaleswise.dbmodel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.SalesmanRoutes;
import com.logicowise.lwsaleswise.utills.SettingsMain;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Piyush on 26/10/2018
 */

public class LocationDAO {

    private static LocationDAO instance;
   // private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
   // SettingsMain settingsMain;
    Context context;

    // singleton
    private LocationDAO(Context context) {
        super();
       // this.databaseHandler = new DatabaseHandler(context);
        this.db = DatabaseHandler.getHelper(context).getWritableDatabase();
        //this.settingsMain = new SettingsMain(context);
        this.context = context;
    }

    // This is thread Safe open method which weill help to open instance of InvoiceDAO
    public synchronized static LocationDAO open(Context context) {
        if (instance == null) {
            instance = new LocationDAO(context);
        }
        return instance;
    }

    // Add accounting
    public void addLocationPoint(Location location, Double totalDistance) {
        Cursor cursor = null;
        SettingsMain settingsMain = new SettingsMain(context);
        String salesmanId = settingsMain.getUserLogin();
        Log.d("salesman id in DAO", salesmanId);
        try{
            String data = location.getLatitude() + "#" + location.getLongitude() + "#" +
                    location.getTime();
            ContentValues values = new ContentValues();
            values.put(DatabaseHandler.KEY_ROUTE_DATA, data);
            values.put(DatabaseHandler.KEY_ROUTE_IS_ALIVE, "1");
            values.put(DatabaseHandler.KEY_ROUTE_START_DATE, settingsMain.getServiceStartTime());
            values.put(DatabaseHandler.KEY_ROUTE_DISTANCE, totalDistance);
            values.put(DatabaseHandler.KEY_ROUTE_IS_SYNCED, "0");
            values.put(DatabaseHandler.KEY_ROUTE_SALESMAN_ID, salesmanId);

            String query1 = "SELECT * FROM "+ DatabaseHandler.TABLE_SALESMAN_ROUTE + " WHERE " + DatabaseHandler.KEY_ROUTE_IS_ALIVE + " = 1 AND " + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = " + salesmanId;
            cursor = db.rawQuery(query1,null);

            if (cursor != null && cursor.getCount()>0) {
                cursor.moveToFirst();

                //UPDATE tbl_salesman_route SET route_data = ( SELECT route_data  FROM tbl_salesman_route WHERE id = 7)
                //      || ',' || '18.6160227#73.764293#1539775177027' , route_distance = 0.024042524514501777 WHERE route_is_alive = '1';;

                System.out.println("found recordId :: " + cursor.getInt(0));
                String query = "UPDATE " + DatabaseHandler.TABLE_SALESMAN_ROUTE + " SET " + DatabaseHandler.KEY_ROUTE_DATA + " = ( SELECT " +
                        DatabaseHandler.KEY_ROUTE_DATA + " FROM " + DatabaseHandler.TABLE_SALESMAN_ROUTE + " WHERE " + DatabaseHandler.KEY_ROUTE_ID +
                        " = " + cursor.getInt(0) + ")" + " || ',' || '" + data + "'" + " , " + DatabaseHandler.KEY_ROUTE_DISTANCE + " = " + totalDistance +
                        " WHERE " + DatabaseHandler.KEY_ROUTE_IS_ALIVE + " = '1' AND " + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = " + salesmanId;

                Log.d("addLocationPoint uquery", query);

                db.execSQL(query);

            }else{
                db.insert(DatabaseHandler.TABLE_SALESMAN_ROUTE, null, values);
                Log.d("record inserted " , " record inserted in db");
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            cursor.close();
        }

    }

    public void updateLocationPoint(Double totalDistance) {
        Cursor cursor = null;
        SettingsMain settingsMain = new SettingsMain(context);
        String salesmanId = settingsMain.getUserLogin();
        Log.d("salesman id in update", salesmanId);
        try{

            String query1 = "UPDATE "+ DatabaseHandler.TABLE_SALESMAN_ROUTE + " SET " + DatabaseHandler.KEY_ROUTE_DISTANCE + " =  " + totalDistance + " WHERE " + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = " + salesmanId;
            cursor = db.rawQuery(query1,null);

            if (cursor != null) {

                ContentValues values = new ContentValues();
                values.put(DatabaseHandler.KEY_ROUTE_DISTANCE, totalDistance);
                db.execSQL(query1);
                Log.d("updated",".");


            }else{
                Log.d("Invalid query",".");
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            cursor.close();
        }

    }


    // Delete Product
    public void deleteAllData() {
        db.delete(DatabaseHandler.TABLE_SALESMAN_ROUTE, null , null);
    }

    //to get alive record is present or not
    public SalesmanRoutes getAliveRoute(String salesmanId) {
        Cursor cursor = null;
        SalesmanRoutes salesmanRoutes = null;
        try{

            String query1 = "SELECT * FROM "+ DatabaseHandler.TABLE_SALESMAN_ROUTE + " WHERE " + DatabaseHandler.KEY_ROUTE_IS_ALIVE + " = 1 AND "
                    + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = " + salesmanId;
            cursor = db.rawQuery(query1,null);

            if(cursor.getCount() == 0) {
                // Toast.makeText(context,R.string.no_record_found,Toast.LENGTH_SHORT).show();
                System.out.println("no record found");
            }
            else {
                if (cursor.moveToFirst()) {
                    do {
                        salesmanRoutes = new SalesmanRoutes();
                        salesmanRoutes.setRouteId(cursor.getInt(0));
                        salesmanRoutes.setStartDate(cursor.getString(1));   //start date
                        salesmanRoutes.setRouteDate(cursor.getString(2));    //end date
                        salesmanRoutes.setAppededLatLng(cursor.getString(3));
                        salesmanRoutes.setTotalDistance(cursor.getDouble(4));
                        salesmanRoutes.setIsRouteAlive(cursor.getInt(5));
                        salesmanRoutes.setIsRouteSync(cursor.getInt(6));

                    } while (cursor.moveToNext());
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return salesmanRoutes ;
    }

    //update route end status
    public int updateEndStatus(String endTime,  String salesmanId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_ROUTE_IS_ALIVE, "0");
        values.put(DatabaseHandler.KEY_ROUTE_END_DATE, endTime);
        values.put(DatabaseHandler.KEY_ROUTE_IS_SYNCED, "0");
        Log.d("record updated " , " record updated in db");

        // updating row
        return db.update(DatabaseHandler.TABLE_SALESMAN_ROUTE, values, DatabaseHandler.KEY_ROUTE_IS_ALIVE  + " = ? AND "
                        + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = ? ",
                new String[] { "1", salesmanId});
    }

    //update route end status
    public int closePreviousRoute(String endTime, String salesmanId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_ROUTE_IS_ALIVE, "0");
        values.put(DatabaseHandler.KEY_ROUTE_END_DATE, endTime);
        values.put(DatabaseHandler.KEY_ROUTE_IS_SYNCED, "0");
        Log.d("closePreviousRoute upda" , " record updated in db");

        // updating row
        return db.update(DatabaseHandler.TABLE_SALESMAN_ROUTE, values, DatabaseHandler.KEY_ROUTE_IS_ALIVE  + " = ? AND "
                        + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = ? ",
                new String[] { "1" , salesmanId});
    }

    //update synced status of route
    public int updateSyncRouteStatus(int routeId, int status, String salesmanId) {

        ContentValues values = new ContentValues();
        values.put(DatabaseHandler.KEY_ROUTE_IS_SYNCED, status);       //1 -> synced      //0 -> unsynced

        Log.d("updateSyncRouteStatus" , " record updated in db");

        // updating status row
        return db.update(DatabaseHandler.TABLE_SALESMAN_ROUTE, values, DatabaseHandler.KEY_ROUTE_ID  + " = ? AND "
                        + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = ? ",
                new String[] {String.valueOf(routeId), salesmanId});
    }


    //get all unsynced routes
    public List<SalesmanRoutes> getAllUnSyncedRoutes(String salesmanId, String orderByClause) {
        List<SalesmanRoutes> salesmanRoutesArrayList = new ArrayList<SalesmanRoutes>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_SALESMAN_ROUTE + " WHERE " + DatabaseHandler.KEY_ROUTE_IS_SYNCED + " = 0 AND " + DatabaseHandler.KEY_ROUTE_IS_ALIVE +" != 1 AND "
                + DatabaseHandler.KEY_ROUTE_SALESMAN_ID + " = " + salesmanId + " " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);

        Log.d("SalesmanRoutes query: ", selectQuery);
        // looping through all rows and adding to list

        SalesmanRoutes salesmanRoutes = null;

        if (cursor.moveToFirst()) {
            do {
                try {
                    salesmanRoutes = new SalesmanRoutes();
                    salesmanRoutes.setRouteId(cursor.getInt(0));
                    salesmanRoutes.setStartDate(cursor.getString(1));   //start date
                    salesmanRoutes.setRouteDate(cursor.getString(2));    // end date
                    salesmanRoutes.setAppededLatLng(cursor.getString(3));   //points data
                    salesmanRoutes.setTotalDistance(cursor.getDouble(4));    //distance
                    salesmanRoutes.setIsRouteAlive(cursor.getInt(5));    //route is alive
                    salesmanRoutes.setIsRouteSync(cursor.getInt(6));    //is sysnced

                    // Adding salesmanRoutes to list
                    salesmanRoutesArrayList.add(salesmanRoutes);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return salesmanRoutesArrayList;
    }



}
