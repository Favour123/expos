package com.finance.mobile.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.finance.mobile.data.db.DatabaseContract;
import com.finance.mobile.data.db.DatabaseHelper;
import com.finance.mobile.model.Summary;
import com.finance.mobile.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionRepository {
    private final DatabaseHelper dbHelper;

    public TransactionRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public List<Transaction> getTransactions(String userId) {
        List<Transaction> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_TRANSACTIONS, null,
                DatabaseContract.COL_USER_ID + "=?", new String[]{userId},
                null, null, DatabaseContract.COL_DATE_ISO + " DESC");
        while (cursor.moveToNext()) {
            items.add(mapTransaction(cursor));
        }
        cursor.close();
        return items;
    }

    public void addTransaction(String userId, String type, double amount, String category, String description, String dateIso) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.COL_ID, "tx_" + UUID.randomUUID());
        values.put(DatabaseContract.COL_USER_ID, userId);
        values.put(DatabaseContract.COL_TYPE, type);
        values.put(DatabaseContract.COL_AMOUNT, amount);
        values.put(DatabaseContract.COL_CATEGORY, category);
        values.put(DatabaseContract.COL_DESCRIPTION, description);
        values.put(DatabaseContract.COL_DATE_ISO, dateIso);
        db.insert(DatabaseContract.TABLE_TRANSACTIONS, null, values);
    }

    public void deleteTransaction(String id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseContract.TABLE_TRANSACTIONS, DatabaseContract.COL_ID + "=?", new String[]{id});
    }

    public Summary getMonthlySummary(String userId, String monthPrefix) {
        Summary summary = new Summary();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseContract.TABLE_TRANSACTIONS, null,
                DatabaseContract.COL_USER_ID + "=? AND " + DatabaseContract.COL_DATE_ISO + " LIKE ?",
                new String[]{userId, monthPrefix + "%"}, null, null, null);
        while (cursor.moveToNext()) {
            String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_TYPE));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.COL_AMOUNT));
            if ("income".equals(type)) {
                summary.addIncome(amount);
            } else {
                summary.addExpense(amount);
            }
        }
        cursor.close();
        return summary;
    }

    private Transaction mapTransaction(Cursor cursor) {
        return new Transaction(
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_TYPE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseContract.COL_AMOUNT)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.COL_DATE_ISO))
        );
    }
}
