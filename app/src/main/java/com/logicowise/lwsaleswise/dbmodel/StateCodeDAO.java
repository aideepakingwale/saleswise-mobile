package com.logicowise.lwsaleswise.dbmodel;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.logicowise.lwsaleswise.pojo.StateCode;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by logicowise on 7/20/17.
 */

public class StateCodeDAO {

    private static StateCodeDAO instance;
    private DatabaseHandler databaseHandler;
    private SQLiteDatabase db; // DB Connection
    Context context;

    // singleton
    private StateCodeDAO(Context context) {
        super();
        this.databaseHandler = new DatabaseHandler(context);
        this.db = this.databaseHandler.getWritableDatabase();
        this.context = context;
    }

    // This is thread Safe open method which weill help to open instance of ProductsDAO
    public synchronized static StateCodeDAO open(Context context) {
        if (instance == null) {
            instance = new StateCodeDAO(context);
        }
        return instance;
    }

    // Getting All state codes
    public List<StateCode> getAllStateCodes(String orderByClause) {
        List<StateCode> stateCodeList = new ArrayList<StateCode>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + DatabaseHandler.TABLE_STATE_CODE +" " + orderByClause;

        Cursor cursor = db.rawQuery(selectQuery, null);
        Log.d("state code Query : ", selectQuery);
        // looping through all rows and adding to list
        StateCode stateCode;
        if (cursor.moveToFirst()) {
            do {
                try {
                    stateCode = new StateCode();
                    stateCode.setId(cursor.getInt(0));
                    stateCode.setStateName(cursor.getString(1));
                    stateCode.setTinNumber(cursor.getInt(2));
                    stateCode.setStateCode(cursor.getString(3));

                    //add to list
                    stateCodeList.add(stateCode);
                }catch (Exception e){
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        return stateCodeList;
    }

    // Get State by tin number   like query
    public StateCode getState(String tinNumber) {

        StateCode state = null;

        String query = "SELECT * FROM " + DatabaseHandler.TABLE_STATE_CODE + " WHERE " + DatabaseHandler.KEY_STATE_CODE_TIN_NUMBER + " LIKE '"+ tinNumber + "%'";

        Cursor cursor = db.rawQuery(query,null);

        if (cursor != null && cursor.getCount()>0) {
            cursor.moveToFirst();

            state = new StateCode();
            state.setId(cursor.getInt(0));
            state.setStateName(cursor.getString(1));
            state.setTinNumber(cursor.getInt(2));
            state.setStateCode(cursor.getString(3));
        }
        return state;
    }

    public StateCode getStateByName(String stateName) {

        StateCode state = null;

        String query = "SELECT * FROM " + DatabaseHandler.TABLE_STATE_CODE + " WHERE " + DatabaseHandler.KEY_STATE_CODE_STATE_NAME + " = '"+ stateName + "'";

        Cursor cursor = db.rawQuery(query,null);

        if (cursor != null && cursor.getCount()>0) {
            cursor.moveToFirst();

            state = new StateCode();
            state.setId(cursor.getInt(0));
            state.setStateName(cursor.getString(1));
            state.setTinNumber(cursor.getInt(2));
            state.setStateCode(cursor.getString(3));
        }
        return state;
    }


}
