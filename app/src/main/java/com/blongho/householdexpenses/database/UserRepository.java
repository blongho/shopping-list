package com.blongho.householdexpenses.database;

import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.User;
import java.util.List;

public class UserRepository implements DbOperations<User> {

  @Override
  public void insert(final User... users) {

  }

  @Override
  public void update(final User... users) {

  }

  @Override
  public void delete(final User... users) {

  }

  @Override
  public User selectItemById(final int id) {
    return null;
  }

  @Override
  public void deleteAll() {

  }

  @Override
  public LiveData<List<User>> getItemsWithAttribute(final String attribute) {
    return null;
  }

  @Override
  public LiveData<List<User>> getAll() {
    return null;
  }


}
