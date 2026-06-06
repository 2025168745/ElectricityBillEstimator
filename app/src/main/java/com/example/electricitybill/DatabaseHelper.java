package com.aqil.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity_bills.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "bills";
    public static final String COL_ID = "_id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " INTEGER NOT NULL, " +
                COL_REBATE + " REAL NOT NULL, " +
                COL_TOTAL_CHARGES + " REAL NOT NULL, " +
                COL_FINAL_COST + " REAL NOT NULL)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // INSERT
    public long insertBill(String month, int units, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH, month);
        cv.put(COL_UNITS, units);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_TOTAL_CHARGES, totalCharges);
        cv.put(COL_FINAL_COST, finalCost);
        long id = db.insert(TABLE, null, cv);
        db.close();
        return id;
    }

    // GET ALL
    public List<String[]> getAllBills() {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE, null, null, null, null, null, COL_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                String[] row = new String[]{
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_UNITS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_REBATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
                };
                list.add(row);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // GET ONE BY ID
    public String[] getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            String[] row = new String[]{
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_UNITS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_REBATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_FINAL_COST))
            };
            cursor.close();
            db.close();
            return row;
        }
        db.close();
        return null;
    }

    // UPDATE
    public int updateBill(int id, String month, int units, double rebate, double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH, month);
        cv.put(COL_UNITS, units);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_TOTAL_CHARGES, totalCharges);
        cv.put(COL_FINAL_COST, finalCost);
        int rows = db.update(TABLE, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // DELETE
    public void deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}