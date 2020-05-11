package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.householdexpenses.database.local.UserRepository;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

  private final UserRepository repository;
  private LiveData<User> user ;
  private LiveData<List<User>> allUsers;
  private final MutableLiveData<User> currentUser = new MutableLiveData<>();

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
