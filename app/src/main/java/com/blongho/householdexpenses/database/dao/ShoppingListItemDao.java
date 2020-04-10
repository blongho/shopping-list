package com.blongho.householdexpenses.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ShoppingListItem;
import java.util.List;

@Dao
public interface ShoppingListItemDao {

  @Insert
  void insert(ShoppingListItem... listItems);

  @Update
  void update(ShoppingListItem... listItems);

  @Delete
  void delete(ShoppingListItem... listItems);

  @Query("DELETE FROM SHOPPING_LIST_ITEMS")
  void deleteAll();

  @Query("SELECT * FROM SHOPPING_LIST_ITEMS")
  LiveData<List<ShoppingListItem>> getAll();


}
