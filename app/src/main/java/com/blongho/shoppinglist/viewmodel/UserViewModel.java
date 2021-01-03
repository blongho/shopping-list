package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.blongho.shoppinglist.database.local.UserRepository;
import com.blongho.shoppinglist.database.remote.RemoteAuthRepository;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

  private final UserRepository repository;
  private final LiveData<List<User>> allUsers;
  private final RemoteAuthRepository remoteAuthRepository;

  public UserViewModel(@NonNull Application application) {
    super(application);
    repository = new UserRepository(application);
    allUsers = repository.getAll();
    remoteAuthRepository = new RemoteAuthRepository(application);
  }

  public void insert(User user) {
    repository.insert(user);
  }

  public void update(User... users) {
    repository.update(users);
  }

  public void delete(User... users) {
    repository.delete(users);
  }

  public User selectUserById(int id) {
    return repository.selectById(id);
  }

  public void deleteAll() {
    repository.deleteAll();
  }

  public User selectUserByUserNameOrEmail(final String emailOrUsername) {
    return repository.getItemsWithAttribute(emailOrUsername);
  }

  public LiveData<List<User>> getAllUsers() {
    return allUsers;
  }

  public List<ShoppingList> getShoppingLists(final int userId) {
    return repository.getShoppingLists(userId);
  }

  public LiveData<User> getCurrentUser() {
    return repository.getCurrentUser();
  }

  public void setCurrentUser(final User currentUser) {
    repository.insert(currentUser);
  }
}
