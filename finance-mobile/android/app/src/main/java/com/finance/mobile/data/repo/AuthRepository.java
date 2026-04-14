package com.finance.mobile.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.finance.mobile.data.db.DatabaseContract;
import com.finance.mobile.data.db.DatabaseHelper;
import com.finance.mobile.model.User;

import java.util.UUID;

public class AuthRepository {
    private static final String PREFS_NAME = "pfms_session";
    private static final String KEY_USER_ID = "pfms_session";
    private final DatabaseHelper dbHelper;
    private final SharedPreferences prefs;

    public AuthRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public User login(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_USERS, null,
                DatabaseContract.COL_EMAIL + "=? AND " + DatabaseContract.COL_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        if (cursor.moveToFirst()) {
            User user = mapUser(cursor);
            setSessionUserId(user.getId());
            cursor.close();
            return user;
        }
        cursor.close();
        return null;
    }

    public User register(String name, String email, String password) {
        if (findByEmail(email) != null) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String userId = "user_" + UUID.randomUUID();
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.COL_ID, userId);
        values.put(DatabaseContract.COL_NAME, name);
        values.put(DatabaseContract.COL_EMAIL, email);
        values.put(DatabaseContract.COL_PASSWORD, password);
        db.insert(DatabaseContract.TABLE_USERS, null, values);
        setSessionUserId(userId);
        return new User(userId, name, email, password);
    }

    public User getSessionUser() {
        String userId = prefs.getString(KEY_USER_ID, null);
        if (userId == null) {
            return null;
        }
        return findById(userId);
    }

    public void logout() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }

    public void ensureDemoUser() {
        String email = "demo@pfms.com";
        if (findByEmail(email) != null) {
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.COL_ID, "user_demo_123");
        values.put(DatabaseContract.COL_NAME, "Demo User");
        values.put(DatabaseContract.COL_EMAIL, email);
        values.put(DatabaseContract.COL_PASSWORD, "demo123");
        db.insert(DatabaseContract.TABLE_USERS, null, values);
    }

    public User findById(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_USERS, null, DatabaseContract.COL_ID + "=?",
                new String[]{userId}, null, null, null);
        if (!cursor.moveToFirst()) {
            cursor.close();
            return null;
        }
        User user = mapUser(cursor);
        cursor.close();
        return user;
    }

    private User findByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_USERS, null, DatabaseContract.COL_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (!cursor.moveToFirst()) {
            cursor.close();
            return null;
        }
        User user = mapUser(cursor);
        cursor.close();
        return user;
    }

    private void setSessionUserId(String userId) {
        prefs.edit().putString(KEY_USER_ID, userId).apply();
    }

    private User mapUser(Cursor cursor) {
        return new User(
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_PASSWORD))
        );
    }
}
