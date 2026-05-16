package com.example.tool.utils;

import androidx.room.TypeConverter;

import java.util.Date;

public class Converters {
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
    
    @TypeConverter
    public static String fromStringArray(String[] array) {
        if (array == null || array.length == 0) {
            return "";
        }
        return String.join(",", array);
    }
    
    @TypeConverter
    public static String[] toStringArray(String data) {
        if (data == null || data.isEmpty()) {
            return new String[0];
        }
        return data.split(",");
    }
}








