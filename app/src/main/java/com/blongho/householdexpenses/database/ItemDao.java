package com.blongho.householdexpenses.database;

import android.provider.ContactsContract.CommonDataKinds.Note;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.Item;
import java.util.List;

@Dao
public interface ItemDao {

  @Insert
  void insert(final Item... items);

  @Update
  void update(final Item... items);

  @Delete
  void delete(final Item... items);

  @Query("DELETE FROM items")
  void deleteAll();

  @Query("SELECT * FROM items ORDER BY id DESC, updated DESC, cost DESC")
  LiveData<List<Item>> getAll();
}
