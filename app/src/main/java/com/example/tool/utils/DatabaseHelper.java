package com.example.tool.utils;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "multitool_cache.db";
    private static final int DATABASE_VERSION = 1;
    
    // Tables
    private static final String TABLE_CACHE = "cache";
    private static final String TABLE_HISTORY = "history";
    
    // Cache table columns
    private static final String KEY_CACHE_ID = "id";
    private static final String KEY_CACHE_KEY = "cache_key";
    private static final String KEY_CACHE_VALUE = "cache_value";
    private static final String KEY_CACHE_TIMESTAMP = "timestamp";
    private static final String KEY_CACHE_TTL = "ttl";
    
    // History table columns
    private static final String KEY_HISTORY_ID = "id";
    private static final String KEY_HISTORY_TYPE = "type";
    private static final String KEY_HISTORY_DATA = "data";
    private static final String KEY_HISTORY_TIMESTAMP = "timestamp";
    
    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create cache table
        String CREATE_CACHE_TABLE = "CREATE TABLE " + TABLE_CACHE + "("
                + KEY_CACHE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_CACHE_KEY + " TEXT UNIQUE,"
                + KEY_CACHE_VALUE + " TEXT,"
                + KEY_CACHE_TIMESTAMP + " INTEGER,"
                + KEY_CACHE_TTL + " INTEGER"
                + ")";
        db.execSQL(CREATE_CACHE_TABLE);
        
        // Create history table
        String CREATE_HISTORY_TABLE = "CREATE TABLE " + TABLE_HISTORY + "("
                + KEY_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_HISTORY_TYPE + " TEXT,"
                + KEY_HISTORY_DATA + " TEXT,"
                + KEY_HISTORY_TIMESTAMP + " INTEGER"
                + ")";
        db.execSQL(CREATE_HISTORY_TABLE);
        
        // Create indexes
        db.execSQL("CREATE INDEX idx_cache_key ON " + TABLE_CACHE + "(" + KEY_CACHE_KEY + ")");
        db.execSQL("CREATE INDEX idx_cache_timestamp ON " + TABLE_CACHE + "(" + KEY_CACHE_TIMESTAMP + ")");
        db.execSQL("CREATE INDEX idx_history_type ON " + TABLE_HISTORY + "(" + KEY_HISTORY_TYPE + ")");
        db.execSQL("CREATE INDEX idx_history_timestamp ON " + TABLE_HISTORY + "(" + KEY_HISTORY_TIMESTAMP + ")");
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CACHE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }
    
    // Cache methods
    public void putCache(String key, String value, long ttl) {
        SQLiteDatabase db = this.getWritableDatabase();
        long timestamp = System.currentTimeMillis();
        
        db.execSQL("DELETE FROM " + TABLE_CACHE + " WHERE " + KEY_CACHE_KEY + " = ?", 
                   new String[]{key});
        
        String sql = "INSERT INTO " + TABLE_CACHE + "(" 
                   + KEY_CACHE_KEY + "," + KEY_CACHE_VALUE + "," 
                   + KEY_CACHE_TIMESTAMP + "," + KEY_CACHE_TTL 
                   + ") VALUES(?,?,?,?)";
        db.execSQL(sql, new Object[]{key, value, timestamp, ttl});
        db.close();
    }
    
    public String getCache(String key) {
        SQLiteDatabase db = this.getReadableDatabase();
        String value = null;
        
        String sql = "SELECT " + KEY_CACHE_VALUE + " FROM " + TABLE_CACHE 
                   + " WHERE " + KEY_CACHE_KEY + " = ? AND (" 
                   + KEY_CACHE_TIMESTAMP + " + " + KEY_CACHE_TTL + ") > ?";
        
        Cursor cursor = db.rawQuery(sql, new String[]{key, String.valueOf(System.currentTimeMillis())});
        
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }
        
        cursor.close();
        db.close();
        return value;
    }
    
    public void clearExpiredCache() {
        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "DELETE FROM " + TABLE_CACHE 
                   + " WHERE (" + KEY_CACHE_TIMESTAMP + " + " + KEY_CACHE_TTL + ") <= ?";
        db.execSQL(sql, new String[]{String.valueOf(System.currentTimeMillis())});
        db.close();
    }
    
    // History methods
    public void addHistory(String type, String data) {
        SQLiteDatabase db = this.getWritableDatabase();
        long timestamp = System.currentTimeMillis();
        
        String sql = "INSERT INTO " + TABLE_HISTORY + "(" 
                   + KEY_HISTORY_TYPE + "," + KEY_HISTORY_DATA + "," 
                   + KEY_HISTORY_TIMESTAMP + ") VALUES(?,?,?)";
        db.execSQL(sql, new Object[]{type, data, timestamp});
        db.close();
    }
    
    public Cursor getHistory(String type, int limit) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_HISTORY 
                   + " WHERE " + KEY_HISTORY_TYPE + " = ?" 
                   + " ORDER BY " + KEY_HISTORY_TIMESTAMP + " DESC" 
                   + " LIMIT ?";
        return db.rawQuery(sql, new String[]{type, String.valueOf(limit)});
    }
}








