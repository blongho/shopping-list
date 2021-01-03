package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.BuildConfig;
import com.blongho.shoppinglist.database.local.ShoppingListRepository;
import com.blongho.shoppinglist.database.remote.RemoteShoppingListRepository;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import java.util.Date;
import java.util.List;

public class ShoppingListViewModel extends AndroidViewModel {

  private static final String TAG = "ShoppingListViewModel";
  private final ShoppingListRepository repository;
  private final MutableLiveData<ShoppingList> currentList = new MutableLiveData<>();
  private final LiveData<List<ShoppingList>> allShoppingLists;
  private final RemoteShoppingListRepository remoteShoppingListRepository;

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    repository = new ShoppingListRepository(application);
    //allShoppingLists = repository.getAll();
    remoteShoppingListRepository = new RemoteShoppingListRepository(
        application.getApplicationContext());
    allShoppingLists = remoteShoppingListRepository.getAll();
  }

  /**
   * Insert a Shopping List or many shopping lists into the database
   *
   * @param shoppingList a {@link ShoppingList}
   */
  public void insert(final ShoppingList shoppingList) {
    //repository.insert(shoppingList);
    if (!BuildConfig.isFreemium) {
      remoteShoppingListRepository.insert(shoppingList);
    }
  }

  public void update(final ShoppingList shoppingList) {
    shoppingList.setUpdated(true);
    shoppingList.setUpdatedAt(new Date());
    repository.update(shoppingList);
    if (!BuildConfig.isFreemium) {
      remoteShoppingListRepository.update(shoppingList);
    }

  }

  public void delete(final ShoppingList shoppingList) {
    repository.delete(shoppingList);
    if (!BuildConfig.isFreemium) {
      remoteShoppingListRepository.delete(shoppingList);
    }
  }

  public void deleteAll() {
    repository.deleteAll();
  }

  public LiveData<List<ShoppingList>> getAll() {
    return allShoppingLists;
  }

  public LiveData<Long> count() {
    return repository.count();
  }

  public ShoppingList selectById(final long id) {
    return repository.selectById(id);
  }

  public ShoppingList selectByName(final String name) {
    return repository.selectByName(name);
  }

  public LiveData<List<Item>> getItemsInShoppingList(final long listId) {
    return repository.itemsInCurrentList(listId);
  }

  public LiveData<ShoppingList> getCurrentList() {
    return currentList;
  }

  public void setCurrentList(@Nullable final ShoppingList list) {
    if (list != null) {
      currentList.setValue(list);
      if (!BuildConfig.isFreemium) {
        remoteShoppingListRepository.setCurrent(list);
      }
    }
  }

  public void setCurrentListFromName(@Nullable final String listName) {
    if (listName == null || listName.isEmpty()) {
      throw new IllegalArgumentException(getApplication().getApplicationContext().toString() +
          " cannot set current list from an empty string");
    }

    final ShoppingList list = repository.selectByName(listName.toLowerCase());
    if (list == null) {
      throw new IllegalStateException(getApplication().getApplicationContext().toString()
          + String
          .format(" there is no shopping list in the database with the name %s", listName));
    }
    setCurrentList(list);

  }

  /**
   * Get the Shopping lists owned by a user
   *
   * @param userId the user id of the user
   * @return an ArrayList of shopping lists or an empty ArrayList
   */
  public List<ShoppingList> getShoppingListsByUserId(final long userId) {
    return repository.getShoppingListsByUserId(userId);
  }

  public LiveData<List<Item>> getItemsWithShoppingListName(final String listName) {
    if (listName == null || listName.isEmpty()) {
      throw new IllegalArgumentException(getApplication().getApplicationContext().toString() +
          " cannot set current list from an empty string");
    }
    final long id = repository.getShoppingListId(listName);
    return getItemsWithShoppingListId(id);
  }

  public LiveData<List<Item>> getItemsWithShoppingListId(final long listId) {
    return repository.itemsInCurrentList(listId);
  }

  public void setDatabaseListener(final RemoteDatabaseListener<ShoppingList> listener) {
    if (!BuildConfig.isFreemium) {
      remoteShoppingListRepository.setListener(listener);
    }
  }

  public LiveData<List<ShoppingList>> getListsByUser(final String username) {
    return remoteShoppingListRepository.getShoppingListByUser(username);
  }
}