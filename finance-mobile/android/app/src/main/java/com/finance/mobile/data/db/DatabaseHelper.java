package com.finance.mobile.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + DatabaseContract.TABLE_USERS + " (" +
                DatabaseContract.COL_ID + " TEXT PRIMARY KEY, " +
                DatabaseContract.COL_NAME + " TEXT NOT NULL, " +
                DatabaseContract.COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                DatabaseContract.COL_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + DatabaseContract.TABLE_TRANSACTIONS + " (" +
                DatabaseContract.COL_ID + " TEXT PRIMARY KEY, " +
                DatabaseContract.COL_USER_ID + " TEXT NOT NULL, " +
                DatabaseContract.COL_TYPE + " TEXT NOT NULL, " +
                DatabaseContract.COL_AMOUNT + " REAL NOT NULL, " +
                DatabaseContract.COL_CATEGORY + " TEXT NOT NULL, " +
                DatabaseContract.COL_DESCRIPTION + " TEXT, " +
                DatabaseContract.COL_DATE_ISO + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + DatabaseContract.COL_USER_ID + ") REFERENCES " +
                DatabaseContract.TABLE_USERS + "(" + DatabaseContract.COL_ID + "))");

        db.execSQL("CREATE TABLE " + DatabaseContract.TABLE_MIGRATION_STATE + " (" +
                DatabaseContract.COL_MIGRATION_KEY + " TEXT PRIMARY KEY, " +
                DatabaseContract.COL_COMPLETED + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.TABLE_MIGRATION_STATE);
        onCreate(db);
    }
}
