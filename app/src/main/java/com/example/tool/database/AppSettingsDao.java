package com.example.tool.database;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.PrimaryKey;
import androidx.room.Query;

@Dao
public interface AppSettingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSetting(Setting setting);

    @Query("SELECT value FROM app_settings WHERE key = :key")
    String getSetting(String key);

    @Query("UPDATE app_settings SET value = :value WHERE key = :key")
    void updateSetting(String key, String value);

    @Query("DELETE FROM app_settings WHERE key = :key")
    void deleteSetting(String key);

    @Entity(tableName = "app_settings")
    class Setting {
        @PrimaryKey
        @NonNull
        public String key = "";
        public String value;
    }
}


