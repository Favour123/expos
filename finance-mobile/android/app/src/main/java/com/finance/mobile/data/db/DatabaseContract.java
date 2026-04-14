package com.finance.mobile.data.db;

public final class DatabaseContract {
    private DatabaseContract() {
    }

    public static final String DATABASE_NAME = "finance_mobile.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String TABLE_MIGRATION_STATE = "migration_state";

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    public static final String COL_USER_ID = "user_id";
    public static final String COL_TYPE = "type";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATE_ISO = "date_iso";

    public static final String COL_MIGRATION_KEY = "migration_key";
    public static final String COL_COMPLETED = "completed";
}
