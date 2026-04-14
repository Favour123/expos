package com.finance.mobile.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.finance.mobile.data.db.DatabaseContract;
import com.finance.mobile.data.db.DatabaseHelper;

import org.json.JSONArray;
import org.json.JSONObject;

public class MigrationRepository {
    private static final String TAG = "MigrationRepository";
    private static final String LEGACY_KEY = "legacy_async_storage_export";
    private static final String MIGRATION_KEY = "asyncstorage_to_sqlite_v1";

    private final DatabaseHelper dbHelper;
    private final Context context;

    public MigrationRepository(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    public void migrateIfNeeded() {
        if (isMigrationComplete()) {
            return;
        }

        String legacyJson = context.getSharedPreferences("legacy_migration", Context.MODE_PRIVATE)
                .getString(LEGACY_KEY, null);

        if (legacyJson == null || legacyJson.trim().isEmpty()) {
            markMigrationComplete();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            JSONObject root = new JSONObject(legacyJson);
            JSONArray users = root.optJSONArray("pfms_users");
            JSONArray txs = root.optJSONArray("pfms_transactions");

            if (users != null) {
                for (int i = 0; i < users.length(); i++) {
                    JSONObject user = users.getJSONObject(i);
                    ContentValues values = new ContentValues();
                    values.put(DatabaseContract.COL_ID, user.optString("id"));
                    values.put(DatabaseContract.COL_NAME, user.optString("name"));
                    values.put(DatabaseContract.COL_EMAIL, user.optString("email"));
                    values.put(DatabaseContract.COL_PASSWORD, user.optString("password"));
                    db.insertWithOnConflict(DatabaseContract.TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }

            if (txs != null) {
                for (int i = 0; i < txs.length(); i++) {
                    JSONObject tx = txs.getJSONObject(i);
                    ContentValues values = new ContentValues();
                    values.put(DatabaseContract.COL_ID, tx.optString("id"));
                    values.put(DatabaseContract.COL_USER_ID, tx.optString("userId"));
                    values.put(DatabaseContract.COL_TYPE, tx.optString("type"));
                    values.put(DatabaseContract.COL_AMOUNT, tx.optDouble("amount"));
                    values.put(DatabaseContract.COL_CATEGORY, tx.optString("category"));
                    values.put(DatabaseContract.COL_DESCRIPTION, tx.optString("description"));
                    values.put(DatabaseContract.COL_DATE_ISO, tx.optString("date"));
                    db.insertWithOnConflict(DatabaseContract.TABLE_TRANSACTIONS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
                }
            }

            ContentValues state = new ContentValues();
            state.put(DatabaseContract.COL_MIGRATION_KEY, MIGRATION_KEY);
            state.put(DatabaseContract.COL_COMPLETED, 1);
            db.insertWithOnConflict(DatabaseContract.TABLE_MIGRATION_STATE, null, state, SQLiteDatabase.CONFLICT_REPLACE);

            db.setTransactionSuccessful();
        } catch (Exception ex) {
            Log.e(TAG, "Migration failed", ex);
        } finally {
            db.endTransaction();
        }
    }

    private boolean isMigrationComplete() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_MIGRATION_STATE, null,
                DatabaseContract.COL_MIGRATION_KEY + "=?", new String[]{MIGRATION_KEY},
                null, null, null);
        boolean complete = cursor.moveToFirst() &&
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.COL_COMPLETED)) == 1;
        cursor.close();
        return complete;
    }

    private void markMigrationComplete() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues state = new ContentValues();
        state.put(DatabaseContract.COL_MIGRATION_KEY, MIGRATION_KEY);
        state.put(DatabaseContract.COL_COMPLETED, 1);
        db.insertWithOnConflict(DatabaseContract.TABLE_MIGRATION_STATE, null, state, SQLiteDatabase.CONFLICT_REPLACE);
    }
}
