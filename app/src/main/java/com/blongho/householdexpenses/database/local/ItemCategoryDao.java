package com.blongho.householdexpenses.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ItemCategory;
import java.util.List;

@Dao
interface ItemCategoryDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  void insert(final ItemCategory... categories);

  @Update(onConflict = OnConflictStrategy.REPLACE)
  void update(final ItemCategory... categories);

  @Delete
  void delete(final ItemCategory... categories);

  @Query("DELETE FROM ITEM_CATEGORY")
  void deleteAll();

  @Query("SELECT * FROM ITEM_CATEGORY WHERE id=:id")
  ItemCategory selectById(final long id);

  @Query("SELECT * FROM ITEM_CATEGORY WHERE LOWER(name)=:category")
  ItemCategory selectByName(final String category);

  @Query("SELECT * FROM ITEM_CATEGORY ORDER BY name ASC")
  LiveData<List<ItemCategory>> getAll();

  @Query("SELECT name FROM ITEM_CATEGORY")
  LiveData<List<String>> categories();

  @Query("SELECT COUNT(*) FROM ITEM_CATEGORY")
  long count();
}
