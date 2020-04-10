package com.blongho.householdexpenses.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import java.util.List;

@Dao
public interface UserDao {

  @Insert
  void insert(final User... users);

  @Update
  void update(final User... users);

  @Delete
  void delete(final User... users);

  @Query("DELETE FROM users")
  void deleteAll();

  @Query("SELECT * FROM users")
  LiveData<List<User>> getAll();

  @Query("SELECT COUNT (*)  FROM users")
  long count();

  @Query("SELECT * FROM users WHERE user_id=:id")
  User selectById(final long id);

  @Query("SELECT * FROM users WHERE LOWER(username) =:usernameOrEmail OR LOWER(email)=:usernameOrEmail")
  User getUserByEmailOrEmail(final String usernameOrEmail);

  @Query("SELECT * FROM SHOPPING_LIST s WHERE s.user=:userId")
  List<ShoppingList> shoppingListByUser(final long userId);
}
