package com.blongho.shoppinglist.database.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;

import java.util.List;

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(final User... users);

    @Update(onConflict = OnConflictStrategy.IGNORE)
    void update(final User... users);

    @Delete
    void delete(final User... users);

    @Query("DELETE FROM users")
    void deleteAll();

    @Query("SELECT * FROM users")
    LiveData<List<User>> getAll();

    @Query("SELECT COUNT (*)  FROM users")
    long count();

    @Query("SELECT * FROM users WHERE id=:id")
    User selectById(final long id);

    @Query("SELECT * FROM users WHERE LOWER(username) =:usernameOrEmail OR LOWER(email)=:usernameOrEmail")
    User getUserByEmailOrEmail(final String usernameOrEmail);

    @Transaction
    @Query("SELECT * FROM shopping_list shl WHERE shl.userId =:user")
    List<ShoppingList> getShoppingList(final long user);

    @Query("SELECT id FROM users WHERE LOWER(username) =:usernameOrEmail OR LOWER(email)=:usernameOrEmail")
    long getUserId(final String usernameOrEmail);

    @Query("SELECT * FROM users ORDER BY ID DESC LIMIT 1")
    LiveData<User> currentUser();
}
