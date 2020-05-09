package com.blongho.householdexpenses.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import java.util.HashMap;
import java.util.List;

@Dao
interface ShoppingListDao {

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

  @Query("SELECT * FROM shopping_list WHERE id=:id")
  ShoppingList selectById(final long id);

  @Query("SELECT * FROM shopping_list WHERE LOWER(name) =:name")
  ShoppingList selectByName(final String name);

  @Transaction
  @Query("SELECT * FROM items item " +
      "WHERE item.id " +
      "IN (SELECT li.itemId FROM shopping_list_item li " +
      "WHERE li.listId=:shoppingList)")
  List<Item> getItemsInShoppingList(final long shoppingList);

  @Transaction
  @Query("SELECT * FROM items item " +
      "WHERE item.id " +
      "IN (SELECT li.itemId FROM shopping_list_item li " +
      "WHERE li.listId=:listId)")
  LiveData<List<Item>> itemsInCurrentList(final long listId);

  @Query("SELECT id FROM shopping_list WHERE LOWER(name)=:shoppingListName")
  long getShoppingListId(final String shoppingListName);

  @Query("SELECT * FROM shopping_list WHERE isCurrent = 1")
  LiveData<ShoppingList> currentShoppingList();

  @Query("SELECT * FROM shopping_list WHERE userId =:userId")
  List<ShoppingList> getUserShoppingLists(final long userId);

  @Transaction
  @Query("UPDATE shopping_list SET isCurrent=0")
  void resetPreviousCurrent();
}
