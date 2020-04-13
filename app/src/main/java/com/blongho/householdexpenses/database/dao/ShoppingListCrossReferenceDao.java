package com.blongho.householdexpenses.database.dao;

import static androidx.room.OnConflictStrategy.REPLACE;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ShoppingListItemCrossRef;
import java.util.List;

@Dao
public interface ShoppingListCrossReferenceDao {

  @Insert(onConflict = REPLACE)
  void insert(ShoppingListItemCrossRef... itemCrossRef);

  @Update(onConflict = REPLACE)
  void update(ShoppingListItemCrossRef... itemCrossRef);

  @Delete
  void delete(ShoppingListItemCrossRef... itemCrossRefs);

  @Query("DELETE FROM ShoppingListItemCrossRef")
  void deleteAll();

  @Query("SELECT * FROM SHOPPINGLISTITEMCROSSREF")
  LiveData<List<ShoppingListItemCrossRef>> getAll();
}
