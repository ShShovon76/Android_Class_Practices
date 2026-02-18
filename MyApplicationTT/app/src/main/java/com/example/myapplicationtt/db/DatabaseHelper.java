package com.example.myapplicationtt.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "app_db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_USER = "users";
    public static final String TABLE_ADDERS = "address" ;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE_USER =
                "CREATE TABLE " + TABLE_USER + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT," +
                        "email TEXT," +
                        "password TEXT," +
                        "phone TEXT," +
                        "gender TEXT," +
                        "dob TEXT," +
                        "country TEXT," +
                        "skills TEXT," +
                        "terms INTEGER," +
                        "imagePath TEXT" +        // ✅ NEW
                        ")";
        db.execSQL(CREATE_TABLE_USER);

        String CREATE_TABLE_ADDRES =
                "CREATE TABLE " + TABLE_ADDERS + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT," +
                        "city TEXT," +
                        "po TEXT" +
                        ")";
        db.execSQL(CREATE_TABLE_ADDRES);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADDERS);
        onCreate(db);
    }
}
