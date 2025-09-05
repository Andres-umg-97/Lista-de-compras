package com.example.listadecompras.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.listadecompras.model.ShoppingItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ShoppingItemDAO {
    private DatabaseHelper dbHelper;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public ShoppingItemDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insertItem(ShoppingItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PRODUCT_NAME, item.getProductName());
        values.put(DatabaseHelper.COLUMN_STATUS, item.getStatus());
        values.put(DatabaseHelper.COLUMN_DATE, item.getDate().getTime());

        long id = db.insert(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, values);
        db.close();
        return id;
    }

    public List<ShoppingItem> getAllItems() {
        List<ShoppingItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, null, null, null, null,
                DatabaseHelper.COLUMN_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = cursorToItem(cursor);
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public List<ShoppingItem> getItemsByStatus(String status) {
        List<ShoppingItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_STATUS + " = ?";
        String[] selectionArgs = {status};

        Cursor cursor = db.query(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, selection, selectionArgs,
                null, null, DatabaseHelper.COLUMN_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = cursorToItem(cursor);
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public List<ShoppingItem> getItemsByDate(String date) {
        List<ShoppingItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Corregir el problema de zona horaria usando 'localtime' en lugar de 'unixepoch'
        String selection = "date(" + DatabaseHelper.COLUMN_DATE + "/1000, 'unixepoch', 'localtime') = ?";
        String[] selectionArgs = {date};

        Cursor cursor = db.query(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, selection, selectionArgs,
                null, null, DatabaseHelper.COLUMN_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                ShoppingItem item = cursorToItem(cursor);
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public void updateItem(ShoppingItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PRODUCT_NAME, item.getProductName());
        values.put(DatabaseHelper.COLUMN_STATUS, item.getStatus());
        values.put(DatabaseHelper.COLUMN_DATE, item.getDate().getTime());

        String whereClause = DatabaseHelper.COLUMN_ID + " = ?";
        String[] whereArgs = {String.valueOf(item.getId())};

        db.update(DatabaseHelper.TABLE_SHOPPING_ITEMS, values, whereClause, whereArgs);
        db.close();
    }

    public void deleteItem(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DatabaseHelper.COLUMN_ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};

        db.delete(DatabaseHelper.TABLE_SHOPPING_ITEMS, whereClause, whereArgs);
        db.close();
    }

    public void deleteAllPurchasedItems() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = DatabaseHelper.COLUMN_STATUS + " = ?";
        String[] whereArgs = {"comprado"};

        db.delete(DatabaseHelper.TABLE_SHOPPING_ITEMS, whereClause, whereArgs);
        db.close();
    }

    public void deleteAllItems() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, null);
        db.close();
    }

    public int getPurchasedItemsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DatabaseHelper.COLUMN_STATUS + " = ?";
        String[] selectionArgs = {"comprado"};

        Cursor cursor = db.query(DatabaseHelper.TABLE_SHOPPING_ITEMS, null, selection, selectionArgs,
                null, null, null);

        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    private ShoppingItem cursorToItem(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String productName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS));
        long dateMillis = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE));

        return new ShoppingItem(id, productName, status, new Date(dateMillis));
    }
}
