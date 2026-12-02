package com.example.electricitybillcalculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity.db";
    private static final int DATABASE_VERSION = 2;

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "rebate REAL, " +
                "total_charges REAL, " +
                "final_cost REAL)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            db.execSQL("ALTER TABLE bills RENAME TO bills_old");

            String sql = "CREATE TABLE bills (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "month TEXT, " +
                    "units INTEGER, " +
                    "rebate REAL, " +
                    "total_charges REAL, " +
                    "final_cost REAL)";

            db.execSQL(sql);

            db.execSQL(
                    "INSERT INTO bills " +
                            "(id, month, units, rebate, total_charges, final_cost) " +
                            "SELECT id, month, units, rebate, total_charges, final_cost " +
                            "FROM bills_old"
            );

            db.execSQL("DROP TABLE bills_old");
        }
    }

    // Insert bill
    public long insertBill(String month, int units,
                           int rebate, double total,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", total);
        values.put("final_cost", finalCost);

        return db.insert("bills", null, values);
    }

    // Retrieve all bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null);
    }

    // Retrieve one bill
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)});
    }

    // Update bill
    public int updateBill(int id, String month,
                          int units, int rebate,
                          double total, double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", total);
        values.put("final_cost", finalCost);

        return db.update(
                "bills",
                values,
                "id = ?",
                new String[]{String.valueOf(id)});
    }

    // Delete bill
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                "bills",
                "id = ?",
                new String[]{String.valueOf(id)});
    }
}
