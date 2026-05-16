package com.example.tool.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.tool.models.FileItem;
import java.util.List;

@Dao
public interface FileHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FileItem fileItem);

    @Update
    void update(FileItem fileItem);

    @Delete
    void delete(FileItem fileItem);

    @Query("SELECT * FROM files ORDER BY id DESC")
    LiveData<List<FileItem>> getAllFiles();

    @Query("SELECT * FROM files WHERE mimeType LIKE '%' || :mimeType || '%' ORDER BY id DESC")
    LiveData<List<FileItem>> getFilesByMimeType(String mimeType);

    @Query("SELECT * FROM files WHERE name LIKE '%' || :query || '%' ORDER BY id DESC")
    LiveData<List<FileItem>> searchFiles(String query);

    @Query("DELETE FROM files")
    void deleteAll();
}




