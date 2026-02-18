package com.example.myemployerapplication.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "app_db";

    public static final int DB_VERSION = 1;

    public static final String TABLE_EMPLOYEE = "employees";

    public DatabaseHelper( Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE_EMPLOYEE = "CREATE TABLE "+ TABLE_EMPLOYEE + " ("+
                "id INTEGER PRIMARY KEY AUTOINCREMENT,"+
               "name TEXT,"+
                "email TEXT,"+
                "phone TEXT," +
                "age INTEGER,"+
                "salary REAL,"+
                "active INTEGER,"+
                "joiningDate TEXT,"+
                "department TEXT,"+
                "skills TEXT,"+
                "profileImagePath TEXT"+
        ")";
        db.execSQL(CREATE_TABLE_EMPLOYEE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF Exists "+ TABLE_EMPLOYEE);
        onCreate(db);
    }
}
