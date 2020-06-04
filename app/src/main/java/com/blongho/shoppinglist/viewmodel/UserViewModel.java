package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.database.local.UserRepository;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

  private final UserRepository repository;
  private final MutableLiveData<User> currentUser = new MutableLiveData<>();
  private final LiveData<User> user;
  private final LiveData<List<User>> allUsers;

  public UserViewModel(@NonNull Application application) {
    super(application);
    repository = new UserRepository(application);
    allUsers = repository.getAll();
    user = repository.getCurrentUser();
    currentUser.setValue(user.getValue());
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
    return user;
  }

  public void setCurrentUser(final User currentUser) {
    this.currentUser.setValue(currentUser);
  }
}
