package com.blongho.householdexpenses.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import java.util.List;

@Dao
public interface ShoppingListDao {

  @Insert
  void insert(final ShoppingList... ShoppingLists);

  @Update
  void update(final ShoppingList... ShoppingLists);

  @Delete
  void delete(final ShoppingList... ShoppingLists);

  @Query("DELETE FROM shopping_list")
  void deleteAll();

  @Query("SELECT * FROM shopping_list")
  LiveData<List<ShoppingList>> getAll();

  @Query("SELECT COUNT (*)  FROM shopping_list")
  long count();

  @Query("SELECT * FROM shopping_list WHERE shopping_list_id=:id")
  ShoppingList selectById(final long id);

  @Query("SELECT * FROM shopping_list WHERE LOWER(name) =:name")
  ShoppingList selectByName(final String name);

  @Query("SELECT * FROM items it "
      + "WHERE it.item_id "
      + "IN (SELECT s.item FROM shopping_list_items s "
      + "WHERE s.list_id=:listId)")
  List<Item> getItemsInList(final long listId);

}
