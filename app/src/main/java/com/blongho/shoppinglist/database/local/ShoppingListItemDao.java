package com.blongho.shoppinglist.database.local;

import static androidx.room.OnConflictStrategy.REPLACE;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.blongho.shoppinglist.model.ShoppingListItemJointTable;

import java.util.List;

@Dao
interface ShoppingListItemDao {

    @Insert(onConflict = REPLACE)
    void insert(ShoppingListItemJointTable... itemCrossRef);

    @Update(onConflict = REPLACE)
    void update(ShoppingListItemJointTable... itemCrossRef);

    @Delete
    void delete(ShoppingListItemJointTable... itemCrossRefs);

    @Query("DELETE FROM shopping_list_item")
    void deleteAll();

    @Query("SELECT * FROM shopping_list_item")
    LiveData<List<ShoppingListItemJointTable>> getAll();
}
