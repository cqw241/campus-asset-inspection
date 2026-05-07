package com.example.campus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "campus_assets.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ASSETS = "assets";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_LAT = "latitude";
    public static final String COLUMN_LON = "longitude";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_PHOTO = "photo_path";
    public static final String COLUMN_TIME = "create_time";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_ASSETS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_TYPE + " TEXT, " +
                    COLUMN_LAT + " REAL, " +
                    COLUMN_LON + " REAL, " +
                    COLUMN_STATUS + " INTEGER, " +
                    COLUMN_PHOTO + " TEXT, " +
                    COLUMN_TIME + " INTEGER);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASSETS);
        onCreate(db);
    }

    public long addAsset(AssetItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, item.getName());
        values.put(COLUMN_TYPE, item.getType());
        values.put(COLUMN_LAT, item.getLatitude());
        values.put(COLUMN_LON, item.getLongitude());
        values.put(COLUMN_STATUS, item.getStatus());
        values.put(COLUMN_PHOTO, item.getPhotoPath());
        values.put(COLUMN_TIME, item.getCreateTime());
        return db.insert(TABLE_ASSETS, null, values);
    }

    public List<AssetItem> getAllAssets() {
        List<AssetItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ASSETS, null, null, null, null, null, COLUMN_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                AssetItem item = new AssetItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                item.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                item.setType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)));
                item.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LAT)));
                item.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LON)));
                item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                item.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO)));
                item.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIME)));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
