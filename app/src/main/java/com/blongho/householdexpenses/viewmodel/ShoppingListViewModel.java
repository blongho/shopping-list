package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.database.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.ShoppingListRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListItemCrossRef;
import java.util.List;

public class ShoppingListViewModel extends AndroidViewModel {

  private final ShoppingListRepository repository;
  private final ItemRepository itemRepository;
  private final ShoppingListItemRepository itemListReference;
  private LiveData<List<ShoppingList>> liveData;

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    repository = new ShoppingListRepository(application);
    itemRepository = new ItemRepository(application);
    itemListReference = new ShoppingListItemRepository(application);
    liveData = repository.getAll();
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

  public LiveData<List<ShoppingList>> getLiveData() {
    return liveData;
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

  public List<Item> getItemsInShoppingList(final long listId) {
    return repository.getItemsInShoppingList(listId);
  }

  public void addItem(final long listId, final Item item) {
    itemRepository.insert(item);
    itemListReference.insert(new ShoppingListItemCrossRef(listId, item.getId()));
  }
}