package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.householdexpenses.database.ShoppingListRepository;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListWithItems;
import java.util.List;

public class ShoppingListViewModel extends AndroidViewModel {

  private MutableLiveData<String> mText;
  private final ShoppingListRepository repository;

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    repository = new ShoppingListRepository(application);
  }

  public void insert(final ShoppingList... shoppingLists) {
    repository.insert(shoppingLists);
  }

  public void update(final ShoppingList... shoppingLists) {
    repository.update(shoppingLists);
  }

  public void delete(final ShoppingList... shoppingLists) {
    repository.delete(shoppingLists);
  }

  public void deleteAll() {
    repository.deleteAll();
  }

  public LiveData<List<ShoppingList>> getAll() {
    return repository.getAll();
  }

  public long count() {
    return repository.count();
  }

  public ShoppingList selectById(final long id) {
    return repository.selectById(id);
  }

  public ShoppingList selectByName(final String name) {
    return repository.selectByName(name);
  }

  public LiveData<List<ShoppingListWithItems>> getItemsInShoppingList() {
    return repository.getItemsInShoppingList();
  }

}