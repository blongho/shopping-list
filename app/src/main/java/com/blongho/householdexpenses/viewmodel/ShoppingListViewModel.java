package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import android.content.Context;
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
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import java.util.HashMap;
import java.util.List;

public class ShoppingListViewModel extends AndroidViewModel {

  private static final String TAG = "ShoppingListViewModel";
  private final ShoppingListRepository repository;
  private final ItemRepository itemRepository;
  private final ShoppingListItemRepository jointRepo;
  private final Context context;
  private LiveData<List<ShoppingList>> allShoppingLists;
  private MutableLiveData<ShoppingList> currentList = new MutableLiveData<>();
  private final ItemCategoryRepository itemCategoryRepository;
  private MutableLiveData<List<String>> itemCategories = new MutableLiveData<>();
  private final MutableLiveData<HashMap<String, List<Item>>> mutableLiveData =
      new MutableLiveData<>();

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    context = application.getApplicationContext();
    repository = new ShoppingListRepository(application);
    allShoppingLists = repository.getAll();
    itemRepository = new ItemRepository(application);
    currentList.postValue(repository.getCurrentShoppingList().getValue());
    jointRepo = new ShoppingListItemRepository(application);
    itemCategoryRepository = new ItemCategoryRepository(application);
    itemCategories.setValue(itemCategoryRepository.categories().getValue());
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

  public LiveData<List<ShoppingList>> getAllShoppingLists() {
    return allShoppingLists;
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

  public LiveData<ShoppingList> getCurrentList() {
    return currentList;
  }

  public void setCurrentList(@Nullable final ShoppingList list) {
    if (list != null) {
      /*AppLogger
          .info(TAG, "Printable list " + list.printable(getApplication().getApplicationContext())
          );*/
      repository.resetCurrentList();
      list.setCurrent(true);
      list.setItems(repository.getItemsInShoppingList(list.getId()));
      repository.update(list);
      currentList.setValue(list);
    }
  }

  public void setCurrentListFromName(@Nullable final String listName) {
    if (listName != null) {
      final ShoppingList list = repository.selectByName(listName.toLowerCase());
      setCurrentList(list);
    }
  }

  public LiveData<HashMap<String, List<Item>>> getData(final ShoppingList currentList) {
    //final ShoppingList currentList = getCurrentShoppingList();
    HashMap<String, List<Item>> listHashMap = new HashMap<String, List<Item>>();
    if (currentList != null) {
      final List<Item> items = currentList.getItems();
      if (items.isEmpty()) {
        return new MutableLiveData<>();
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
    mutableLiveData.setValue(listHashMap);
    return mutableLiveData;
  }

  /**
   * Get the Shopping lists owned by a user
   *
   * @param userId the user id of the user
   * @return an ArrayList of shopping lists or an empty ArrayList
   */
  public List<ShoppingList> getShoppingListsByUserId(final long userId) {
    return repository.getUserShoppingLists(userId);
  }

  public LiveData<List<Item>> getItemsWithShoppingListId(final long listId) {
    return repository.itemsInCurrentList(listId);
  }

  public LiveData<List<Item>> getItemsWithShoppingListName(final String listName) {
    final long id = repository.getShoppingListId(listName);
    return getItemsWithShoppingListId(id);
  }
}