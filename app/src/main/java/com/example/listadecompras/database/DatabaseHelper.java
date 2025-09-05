package com.example.listadecompras.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "shopping_list.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla de productos
    public static final String TABLE_SHOPPING_ITEMS = "shopping_items";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_PRODUCT_NAME = "product_name";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_DATE = "date";

    private static final String CREATE_TABLE_SHOPPING_ITEMS =
        "CREATE TABLE " + TABLE_SHOPPING_ITEMS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
        COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'pendiente', " +
        COLUMN_DATE + " INTEGER NOT NULL" +
        ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SHOPPING_ITEMS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOPPING_ITEMS);
        onCreate(db);
    }
}
