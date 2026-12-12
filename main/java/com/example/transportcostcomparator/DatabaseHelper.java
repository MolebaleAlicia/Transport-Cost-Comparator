package com.example.transportcostcomparator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "transport_cost_comparator.db";
    // Version 2: added travel days/dates, category, recommendation and date created
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_NAME = "transport_reports";
    private static final String COL_ID = "id";
    private static final String COL_MODE = "mode_of_transport";
    private static final String COL_TYPE = "transport_type";
    private static final String COL_DISTANCE = "distance_per_day";
    private static final String COL_COST_KM = "cost_per_km";
    private static final String COL_DAYS = "travel_days";
    private static final String COL_DATES = "travel_dates";
    private static final String COL_DAILY_COST = "daily_cost";
    private static final String COL_MONTHLY_COST = "monthly_cost";
    private static final String COL_MONTHLY_DISTANCE = "monthly_distance";
    private static final String COL_CATEGORY = "cost_category";
    private static final String COL_RECOMMENDATION = "recommendation";
    private static final String COL_CREATED = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MODE + " TEXT, " +
                COL_TYPE + " TEXT, " +
                COL_DISTANCE + " REAL, " +
                COL_COST_KM + " REAL, " +
                COL_DAYS + " INTEGER, " +
                COL_DATES + " TEXT, " +
                COL_DAILY_COST + " REAL, " +
                COL_MONTHLY_COST + " REAL, " +
                COL_MONTHLY_DISTANCE + " REAL, " +
                COL_CATEGORY + " TEXT, " +
                COL_RECOMMENDATION + " TEXT, " +
                COL_CREATED + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /** Saves a report. Returns the new row id, or -1 if the insert failed. */
    public long insertReport(TransportReport r) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MODE, r.getModeOfTransport());
        values.put(COL_TYPE, r.getTransportType());
        values.put(COL_DISTANCE, r.getDistancePerDay());
        values.put(COL_COST_KM, r.getCostPerKm());
        values.put(COL_DAYS, r.getTravelDays());
        values.put(COL_DATES, r.getTravelDates());
        values.put(COL_DAILY_COST, r.getDailyCost());
        values.put(COL_MONTHLY_COST, r.getMonthlyCost());
        values.put(COL_MONTHLY_DISTANCE, r.getMonthlyDistance());
        values.put(COL_CATEGORY, r.getCategory());
        values.put(COL_RECOMMENDATION, r.getRecommendation());
        values.put(COL_CREATED, r.getCreatedAt());

        return db.insert(TABLE_NAME, null, values);
    }

    /** All saved reports, newest first. */
    public ArrayList<TransportReport> getAllReports() {
        ArrayList<TransportReport> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
        try {
            while (cursor.moveToNext()) {
                list.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /** One report by id, or null if it does not exist. */
    public TransportReport getReportById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    /** The most recently saved report, or null if the table is empty. */
    public TransportReport getLatestReport() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC LIMIT 1", null);
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    private TransportReport fromCursor(Cursor c) {
        TransportReport r = new TransportReport(
                c.getString(c.getColumnIndexOrThrow(COL_MODE)),
                c.getString(c.getColumnIndexOrThrow(COL_TYPE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_DISTANCE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_COST_KM)),
                c.getInt(c.getColumnIndexOrThrow(COL_DAYS)),
                c.getString(c.getColumnIndexOrThrow(COL_DATES)),
                c.getDouble(c.getColumnIndexOrThrow(COL_DAILY_COST)),
                c.getDouble(c.getColumnIndexOrThrow(COL_MONTHLY_COST)),
                c.getDouble(c.getColumnIndexOrThrow(COL_MONTHLY_DISTANCE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(COL_RECOMMENDATION)),
                c.getString(c.getColumnIndexOrThrow(COL_CREATED)));
        r.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        return r;
    }
}
