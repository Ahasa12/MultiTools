package com.example.tool.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.tool.models.Event;
import com.example.tool.models.FileItem;
import com.example.tool.models.Note;
import com.example.tool.utils.Converters;

@Database(
    entities = {
        Note.class,
        Event.class,
        FileItem.class,
        AppSettingsDao.Setting.class
    },
    version = 2,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract NotesDao notesDao();
    public abstract CalendarEventsDao calendarEventsDao();
    public abstract FileHistoryDao fileHistoryDao();
    public abstract AppSettingsDao appSettingsDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                "multitool_database"
            ).fallbackToDestructiveMigration()
             .build();
        }
        return instance;
    }
}
