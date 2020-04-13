package com.blongho.householdexpenses.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ShoppingListWithItems;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.model.UserWithShoppingListAndItems;
import java.util.List;

@Dao
public interface UserDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  void insert(final User... users);

  @Update(onConflict = OnConflictStrategy.REPLACE)
  void update(final User... users);

  @Delete
  void delete(final User... users);

  @Query("DELETE FROM users")
  void deleteAll();

  @Query("SELECT * FROM users")
  LiveData<List<User>> getAll();

  @Query("SELECT COUNT (*)  FROM users")
  long count();

  @Query("SELECT * FROM users WHERE uid=:id")
  User selectById(final long id);

  @Query("SELECT * FROM users WHERE LOWER(username) =:usernameOrEmail OR LOWER(email)=:usernameOrEmail")
  User getUserByEmailOrEmail(final String usernameOrEmail);

  @Transaction
  @Query("SELECT * FROM users")
  List<UserWithShoppingListAndItems> getUserWithShoppingListAndItems();

}
