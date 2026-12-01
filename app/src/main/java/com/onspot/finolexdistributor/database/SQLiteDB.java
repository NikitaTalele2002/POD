package com.onspot.finolexdistributor.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class SQLiteDB {
    private static final String DATABASE_NAME = "SQLiteDB.db";
    private static final int DATABASE_VERSION = 5;
    private final Context context;
    private DatabaseHelper DBHelper;
    private static final String TABLE_FINOLEX = "table_finolex";
    private static final String TABLE_TXN = "table_txn";

    static final String SKU_NAME = "sku_name";
    static final String SKU_DESC = "sku_desc";
    static final String SCANNED_CODE = "scanned_code";
    static final String SKU_PIECES = "sku_pieces";
    static final String LENGTH = "length";
    static final String UOM = "uom";
    static final String UNIQ_TXN_ID = "uniq_txn_id";
    static final String UNIQ_TXN = "uniq_txn";

    public SQLiteDB(Context ctx) {

        this.context = ctx;
        DBHelper = new DatabaseHelper(context);
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {

        DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            try {
                String CREATE_FINOLEX = "CREATE TABLE IF NOT EXISTS " + TABLE_FINOLEX
                        + "( id  INTEGER PRIMARY KEY AUTOINCREMENT ,"
                        + SKU_NAME + " TEXT ,"
                        + SKU_DESC + " TEXT ,"
                        + SKU_PIECES + " INTEGER ,"
                        + LENGTH + " TEXT ,"
                        + UOM + " TEXT ,"
                        + UNIQ_TXN + " TEXT ,"
                        + UNIQ_TXN_ID + " TEXT ,"
                        + SCANNED_CODE + " TEXT )";

                String CREATE_TXN = "CREATE TABLE IF NOT EXISTS " + TABLE_TXN
                        + "( id  INTEGER PRIMARY KEY AUTOINCREMENT ,"
                        + UNIQ_TXN_ID + " TEXT ,"
                        + UNIQ_TXN + " TEXT )";

                db.execSQL(CREATE_FINOLEX);
                db.execSQL(CREATE_TXN);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_FINOLEX);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TXN);
            onCreate(db);
        }

        @Override
        public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            throw new SQLiteException("Can't downgrade database from version " +
                    oldVersion + " to " + newVersion);
        }
    }

    public SQLiteDB open() throws SQLException {
        DBHelper.getWritableDatabase();
        return this;
    }

    public void close() {

        DBHelper.close();
    }

    public void addMasterData(SKUModel model) {
        try {
            SQLiteDatabase db = DBHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(SKU_NAME, model.getSkuName());
            values.put(SKU_DESC, model.getSkuDesc());
            values.put(SCANNED_CODE, model.getScannedCode());
            values.put(SKU_PIECES, model.getSkuPieces());
            values.put(LENGTH, model.getLength());
            values.put(UOM, model.getUom());
            values.put(UNIQ_TXN_ID, model.getUniqTxnId());
            values.put(UNIQ_TXN, model.getUniqTxn());
            db.insert(TABLE_FINOLEX, null, values);
            db.close();
            Log.d("TABLE_FINOLEX", "Data inserted");
        } catch (Exception e) {
            Log.d("Exception", String.valueOf(e));
        }
    }

    public void addTXNData(TXNModel model) {
        try {
            SQLiteDatabase db = DBHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(UNIQ_TXN_ID, model.getTxnID());
            values.put(UNIQ_TXN, model.getTxnCode());
            db.insert(TABLE_TXN, null, values);
            db.close();
            Log.d("TABLE_TXN", "Data inserted");
        } catch (Exception e) {
            Log.d("Exception", String.valueOf(e));
        }
    }

    public boolean ifCodeExists(String skuCode) {
        Cursor cursor = null;
        String checkQuery = "SELECT " + SCANNED_CODE + " FROM " + TABLE_FINOLEX + " WHERE " + SCANNED_CODE + "= '"
                + skuCode + "'";
        SQLiteDatabase db = DBHelper.getWritableDatabase();
        cursor = db.rawQuery(checkQuery, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }

    // get all offline sync data
    public ArrayList<SKUModel> getAllMasterData() {
        ArrayList<SKUModel> contactList = new ArrayList<SKUModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_FINOLEX;
        SQLiteDatabase db = DBHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            try {
                do {
                    SKUModel contact = new SKUModel();
                    contact.setSkuDesc(cursor.getString(cursor.getColumnIndexOrThrow(SKU_DESC)));
                    contact.setSkuName(cursor.getString(cursor.getColumnIndexOrThrow(SKU_NAME)));
                    contact.setScannedCode(cursor.getString(cursor.getColumnIndexOrThrow(SCANNED_CODE)));
                    contact.setLength(cursor.getString(cursor.getColumnIndexOrThrow(LENGTH)));
                    contact.setSkuPieces(cursor.getInt(cursor.getColumnIndexOrThrow(SKU_PIECES)));
                    contact.setUom(cursor.getString(cursor.getColumnIndexOrThrow(UOM)));
                    contact.setUniqTxnId(cursor.getString(cursor.getColumnIndexOrThrow(UNIQ_TXN_ID)));
                    contact.setUniqTxn(cursor.getString(cursor.getColumnIndexOrThrow(UNIQ_TXN)));
                    // Adding contact to list
                    contactList.add(contact);
                    // Log.v("NAME", "DATABASE" + cursor.getString(4));
                } while (cursor.moveToNext());
            } catch (Exception e) {
                Log.v("SUPRAGYAN", "Exception");
            }
        }
        cursor.close();
        db.close();
        // return contact list
        return contactList;
    }

    public ArrayList<TXNModel> getAllTXNData() {
        ArrayList<TXNModel> contactList = new ArrayList<TXNModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_TXN;
        SQLiteDatabase db = DBHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            try {
                do {
                    TXNModel contact = new TXNModel();
                    contact.setTxnID(cursor.getString(cursor.getColumnIndexOrThrow(UNIQ_TXN_ID)));
                    contact.setTxnCode(cursor.getString(cursor.getColumnIndexOrThrow(UNIQ_TXN)));
                    // Adding contact to list
                    contactList.add(contact);
                    // Log.v("NAME", "DATABASE" + cursor.getString(4));
                } while (cursor.moveToNext());
            } catch (Exception e) {
                Log.v("SUPRAGYAN", "Exception");
            }
        }
        cursor.close();
        db.close();
        // return contact list
        return contactList;
    }

    public void emptyMasterTable() {
        SQLiteDatabase db = DBHelper.getWritableDatabase();
        db.execSQL("delete from " + TABLE_FINOLEX);
        db.close();
    }

    public void deleteSkuByCode(String skuCode) {
        SQLiteDatabase db = DBHelper.getWritableDatabase();
        String whereClause = SCANNED_CODE + " = ?";
        String[] whereArgs = new String[] { skuCode };

        int deletedRows = db.delete(TABLE_FINOLEX, whereClause, whereArgs);
        Log.d("DB_DELETE", "Deleted " + deletedRows + " rows for SKU: " + skuCode);
    }

}
