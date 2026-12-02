package com.example.voltbill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "voltbill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_BILLS = "bills";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNIT = "unit";
    private static final String COL_TOTAL_CHARGES = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNIT + " INTEGER NOT NULL, "
                + COL_TOTAL_CHARGES + " REAL NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_FINAL_COST + " REAL NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public long insertBill(String month, int unit, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);
        return db.insert(TABLE_BILLS, null, values);
    }

    public ArrayList<BillRecord> getAllBills() {
        ArrayList<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BILLS, null, null, null, null, null, COL_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH));
                int unit = cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNIT));
                double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES));
                int rebate = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REBATE));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST));
                list.add(new BillRecord(id, month, unit, totalCharges, rebate, finalCost));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public BillRecord getBillById(int billId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)},
                null, null, null
        );

        BillRecord record = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
            String month = cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNIT));
            double totalCharges = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES));
            int rebate = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REBATE));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST));
            record = new BillRecord(id, month, unit, totalCharges, rebate, finalCost);
            cursor.close();
        }
        return record;
    }

    public int updateBill(int id, String month, int unit, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);
        return db.update(TABLE_BILLS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BILLS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}
