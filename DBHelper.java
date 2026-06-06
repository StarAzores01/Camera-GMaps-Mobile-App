package com.example.pincam;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Local SQLite database helper for user registration and login.
 *
 * This follows the SQLiteOpenHelper pattern from the MAD II module,
 * but adapts the table/fields to the PinCam app package and screens.
 */
public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "pincam_register.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_PERSON = "person";
    public static final String COL_NAME = "name";
    public static final String COL_DOB = "dob";
    public static final String COL_PASSCODE = "passcode";
    public static final String COL_CITY = "city";
    public static final String COL_STATE = "state";
    public static final String COL_PINCODE = "pincode";
    public static final String COL_PHONE = "phone_number";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_PERSON + " (" +
                        COL_NAME + " TEXT NOT NULL, " +
                        COL_DOB + " TEXT NOT NULL, " +
                        COL_PASSCODE + " TEXT PRIMARY KEY, " +
                        COL_CITY + " TEXT NOT NULL, " +
                        COL_STATE + " TEXT NOT NULL, " +
                        COL_PINCODE + " TEXT NOT NULL, " +
                        COL_PHONE + " TEXT NOT NULL UNIQUE" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PERSON);
        onCreate(db);
    }

    public boolean insertData(String name, String dob, String passcode,
                              String city, String state, String pincode,
                              String phoneNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DOB, dob);
        values.put(COL_PASSCODE, passcode);
        values.put(COL_CITY, city);
        values.put(COL_STATE, state);
        values.put(COL_PINCODE, pincode);
        values.put(COL_PHONE, phoneNumber);

        long result = db.insert(TABLE_PERSON, null, values);
        return result != -1;
    }

    public boolean checkPasscode(String passcode) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_PASSCODE + " FROM " + TABLE_PERSON + " WHERE " + COL_PASSCODE + " = ?",
                new String[]{passcode}
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkPhone(String phoneNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_PHONE + " FROM " + TABLE_PERSON + " WHERE " + COL_PHONE + " = ?",
                new String[]{phoneNumber}
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkUserCredentials(String phoneNumber, String passcode) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_PERSON + " WHERE " + COL_PHONE + " = ? AND " + COL_PASSCODE + " = ?",
                new String[]{phoneNumber, passcode}
        );
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }


    public Cursor getUserByPhone(String phoneNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PERSON + " WHERE " + COL_PHONE + " = ?",
                new String[]{phoneNumber}
        );
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PERSON + " ORDER BY " + COL_NAME + " ASC",
                null
        );
    }

}
