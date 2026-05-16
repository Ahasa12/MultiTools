package com.example.tool.tools.mediaplayer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.tool.models.MediaItem;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    
    private PlaylistDatabaseHelper dbHelper;
    
    public PlaylistManager(Context context) {
        dbHelper = new PlaylistDatabaseHelper(context);
    }
    
    public long createPlaylist(String name) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(PlaylistDatabaseHelper.COLUMN_NAME, name);
        values.put(PlaylistDatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis());
        
        return db.insert(PlaylistDatabaseHelper.TABLE_PLAYLISTS, null, values);
    }
    
    public boolean addToPlaylist(long playlistId, MediaItem mediaItem) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Check if already in playlist
        String selection = PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID + " = ? AND " + 
                          PlaylistDatabaseHelper.COLUMN_MEDIA_PATH + " = ?";
        String[] selectionArgs = {String.valueOf(playlistId), mediaItem.getPath()};
        
        Cursor cursor = db.query(PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS, 
            null, selection, selectionArgs, null, null, null);
        
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        
        if (!exists) {
            ContentValues values = new ContentValues();
            values.put(PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID, playlistId);
            values.put(PlaylistDatabaseHelper.COLUMN_MEDIA_PATH, mediaItem.getPath());
            values.put(PlaylistDatabaseHelper.COLUMN_MEDIA_TITLE, mediaItem.getTitle());
            values.put(PlaylistDatabaseHelper.COLUMN_MEDIA_TYPE, mediaItem.getType());
            values.put(PlaylistDatabaseHelper.COLUMN_ADDED_AT, System.currentTimeMillis());
            
            return db.insert(PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS, null, values) != -1;
        }
        
        return false;
    }
    
    public boolean removeFromPlaylist(long playlistId, String mediaPath) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        String whereClause = PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID + " = ? AND " + 
                            PlaylistDatabaseHelper.COLUMN_MEDIA_PATH + " = ?";
        String[] whereArgs = {String.valueOf(playlistId), mediaPath};
        
        return db.delete(PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS, whereClause, whereArgs) > 0;
    }
    
    public boolean deletePlaylist(long playlistId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // First delete all items
        String whereItems = PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID + " = ?";
        String[] whereArgs = {String.valueOf(playlistId)};
        db.delete(PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS, whereItems, whereArgs);
        
        // Then delete playlist
        return db.delete(PlaylistDatabaseHelper.TABLE_PLAYLISTS, whereItems, whereArgs) > 0;
    }
    
    public List<MediaItem> getPlaylistItems(long playlistId) {
        List<MediaItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String selection = PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID + " = ?";
        String[] selectionArgs = {String.valueOf(playlistId)};
        String orderBy = PlaylistDatabaseHelper.COLUMN_ADDED_AT + " ASC";
        
        Cursor cursor = db.query(PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS, 
            null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor.moveToFirst()) {
            do {
                MediaItem item = new MediaItem();
                item.setPath(cursor.getString(cursor.getColumnIndexOrThrow(
                    PlaylistDatabaseHelper.COLUMN_MEDIA_PATH)));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(
                    PlaylistDatabaseHelper.COLUMN_MEDIA_TITLE)));
                item.setType(cursor.getString(cursor.getColumnIndexOrThrow(
                    PlaylistDatabaseHelper.COLUMN_MEDIA_TYPE)));
                
                items.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return items;
    }
    
    public List<MediaItem> getPlaylists() {
        List<MediaItem> playlists = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(PlaylistDatabaseHelper.TABLE_PLAYLISTS, 
            null, null, null, null, null, 
            PlaylistDatabaseHelper.COLUMN_CREATED_AT + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                MediaItem playlist = new MediaItem();
                playlist.setId(cursor.getLong(cursor.getColumnIndexOrThrow(
                    PlaylistDatabaseHelper.COLUMN_ID)));
                playlist.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(
                    PlaylistDatabaseHelper.COLUMN_NAME)));
                playlist.setType("playlist");
                
                // Get item count
                long playlistId = playlist.getId();
                String countQuery = "SELECT COUNT(*) FROM " + 
                    PlaylistDatabaseHelper.TABLE_PLAYLIST_ITEMS + 
                    " WHERE " + PlaylistDatabaseHelper.COLUMN_PLAYLIST_ID + " = " + playlistId;
                
                Cursor countCursor = db.rawQuery(countQuery, null);
                if (countCursor.moveToFirst()) {
                    int count = countCursor.getInt(0);
                    playlist.setArtist(count + " items");
                }
                countCursor.close();
                
                playlists.add(playlist);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return playlists;
    }
    
    public void savePlaylistToJson(long playlistId, String filePath) {
        List<MediaItem> items = getPlaylistItems(playlistId);
        
        try {
            JSONArray jsonArray = new JSONArray();
            for (MediaItem item : items) {
                JSONObject jsonItem = new JSONObject();
                jsonItem.put("path", item.getPath());
                jsonItem.put("title", item.getTitle());
                jsonItem.put("type", item.getType());
                jsonArray.put(jsonItem);
            }
            
            // TODO: Save JSON to file
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    private static class PlaylistDatabaseHelper extends SQLiteOpenHelper {
        
        private static final String DATABASE_NAME = "playlists.db";
        private static final int DATABASE_VERSION = 1;
        
        // Playlists table
        static final String TABLE_PLAYLISTS = "playlists";
        static final String COLUMN_ID = "_id";
        static final String COLUMN_NAME = "name";
        static final String COLUMN_CREATED_AT = "created_at";
        
        // Playlist items table
        static final String TABLE_PLAYLIST_ITEMS = "playlist_items";
        static final String COLUMN_PLAYLIST_ID = "playlist_id";
        static final String COLUMN_MEDIA_PATH = "media_path";
        static final String COLUMN_MEDIA_TITLE = "media_title";
        static final String COLUMN_MEDIA_TYPE = "media_type";
        static final String COLUMN_ADDED_AT = "added_at";
        
        PlaylistDatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }
        
        @Override
        public void onCreate(SQLiteDatabase db) {
            // Create playlists table
            String CREATE_PLAYLISTS_TABLE = "CREATE TABLE " + TABLE_PLAYLISTS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_NAME + " TEXT,"
                    + COLUMN_CREATED_AT + " INTEGER)";
            db.execSQL(CREATE_PLAYLISTS_TABLE);
            
            // Create playlist items table
            String CREATE_PLAYLIST_ITEMS_TABLE = "CREATE TABLE " + TABLE_PLAYLIST_ITEMS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_PLAYLIST_ID + " INTEGER,"
                    + COLUMN_MEDIA_PATH + " TEXT,"
                    + COLUMN_MEDIA_TITLE + " TEXT,"
                    + COLUMN_MEDIA_TYPE + " TEXT,"
                    + COLUMN_ADDED_AT + " INTEGER,"
                    + "FOREIGN KEY(" + COLUMN_PLAYLIST_ID + ") REFERENCES " 
                    + TABLE_PLAYLISTS + "(" + COLUMN_ID + "))";
            db.execSQL(CREATE_PLAYLIST_ITEMS_TABLE);
        }
        
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYLISTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYLIST_ITEMS);
            onCreate(db);
        }
    }
}









