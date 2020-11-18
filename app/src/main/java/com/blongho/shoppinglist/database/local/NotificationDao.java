package com.blongho.shoppinglist.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.blongho.shoppinglist.model.Notification;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Notification notification);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void update(Notification notification);

    void delete(Notification notification);

    @Query("SELECT * FROM NOTIFICATIONS ORDER BY id")
    LiveData<List<Notification>> getAll();

}
