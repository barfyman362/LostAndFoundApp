package com.example.lostandfoundapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "lost_found.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "adverts";

    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_NAME = "name";
    public static final String COL_PHONE = "phone";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "date";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE = "image";
    public static final String COL_POSTED_TIME = "posted_time";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // creates the table the first time the database is used
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT, " +
                COL_NAME + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_IMAGE + " TEXT, " +
                COL_POSTED_TIME + " TEXT)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // adds a new advert to the database
    public boolean insertAdvert(String type, String name, String phone, String description,
                                String category, String date, String location,
                                String image, String postedTime) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_NAME, name);
        values.put(COL_PHONE, phone);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_CATEGORY, category);
        values.put(COL_DATE, date);
        values.put(COL_LOCATION, location);
        values.put(COL_IMAGE, image);
        values.put(COL_POSTED_TIME, postedTime);

        long result = db.insert(TABLE_NAME, null, values);

        return result != -1;
    }

    // gets all adverts from the database
    public ArrayList<Advert> getAllAdverts() {
        ArrayList<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                adverts.add(getAdvertFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return adverts;
    }

    // gets adverts matching the chosen category
    public ArrayList<Advert> getAdvertsByCategory(String category) {
        ArrayList<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_CATEGORY + " = ? ORDER BY " + COL_ID + " DESC",
                new String[]{category}
        );

        if (cursor.moveToFirst()) {
            do {
                adverts.add(getAdvertFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return adverts;
    }

    public Advert getAdvert(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        Advert advert = null;

        if (cursor.moveToFirst()) {
            advert = getAdvertFromCursor(cursor);
        }

        cursor.close();
        return advert;
    }

    // removes an advert from the database
    public boolean deleteAdvert(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int deletedRows = db.delete(
                TABLE_NAME,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return deletedRows > 0;
    }

    private Advert getAdvertFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
        String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
        String phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));
        String image = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE));
        String postedTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTED_TIME));

        return new Advert(id, type, name, phone, description, category, date, location, image, postedTime);
    }
}