package com.blongho.shoppinglist.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.blongho.shoppinglist.model.Item;

import java.util.List;

@Dao
interface ItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final Item... items);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final Item... items);

    @Delete
    void delete(final Item... items);

    @Query("DELETE FROM items")
    void deleteAll();

    @Transaction
    @Query("SELECT * FROM items WHERE id=:itemId")
    Item selectById(final long itemId);

    @Transaction
    @Query("SELECT * FROM items WHERE name=:itemName")
    Item selectByName(final String itemName);

    @Transaction
    @Query("SELECT * FROM items WHERE bought=0 ORDER BY id DESC, updatedAt DESC, cost ASC")
    LiveData<List<Item>> getAllNotBought();

    @Transaction
    @Query("SELECT * FROM items ORDER BY id DESC, updatedAt DESC, cost ASC")
    LiveData<List<Item>> getAll();

    @Transaction
    @Query("SELECT * FROM ITEMS WHERE bought = 0 AND LOWER(category)=:category ORDER BY id DESC, name DESC")
    List<Item> getItemsFromCategory(final String category);

    @Query("SELECT COUNT(*) FROM items")
    long count();

    @Transaction
    @Query("SELECT name FROM items WHERE bought = 0 AND  LOWER(category)=:category")
    List<String> getItemNamesInCategory(final String category);

    @Query("SELECT id FROM ITEMS WHERE LOWER(name)=:itemName")
    long getItemId(final String itemName);
}
