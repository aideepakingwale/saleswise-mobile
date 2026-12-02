package com.logicowise.lwsaleswise.dbmodel;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * Created by piyush on 26/09/2018
 */
public class DatabaseHandler extends SQLiteOpenHelper {


    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        //Toast.makeText(context, "in database handler", Toast.LENGTH_SHORT).show();
    }

    private static DatabaseHandler instance;

    public static synchronized DatabaseHandler getHelper(Context context)
    {
        if (instance == null)
            instance = new DatabaseHandler(context);

        return instance;
    }

    // All Static variables
    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "lwsaleswise";


    // salesman routes locations table name
    public static final String TABLE_SALESMAN_ROUTE = "tbl_salesman_route";

    //  Table routes locations Columns names
    public static final String KEY_ROUTE_ID = "id";
    public static final String KEY_ROUTE_DATA = "route_data";
    public static final String KEY_ROUTE_START_DATE = "route_start_date";
    public static final String KEY_ROUTE_END_DATE = "route_end_date";
    public static final String KEY_ROUTE_DISTANCE = "route_distance";
    public static final String KEY_ROUTE_IS_ALIVE = "route_is_alive";
    public static final String KEY_ROUTE_IS_SYNCED = "route_is_synced";
    public static final String KEY_ROUTE_SALESMAN_ID = "salesman_id";

    //create product table name
    public static final String TABLE_PRODUCT = "tbl_product";

    //  Table Products Columns names
    public static final String KEY_PROD_PK_ID = "id";
    public static final String KEY_PRODUCT_ID = "product_id";
    public static final String KEY_PRODUCT_COMPANY_ID = "company_id";
    public static final String KEY_PRODUCT_BARCODE = "barcode";
    public static final String KEY_PRODUCT_NAME = "name";
    public static final String KEY_PRODUCT_UNIT_ID = "unit_id";
    public static final String KEY_PRODUCT_UNIT_NAME = "unit_name";
    public static final String KEY_PRODUCT_COST = "cost";
    public static final String KEY_PRODUCT_PRICE = "price";
    public static final String KEY_PRODUCT_CATEGORY_ID = "category_id";
    public static final String KEY_PRODUCT_CATEGORY_NAME = "category_name";
    public static final String KEY_PRODUCT_TAX_METHOD = "tax_method";
    public static final String KEY_PRODUCT_TYPE = "type";    //standard
    public static final String KEY_PRODUCT_BRAND_ID = "brand_id";
    public static final String KEY_PRODUCT_BRAND_NAME = "brand_name";
    public static final String KEY_PRODUCT_WEIGHT = "weight";
    public static final String KEY_PRODUCT_MRP = "mrp";
    public static final String KEY_PRODUCT_GST_RATE = "gst_rate";
    public static final String KEY_PRODUCT_GST_NAME = "gst_name";
    public static final String KEY_PRODUCT_CESS = "gst_cess";
    public static final String KEY_PRODUCT_MFG_ID = "mfg_id";
    public static final String KEY_PRODUCT_MFG_NAME = "mfg_name";
    public static final String KEY_PRODUCT_ITEM_CODE = "item_code";
    public static final String KEY_PRODUCT_CGST_RATE = "cgst_rate";
    public static final String KEY_PRODUCT_SGST_RATE = "sgst_rate";
    public static final String KEY_PRODUCT_UNIT_PRICE = "unit_price";
    public static final String KEY_PRODUCT_DOZEN_PRICE = "dozen_price";
    public static final String KEY_PRODUCT_CASE_PRICE = "case_price";
    public static final String KEY_PRODUCT_CASE_SIZE = "case_size";
    public static final String KEY_PRODUCT_LAST_UPDATED = "last_updated";


    //create product table name
    public static final String TABLE_CUSTOMER = "tbl_customer";

    //  Table tbl_customer Columns names
    public static final String KEY_CUSTOMER_PK_ID = "id";
    public static final String KEY_CUSTOMER_ID = "customer_id";
    public static final String KEY_CUSTOMER_COMPANY_ID = "company_id";
    public static final String KEY_CUSTOMER_GROUP_ID = "group_id";
    public static final String KEY_CUSTOMER_GROUP_NAME = "group_name";
    public static final String KEY_CUSTOMER_CONTACT_PERSON_NAME = "contact_person_name";
    public static final String KEY_CUSTOMER_GST_NO = "gst_no";
    public static final String KEY_CUSTOMER_ADDRESS = "address";
    public static final String KEY_CUSTOMER_CITY = "city";
    public static final String KEY_CUSTOMER_STATE = "state";    //state tin no
    public static final String KEY_CUSTOMER_PIN_CODE = "pin_code";
    public static final String KEY_CUSTOMER_PHONE = "phone";
    public static final String KEY_CUSTOMER_EMAIL = "email";
    public static final String KEY_CUSTOMER_LATITUDE = "lat";
    public static final String KEY_CUSTOMER_LONGITUDE = "lng";
    public static final String KEY_CUSTOMER_FSSAI_NO = "fssai_no";
    public static final String KEY_CUSTOMER_BUSINESS_NAME = "business_name";
    public static final String KEY_CUSTOMER_BIT_ID = "bit_id";
    public static final String KEY_CUSTOMER_LAST_UPDATED = "last_updated";
    public static final String KEY_CUSTOMER_SALESMAN_ID = "user_id";
    public static final String KEY_CUSTOMER_IS_SYNCED = "is_synced";


    //create sale table name
    public static final String TABLE_SALE = "tbl_sale";

    //  Table TABLE_SALE Columns names
    public static final String KEY_SALE_ID = "id";
    public static final String KEY_SALE_DATE = "date";
    public static final String KEY_SALE_CUSTOMER_ID = "customer_id";
    public static final String KEY_SALE_OFFLINE_CUSTOMER_ID = "offline_customer_id";
    public static final String KEY_SALE_CUSTOMER_NAME = "customer_name";
    public static final String KEY_SALE_BILLER_ID = "biller_id";
    public static final String KEY_SALE_BILLER_NAME = "biller_name";
    public static final String KEY_SALE_NOTE = "note";
    public static final String KEY_SALE_TOTAl = "total";
    public static final String KEY_SALE_PRODUCT_TAX = "product_tax";
    public static final String KEY_SALE_TOTAL_TAX = "total_tax";
    public static final String KEY_SALE_GRAND_TOTAL = "grand_total";
    public static final String KEY_SALE_PAYMENT_STATUS = "payment_status";
    public static final String KEY_SALE_TOTAL_ITEMS = "total_items";
    public static final String KEY_SALE_CGST_TOTAL = "cgst_total";
    public static final String KEY_SALE_SGST_TOTAL = "sgst_total";
    public static final String KEY_SALE_IGST_TOTAL = "igst_total";
    public static final String KEY_SALE_CESS_TOTAL = "cess_total";
    public static final String KEY_SALE_COMPANY_ID = "company_id";
    public static final String KEY_SALE_DELIVERY_STATUS = "delivery_status";
    public static final String KEY_SALE_LATITUDE = "lat";
    public static final String KEY_SALE_LONGITUDE = "lng";


    //create sale transaction table table name
    public static final String TABLE_SALE_TRANSACTION = "tbl_sale_transaction";

    //  Table TABLE_SALE_TRANSACTION Columns names
    public static final String KEY_SALE_TRANS_ID = "id";
    public static final String KEY_SALE_TRANS_SALE_ID = "sale_id";
    public static final String KEY_SALE_TRANS_PRODUCT_ID = "product_id";
    public static final String KEY_SALE_TRANS_PRODUCT_CODE = "product_code";   //barcode
    public static final String KEY_SALE_TRANS_PRODUCT_NAME = "product_name";
    public static final String KEY_SALE_TRANS_PRODUCT_TYPE = "product_type";
    public static final String KEY_SALE_TRANS_PRODUCT_NET_UNIT_PRICE = "net_unit_price";
    public static final String KEY_SALE_TRANS_PRODUCT_UNIT_PRICE = "unit_price";
    public static final String KEY_SALE_TRANS_PRODUCT_QUANTITY = "quantity";
    public static final String KEY_SALE_TRANS_PRODUCT_TAX_RATE = "tax_rate";
    public static final String KEY_SALE_TRANS_PRODUCT_TAX = "tax";
    public static final String KEY_SALE_TRANS_SUBTOTAL = "subtotal";
    public static final String KEY_SALE_TRANS_PRODUCT_MRP = "mrp";
    public static final String KEY_SALE_TRANS_PRODUCT_REAL_UNIT_PRICE = "real_unit_price";
    public static final String KEY_SALE_TRANS_PRODUCT_UNIT_ID = "unit_id";
    public static final String KEY_SALE_TRANS_PRODUCT_UNIT_QTY = "unit_qty";    //actual qty
    public static final String KEY_SALE_TRANS_ITEM_UNIT_SIZE = "item_unit_size";       // unit size dozen 12, case = ?
    public static final String KEY_SALE_TRANS_ITEMS_UNIT = "item_unit";  //dozzen , case , unit
    public static final String KEY_SALE_TRANS_CGST_RATE = "cgst_rate";
    public static final String KEY_SALE_TRANS_SGST_RATE = "sgst_rate";
    public static final String KEY_SALE_TRANS_GST_CODE = "gst_code";
    public static final String KEY_SALE_TRANS_IGST_RATE = "igst_rate";
    public static final String KEY_SALE_TRANS_CGST_AMT = "cgst_amt";
    public static final String KEY_SALE_TRANS_SGST_AMT = "sgst_amt";
    public static final String KEY_SALE_TRANS_IGST_AMT = "igst_amt";
    public static final String KEY_SALE_TRANS_CESS_AMT = "cess_amt";
    public static final String KEY_SALE_TRANS_CESS_RATE = "cess_rate";
    public static final String KEY_SALE_TRANS_PRODUCT_TAX_METHOD = "tax_method ";


    //create tbl_product_synced_on table name
    public static final String TABLE_PRODUCT_SYNCED_ON = "tbl_product_synced_on";

    //  Table TABLE_PRODUCT_SYNCED_ON Columns names
    public static final String KEY_PRODUCT_SYNCED_ON_ID = "id";
    public static final String KEY_PRODUCT_SYNCED_ON_DATE = "synced_on";


    //create tbl_prod_categories table name
    public static final String TABLE_PRODUCT_CATEGORY = "tbl_prod_categories";

    //  Table TABLE_PRODUCT_CATEGORY Columns names
    public static final String KEY_PROD_CATEGORY_PK_ID = "id";
    public static final String KEY_PROD_CATEGORY_ID = "category_id";
    public static final String KEY_PROD_CATEGORY_NAME = "category_name";


    // state CODES table name
    public static final String TABLE_STATE_CODE = "tbl_state_code";

    //state table  colums names
    public static final String KEY_STATE_CODE_ID= "id";
    public static final String KEY_STATE_CODE_STATE_NAME= "statename";
    public static final String KEY_STATE_CODE_TIN_NUMBER  = "tinnumber";
    public static final String KEY_STATE_CODE_CODE = "statecode";

    // deliery person invoices
    public static final String TABLE_SALE_FOR_DELIVERY = "tbl_sale_delivery";

    //TABLE_SALE_FOR_DELIVERY colums name
    public static final String KEY_SALE_DELIVERY_ID = "id";   // primary KEy
    public static final String KEY_SALE_DELIVERY_ASSIGN_ID = "assign_id";
    public static final String KEY_SALE_DELIVERY_ASSIGN_DATE = "assign_date";
    public static final String KEY_SALE_DELIVERY_ASSIGN_PERSON_ID = "assign_person_id";
    public static final String KEY_SALE_DELIVERY_ASSIGN_INVOICE_ID = "assign_invoice_id";   //assign info table id
    public static final String KEY_SALE_DELIVERY_INVOICE_ID = "invoice_id";    // sale table id
    public static final String KEY_SALE_DELIVERY_INVOICE_NUMBER = "invoice_number";    // sale table in number
    public static final String KEY_SALE_DELIVERY_INVOICE_DATE = "invoice_date";
    public static final String KEY_SALE_DELIVERY_INVOICE_SERIAL_NUMBER = "invoice_serial_number";

    public static final String KEY_SALE_DELIVERY_INVOICE_CUSTOMER_ID = "customer_id";
    public static final String KEY_SALE_DELIVERY_INVOICE_CUSTOMER_NAME = "customer_name";
    public static final String KEY_SALE_DELIVERY_INVOICE_BILLER_ID = "biller_id";
    public static final String KEY_SALE_DELIVERY_INVOICE_BILLER_NAME = "biller_name";
    public static final String KEY_SALE_DELIVERY_INVOICE_NOTE = "note";
    public static final String KEY_SALE_DELIVERY_INVOICE_TOTAl = "total";
    public static final String KEY_SALE_DELIVERY_INVOICE_PRODUCT_TAX = "product_tax";
    public static final String KEY_SALE_DELIVERY_INVOICE_TOTAL_TAX = "total_tax";
    public static final String KEY_SALE_DELIVERY_INVOICE_GRAND_TOTAL = "grand_total";
    public static final String KEY_SALE_DELIVERY_INVOICE_PAYMENT_STATUS = "payment_status";
    public static final String KEY_SALE_DELIVERY_INVOICE_TOTAL_ITEMS = "total_items";
    public static final String KEY_SALE_DELIVERY_INVOICE_CGST_TOTAL = "cgst_total";
    public static final String KEY_SALE_DELIVERY_INVOICE_SGST_TOTAL = "sgst_total";
    public static final String KEY_SALE_DELIVERY_INVOICE_IGST_TOTAL = "igst_total";
    public static final String KEY_SALE_DELIVERY_INVOICE_CESS_TOTAL = "cess_total";
    public static final String KEY_SALE_DELIVERY_INVOICE_COMPANY_ID = "company_id";
    public static final String KEY_SALE_DELIVERY_INVOICE_DELIVERY_STATUS = "delivery_status";
    public static final String KEY_SALE_DELIVERY_IS_DELIVERY_STATUS_UPDATED = "is_delivery_status_updated";


    // deliery person invoices
    public static final String TABLE_SALE_PAYMENT = "tbl_sale_payment";

    public static final String KEY_SALE_PAYMENT_ID = "id";   // primary KEy
    public static final String KEY_SALE_PAYMENT_SERVER_ID = "server_id";   // primary KEy
    public static final String KEY_SALE_PAYMENT_DATE = "date";
    public static final String KEY_SALE_PAYMENT_SERVER_SALE_ID = "server_sale_id";
    public static final String KEY_SALE_PAYMENT_OFFLINE_SALE_ID = "offline_sale_id";
    public static final String KEY_SALE_PAYMENT_REFERENCE_NUMBER = "reference_number";
    public static final String KEY_SALE_PAYMENT_AMOUNT = "amount";
    public static final String KEY_SALE_PAYMENT_PAID_BY = "paid_by";
    public static final String KEY_SALE_PAYMENT_CHEQUE_NUMBER = "cheque_number";
    public static final String KEY_SALE_PAYMENT_CC_NO = "cc_no";
    public static final String KEY_SALE_PAYMENT_CC_HOLDER = "cc_holder";
    public static final String KEY_SALE_PAYMENT_CC_MONTH = "cc_month";
    public static final String KEY_SALE_PAYMENT_CC_YEAR = "cc_year";
    public static final String KEY_SALE_PAYMENT_CC_TYPE = "cc_type";
    public static final String KEY_SALE_PAYMENT_COMPANY_ID = "company_id";
    public static final String KEY_SALE_PAYMENT_IS_SYNC = "is_sync";     // 0->
    public static final String KEY_SALE_PAYMENT_SALESMAN_ID = "salesman_id";


    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d("in oncreate db", " in create db ");

        // Create Table tbl_salesman_route in DB
        String CREATE_SALESMAN_ROUTE_TABLE = "CREATE TABLE  IF NOT EXISTS " + TABLE_SALESMAN_ROUTE + "("
                + KEY_ROUTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_ROUTE_START_DATE + " TEXT, "
                + KEY_ROUTE_END_DATE + " TEXT, "
                + KEY_ROUTE_DATA + " LONGTEXT,"
                + KEY_ROUTE_DISTANCE + " DOUBLE,"
                + KEY_ROUTE_IS_ALIVE + " INTEGER, "
                + KEY_ROUTE_IS_SYNCED + " INTEGER, "
                + KEY_ROUTE_SALESMAN_ID + " INTEGER "
                +  ")";
        db.execSQL(CREATE_SALESMAN_ROUTE_TABLE);
        Log.d("CREATE_SALESMAN_ROUTE_E", CREATE_SALESMAN_ROUTE_TABLE);


        //create product table
        String CREATE_PRODUCT_TABLE = "CREATE TABLE  IF NOT EXISTS " + TABLE_PRODUCT + "("
                + KEY_PROD_PK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "     +  KEY_PRODUCT_ID + " INTEGER, "
                + KEY_PRODUCT_COMPANY_ID + " INTEGER, "         + KEY_PRODUCT_BARCODE + " VARCHAR, "
                + KEY_PRODUCT_NAME + " VARCHAR,"                + KEY_PRODUCT_UNIT_ID + " INTEGER, "
                + KEY_PRODUCT_UNIT_NAME + " VARCHAR, "          + KEY_PRODUCT_COST + " DOUBLE, "
                + KEY_PRODUCT_PRICE + " DOUBLE, "               + KEY_PRODUCT_CATEGORY_ID + " INTEGER, "
                + KEY_PRODUCT_CATEGORY_NAME + " VARCHAR, "      + KEY_PRODUCT_TAX_METHOD + " INTEGER, "
                + KEY_PRODUCT_TYPE + " VARCHAR, "               + KEY_PRODUCT_BRAND_ID + " INTEGER, "
                + KEY_PRODUCT_BRAND_NAME + " VARCHAR, "         + KEY_PRODUCT_WEIGHT + " DOUBLE, "
                + KEY_PRODUCT_MRP + " DOUBLE, "                 + KEY_PRODUCT_GST_RATE + " DOUBLE, "
                + KEY_PRODUCT_GST_NAME + " VARCHAR, "           + KEY_PRODUCT_CESS + " DOUBLE, "
                + KEY_PRODUCT_MFG_ID + " INTEGER, "             + KEY_PRODUCT_MFG_NAME + " VARCHAR, "
                + KEY_PRODUCT_ITEM_CODE + " INTEGER, "          + KEY_PRODUCT_CGST_RATE + " DOUBLE, "
                + KEY_PRODUCT_SGST_RATE + " DOUBLE, "           + KEY_PRODUCT_UNIT_PRICE + " DOUBLE, "
                + KEY_PRODUCT_DOZEN_PRICE + " DOUBLE, "         + KEY_PRODUCT_CASE_PRICE + " DOUBLE, "
                + KEY_PRODUCT_CASE_SIZE + " DOUBLE, "           + KEY_PRODUCT_LAST_UPDATED + " VARCHAR "
                +  ")";   //end of statement

        db.execSQL(CREATE_PRODUCT_TABLE);
        Log.d("CREATE_PRODUCT_TABLE", CREATE_PRODUCT_TABLE);


        //create TABLE_CUSTOMER table
        String CREATE_CUSTOMER_TABLE = "CREATE TABLE  IF NOT EXISTS " + TABLE_CUSTOMER + "("
                + KEY_CUSTOMER_PK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "          +  KEY_CUSTOMER_ID + " INTEGER, "
                + KEY_CUSTOMER_COMPANY_ID + " INTEGER, "                 +  KEY_CUSTOMER_GROUP_ID + " INTEGER, "
                + KEY_CUSTOMER_GROUP_NAME + " VARCHAR, "                 +  KEY_CUSTOMER_BUSINESS_NAME + " VARCHAR, "
                + KEY_CUSTOMER_CONTACT_PERSON_NAME + " VARCHAR, "        +  KEY_CUSTOMER_GST_NO + " VARCHAR, "
                + KEY_CUSTOMER_ADDRESS + " VARCHAR, "                    +  KEY_CUSTOMER_CITY + " VARCHAR, "
                + KEY_CUSTOMER_STATE + " VARCHAR, "                      +  KEY_CUSTOMER_PIN_CODE + " VARCHAR, "
                + KEY_CUSTOMER_PHONE + " VARCHAR, "                      +  KEY_CUSTOMER_EMAIL + " VARCHAR, "
                + KEY_CUSTOMER_LATITUDE + " DOUBLE, "                    +  KEY_CUSTOMER_LONGITUDE + " DOUBLE, "
                + KEY_CUSTOMER_FSSAI_NO + " VARCHAR, "                   +  KEY_CUSTOMER_BIT_ID + " INTEGER, "
                + KEY_CUSTOMER_LAST_UPDATED + " VARCHAR, "               +  KEY_CUSTOMER_SALESMAN_ID + " INTEGER, "
                + KEY_CUSTOMER_IS_SYNCED + " INTEGER"
                +  ")";   //end of statement

        db.execSQL(CREATE_CUSTOMER_TABLE);
        Log.d("CREATE_CUSTOMER_TABLE", CREATE_CUSTOMER_TABLE);


        //create TABLE_SALE table
        String CREATE_SALE_TABLE = "CREATE TABLE  IF NOT EXISTS "   + TABLE_SALE + "("
                + KEY_SALE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "            +  KEY_SALE_DATE + " VARCHAR, "
                + KEY_SALE_CUSTOMER_ID + " INTEGER, "               +  KEY_SALE_CUSTOMER_NAME + " VARCHAR, "
                + KEY_SALE_BILLER_ID + " INTEGER, "                 +  KEY_SALE_BILLER_NAME + " VARCHAR, "
                + KEY_SALE_NOTE + " VARCHAR, "                      +  KEY_SALE_TOTAl + " DOUBLE, "
                + KEY_SALE_PRODUCT_TAX + " DOUBLE, "                +  KEY_SALE_TOTAL_TAX + " DOUBLE, "
                + KEY_SALE_PAYMENT_STATUS + " VARCHAR, "            +  KEY_SALE_GRAND_TOTAL + " DOUBLE, "
                + KEY_SALE_TOTAL_ITEMS + " INTEGER, "               +  KEY_SALE_CGST_TOTAL + " DOUBLE, "
                + KEY_SALE_SGST_TOTAL + " INTEGER, "                +  KEY_SALE_IGST_TOTAL + " DOUBLE, "
                + KEY_SALE_CESS_TOTAL + " INTEGER, "                +  KEY_SALE_COMPANY_ID + " DOUBLE, "
                + KEY_SALE_DELIVERY_STATUS + " INTEGER, "           +  KEY_SALE_OFFLINE_CUSTOMER_ID + " INTEGER ,"
                + KEY_SALE_LATITUDE + " DOUBLE, "                    +  KEY_SALE_LONGITUDE + " DOUBLE "
                +  ")";   //end of statement

        db.execSQL(CREATE_SALE_TABLE);
        Log.d("CREATE_SALE_TABLE", CREATE_SALE_TABLE);


        //create TABLE_SALE_TRANSACTION table
        String CREATE_TABLE_SALE_TRANSACTION = "CREATE TABLE IF NOT EXISTS "   + TABLE_SALE_TRANSACTION + "("
                + KEY_SALE_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "          +  KEY_SALE_TRANS_SALE_ID + " INTEGER, "
                + KEY_SALE_TRANS_PRODUCT_ID + " INTEGER, "              +  KEY_SALE_TRANS_PRODUCT_CODE + " VARCHAR, "
                + KEY_SALE_TRANS_PRODUCT_NAME + " VARCHAR, "            +  KEY_SALE_TRANS_PRODUCT_TYPE + " VARCHAR, "
                + KEY_SALE_TRANS_PRODUCT_NET_UNIT_PRICE + " DOUBLE, "   +  KEY_SALE_TRANS_PRODUCT_UNIT_PRICE + " DOUBLE, "
                + KEY_SALE_TRANS_PRODUCT_QUANTITY + " DOUBLE, "         +  KEY_SALE_TRANS_PRODUCT_TAX_RATE + " DOUBLE, "
                + KEY_SALE_TRANS_PRODUCT_TAX + " DOUBLE, "              +  KEY_SALE_TRANS_SUBTOTAL + " DOUBLE, "
                + KEY_SALE_TRANS_PRODUCT_MRP + " DOUBLE, "              +  KEY_SALE_TRANS_PRODUCT_REAL_UNIT_PRICE + " DOUBLE, "
                + KEY_SALE_TRANS_PRODUCT_UNIT_ID + " INTEGER, "         +  KEY_SALE_TRANS_PRODUCT_UNIT_QTY + " DOUBLE, "
                + KEY_SALE_TRANS_ITEM_UNIT_SIZE + " DOUBLE, "           +  KEY_SALE_TRANS_ITEMS_UNIT + " VARCHAR, "
                + KEY_SALE_TRANS_CGST_RATE + " DOUBLE, "                +  KEY_SALE_TRANS_SGST_RATE + " DOUBLE, "
                + KEY_SALE_TRANS_GST_CODE + " DOUBLE, "                 +  KEY_SALE_TRANS_IGST_RATE + " DOUBLE, "
                + KEY_SALE_TRANS_CGST_AMT + " DOUBLE, "                 +  KEY_SALE_TRANS_SGST_AMT + " DOUBLE, "
                + KEY_SALE_TRANS_IGST_AMT + " DOUBLE, "                 +  KEY_SALE_TRANS_CESS_RATE + " DOUBLE, "
                + KEY_SALE_TRANS_CESS_AMT + " DOUBLE, "                 +  KEY_SALE_TRANS_PRODUCT_TAX_METHOD + " INTEGER "
                +  ")";   //end of statement

        db.execSQL(CREATE_TABLE_SALE_TRANSACTION);
        Log.d("CREATE_TABLE_SALE_TRANS", CREATE_TABLE_SALE_TRANSACTION);

        // Create Table TABLE_PRODUCT_SYNCED_ON in DB
        String CREATE_PRODUCT_SYNCED_ON_TABLE = "CREATE TABLE  IF NOT EXISTS " + TABLE_PRODUCT_SYNCED_ON + "("
                + KEY_PRODUCT_SYNCED_ON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_PRODUCT_SYNCED_ON_DATE + " TEXT "
                +  ")";

        db.execSQL(CREATE_PRODUCT_SYNCED_ON_TABLE);
        Log.d("CREATE_PRODUCT_SYNCED_O", CREATE_PRODUCT_SYNCED_ON_TABLE);


        // Create Table TABLE_CUSTOMER_SYNCED_ON in DB
        String CREATE_PRODUCTS_CATEGORY = "CREATE TABLE  IF NOT EXISTS " + TABLE_PRODUCT_CATEGORY + "("
                + KEY_PROD_CATEGORY_PK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_PROD_CATEGORY_ID + " INTEGER, "
                + KEY_PROD_CATEGORY_NAME + " VARCHAR "
                +  ")";

        db.execSQL(CREATE_PRODUCTS_CATEGORY);
        Log.d("CREATE_PRODUCTS_CATEGO", CREATE_PRODUCTS_CATEGORY);

        //create Table STATE_CODE in DB
        String CREATE_STATE_CODE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_STATE_CODE + "("
                + KEY_STATE_CODE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT ,"
                + KEY_STATE_CODE_STATE_NAME + " TEXT , "
                + KEY_STATE_CODE_TIN_NUMBER + " INTEGER, "
                + KEY_STATE_CODE_CODE + " TEXT " +")";

        db.execSQL(CREATE_STATE_CODE_TABLE);
        Log.d("CREATE_STATE_CODE_TABLE", CREATE_STATE_CODE_TABLE);

        //insert state code in table
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('1','Andaman and Nicobar Islands','35','AN')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('2','Andhra Pradesh','28','AP')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('3','Andhra Pradesh (New)','37','AD')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('4','Arunachal Pradesh','12','AR')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('5','Assam','18','AS')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('6','Bihar','10','BH')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('7','Chandigarh','04','CH')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('8','Chattisgarh','22','CT')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('9','Dadra and Nagar Haveli','26','DN')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('10','Daman and Diu','25','DD')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('11','Delhi','07','DL')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('12','Goa','30','GA')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('13','Gujarat','24','GJ')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('14','Haryana','06','HR')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('15','Himachal Pradesh','02','HP')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('16','Jammu and Kashmir','01','JK')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('17','Jharkhand','20','JH')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('18','Karnataka','29','KA')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('19','Kerala','32','KL')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('20','Lakshadweep Islands','31','LD')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('21','Madhya Pradesh','23','MP')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('22','Maharashtra','27','MH')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('23','Manipur','14','MN')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('24','Meghalaya','17','ME')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('25','Mizoram','15','MI')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('26','Nagaland','13','NL')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('27','Odisha','21','OR')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('28','Pondicherry','34','PY')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('29','Punjab','03','PB')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('30','Rajasthan','08','RJ')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('31','Sikkim','11','SK')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('32','Tamil Nadu','33','TN')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('33','Telangana','36','TS')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('34','Tripura','16','TR')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('35','Uttar Pradesh','09','UP')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('36','Uttarakhand','05','UT')");
        db.execSQL("INSERT INTO " + TABLE_STATE_CODE + " VALUES ('37','West Bengal','19','WB')");


        // Create TABLE_SALE_FOR_DELIVERY in DB
        String CREATE_TABLE_SALE_FOR_DELIVERY = "CREATE TABLE  IF NOT EXISTS " + TABLE_SALE_FOR_DELIVERY + "("

                + KEY_SALE_DELIVERY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "     + KEY_SALE_DELIVERY_ASSIGN_ID + " INTEGER, "
                + KEY_SALE_DELIVERY_ASSIGN_DATE + " TEXT, "                         + KEY_SALE_DELIVERY_ASSIGN_PERSON_ID + " INTEGER,"
                + KEY_SALE_DELIVERY_ASSIGN_INVOICE_ID + " INTEGER,"                 + KEY_SALE_DELIVERY_INVOICE_ID + " INTEGER, "
                + KEY_SALE_DELIVERY_INVOICE_NUMBER + " TEXT,"
                + KEY_SALE_DELIVERY_INVOICE_DATE + " TEXT,"                         + KEY_SALE_DELIVERY_INVOICE_SERIAL_NUMBER + " TEXT, "
                + KEY_SALE_DELIVERY_INVOICE_CUSTOMER_ID + " INTEGER,"               + KEY_SALE_DELIVERY_INVOICE_CUSTOMER_NAME + " TEXT, "
                + KEY_SALE_DELIVERY_INVOICE_BILLER_ID + " INTEGER,"                 + KEY_SALE_DELIVERY_INVOICE_BILLER_NAME + " TEXT, "
                + KEY_SALE_DELIVERY_INVOICE_NOTE + " TEXT,"                         + KEY_SALE_DELIVERY_INVOICE_TOTAl + " DOUBLE, "
                + KEY_SALE_DELIVERY_INVOICE_PRODUCT_TAX + " DOUBLE,"                + KEY_SALE_DELIVERY_INVOICE_TOTAL_TAX + " DOUBLE, "
                + KEY_SALE_DELIVERY_INVOICE_GRAND_TOTAL + " DOUBLE,"                + KEY_SALE_DELIVERY_INVOICE_PAYMENT_STATUS + " VARCHAR, "
                + KEY_SALE_DELIVERY_INVOICE_TOTAL_ITEMS + " INTEGER,"                + KEY_SALE_DELIVERY_INVOICE_CGST_TOTAL + " DOUBLE, "
                + KEY_SALE_DELIVERY_INVOICE_SGST_TOTAL + " DOUBLE,"                 + KEY_SALE_DELIVERY_INVOICE_IGST_TOTAL + " DOUBLE, "
                + KEY_SALE_DELIVERY_INVOICE_CESS_TOTAL + " DOUBLE,"                 + KEY_SALE_DELIVERY_INVOICE_COMPANY_ID + " INTEGER, "
                + KEY_SALE_DELIVERY_INVOICE_DELIVERY_STATUS + " INTEGER, "           + KEY_SALE_DELIVERY_IS_DELIVERY_STATUS_UPDATED + " INTEGER"   // 0 -> not updated   1 -> updated

                +  ")";

        db.execSQL(CREATE_TABLE_SALE_FOR_DELIVERY);
        Log.d("CREATE_TABLE_SALE_FOR_D", CREATE_TABLE_SALE_FOR_DELIVERY);


        //create product table
        String CREATE_TABLE_SALE_PAYMENT = "CREATE TABLE  IF NOT EXISTS " + TABLE_SALE_PAYMENT + "("
                + KEY_SALE_PAYMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "      + KEY_SALE_PAYMENT_SERVER_ID + " INTEGER, "
                +  KEY_SALE_PAYMENT_DATE + " TEXT, "
                + KEY_SALE_PAYMENT_SERVER_SALE_ID + " INTEGER, "                    + KEY_SALE_PAYMENT_OFFLINE_SALE_ID + " INTEGER, "
                + KEY_SALE_PAYMENT_REFERENCE_NUMBER + " TEXT, "                     + KEY_SALE_PAYMENT_AMOUNT + " DOUBLE, "
                + KEY_SALE_PAYMENT_PAID_BY + " TEXT, "                              + KEY_SALE_PAYMENT_CHEQUE_NUMBER + " TEXT, "
                + KEY_SALE_PAYMENT_CC_NO + " TEXT, "                                + KEY_SALE_PAYMENT_CC_HOLDER + " TEXT, "
                + KEY_SALE_PAYMENT_CC_MONTH + " TEXT, "                             + KEY_SALE_PAYMENT_CC_YEAR + " TEXT, "
                + KEY_SALE_PAYMENT_CC_TYPE + " TEXT, "                              + KEY_SALE_PAYMENT_COMPANY_ID + " INTEGER, "
                + KEY_SALE_PAYMENT_IS_SYNC + " INTEGER, "                            + KEY_SALE_PAYMENT_SALESMAN_ID + " INTEGER "
                +  ")";   //end of statement

        db.execSQL(CREATE_TABLE_SALE_PAYMENT);
        Log.d("CREATE_TABLE_SALE_PAYME", CREATE_TABLE_SALE_PAYMENT);

    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
    }
}
