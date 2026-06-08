package com.example.nurin_electricbillapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity.db";
    private static final String TABLE = "bill_table";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "unit INTEGER, " +
                "total REAL, " +
                "rebate INTEGER, " +
                "finalCost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // Helper: builds the row data used by both insert and update
    private ContentValues buildValues(String month, int unit, double total, int rebate, double finalCost) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("unit", unit);
        values.put("total", total);
        values.put("rebate", rebate);
        values.put("finalCost", finalCost);
        return values;
    }

    public boolean insertData(String month, int unit, double total, int rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = buildValues(month, unit, total, rebate, finalCost);
        return db.insert(TABLE, null, values) != -1;
    }

    public Cursor getAllData() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE, null);
    }

    public Cursor getDataById(int id) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE + " WHERE id = ?",
                new String[]{String.valueOf(id)});
    }

    public boolean updateData(int id, String month, int unit, double total, int rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = buildValues(month, unit, total, rebate, finalCost);
        return db.update(TABLE, values, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteData(int id) {
        return getWritableDatabase().delete(
                TABLE, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }
}