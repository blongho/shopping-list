package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.database.UserRepository;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

  private final UserRepository repository;
  private LiveData<List<User>> liveData;

  public UserViewModel(@NonNull Application application) {
    super(application);
    repository = new UserRepository(application);
    liveData = repository.getAll();
  }

  public void insert(User... users) {
    repository.insert(users);
  }

  public void update(User... users) {
    repository.update(users);
  }

  public void delete(User... users) {
    repository.delete(users);
  }

  public User selectUserById(int id) {
    return repository.selectItemById(id);
  }

  public void deleteAll() {
    repository.deleteAll();
  }

  public User selectUserByUserNameOrEmail(final String emailOrUsername) {
    return repository.getItemsWithAttribute(emailOrUsername);
  }

  public LiveData<List<User>> getLiveData() {
    return liveData;
  }

  public List<ShoppingList> getShoppingLists(final int userId) {
    return repository.getShoppingLists(userId);
  }
}
