package com.blongho.householdexpenses.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListWithItems;
import java.util.List;

@Dao
public interface ShoppingListDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  void insert(final ShoppingList... ShoppingLists);

  @Update(onConflict = OnConflictStrategy.REPLACE)
  void update(final ShoppingList... ShoppingLists);

  @Delete
  void delete(final ShoppingList... ShoppingLists);

  @Query("DELETE FROM shopping_list")
  void deleteAll();

  @Query("SELECT * FROM shopping_list")
  LiveData<List<ShoppingList>> getAll();

  @Query("SELECT COUNT (*)  FROM shopping_list")
  long count();

  @Query("SELECT * FROM shopping_list WHERE list_id=:id")
  ShoppingList selectById(final long id);

  @Query("SELECT * FROM shopping_list WHERE LOWER(name) =:name")
  ShoppingList selectByName(final String name);

  @Transaction
  @Query("SELECT * FROM SHOPPING_LIST")
  LiveData<List<ShoppingListWithItems>> getItemsInShoppingList();

}
