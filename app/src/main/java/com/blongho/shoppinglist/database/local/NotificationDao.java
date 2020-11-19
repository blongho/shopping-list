package com.blongho.shoppinglist.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Delete;

import com.blongho.shoppinglist.model.AppNotification;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(AppNotification appNotification);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void update(AppNotification appNotification);
    
   @Delete
    void delete(AppNotification appNotification);

    @Query("SELECT * FROM notifications ORDER BY id")
    LiveData<List<AppNotification>> getAll();

}
