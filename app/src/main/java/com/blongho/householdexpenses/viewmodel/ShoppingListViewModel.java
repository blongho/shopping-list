package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.database.local.ItemCategoryRepository;
import com.blongho.householdexpenses.database.local.ItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppLogger;
import java.util.HashMap;
import java.util.List;

public class ShoppingListViewModel extends AndroidViewModel {

  private static final String TAG = "ShoppingListViewModel";
  private final ShoppingListRepository repository;
  private final ItemRepository itemRepository;
  private final ShoppingListItemRepository jointRepo;
  private LiveData<List<ShoppingList>> allShoppingLists;
  private final MutableLiveData<ShoppingList> currentList = new MutableLiveData<>();
  private final ItemCategoryRepository itemCategoryRepository;
  private MutableLiveData<List<String>> itemCategories = new MutableLiveData<>();
  private final MutableLiveData<HashMap<String, List<Item>>> mutableLiveData =
      new MutableLiveData<>();

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    repository = new ShoppingListRepository(application);
    itemRepository = new ItemRepository(application);
    jointRepo = new ShoppingListItemRepository(application);
    allShoppingLists = repository.getAll();
    itemCategoryRepository = new ItemCategoryRepository(application);
    itemCategories.setValue(itemCategoryRepository.categories().getValue());
  }

  /**
   * Insert a Shopping List or many shopping lists into the database
   *
   * @param shoppingLists Shopping lists
   */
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
          + String.format(" there is no shopping list in the database with the name %s", listName));
    }
    setCurrentList(list);

  }

  public HashMap<String, List<Item>> getData(final ShoppingList currentList) {
    //final ShoppingList currentList = getCurrentShoppingList();
    HashMap<String, List<Item>> listHashMap = new HashMap<String, List<Item>>();
    if (currentList != null) {
      final List<Item> items = currentList.getItems();
      if (items.isEmpty()) {
        return new HashMap<>();
      }
      // this.currentList.setValue(currentList);
      final List<String> categories =
          Stream.of(items).map(Item::getCategory).collect(Collectors.toList());

      for (final String category : categories) {
        final List<Item> itemsInCategory =
            Stream.of(items).filter(itm -> itm.getCategory().equalsIgnoreCase(category)).collect(
                Collectors.toList());
        if (!itemsInCategory.isEmpty()) {
          listHashMap.put(category, itemsInCategory);
        }
      }
    } else {
      AppLogger.info(TAG, "getData current list is null");
    }
    return listHashMap;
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

  public LiveData<List<Item>> getItemsWithShoppingListId(final long listId) {
    return repository.itemsInCurrentList(listId);
  }

  public LiveData<List<Item>> getItemsWithShoppingListName(final String listName) {
    if (listName == null || listName.isEmpty()) {
      throw new IllegalArgumentException(getApplication().getApplicationContext().toString() +
          " cannot set current list from an empty string");
    }
    final long id = repository.getShoppingListId(listName);
    return getItemsWithShoppingListId(id);
  }
}