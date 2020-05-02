package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.database.local.ItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import java.util.ArrayList;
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

  public ShoppingListViewModel(@NonNull final Application application) {
    super(application);
    context = application.getApplicationContext();
    repository = new ShoppingListRepository(application);
    allShoppingLists = repository.getAll();
    itemRepository = new ItemRepository(application);
    final ShoppingList current = repository.getCurrentShoppingList();
    jointRepo = new ShoppingListItemRepository(application);
    setCurrentList(current);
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
      final List<Item> items = repository.getItemsInShoppingList(list.getId());
      final double cost = Stream.of(items)
          .filterNot(Item::isBought)
          .mapToDouble(Item::getCost).sum();
      list.setCost(cost);
      list.setCurrent(true);
      list.setItemCount(items.size());
      currentList.setValue(list);
    } else {
      currentList.setValue(null);
    }

  }

  public void setCurrentListFromName(@Nullable final String listName) {
    if (listName != null) {
      final ShoppingList list = repository.selectByName(listName.toLowerCase());
      setCurrentList(list);
    }
  }

  public HashMap<String, List<Item>> getData(final String shoppingList) {
    final ShoppingList currentList = selectByName(shoppingList.toLowerCase());
    final long id = currentList.getId();
    final List<Item> items = repository.getItemsInShoppingList(id);
    for (final Item item : items) {
      AppLogger.info(TAG, "getData: " + item);
    }
    if (items.isEmpty()) {
      return new HashMap<>();
    }
    final double cost = Stream.of(items).mapToDouble(Item::getCost).sum();
    currentList.setCost(cost);
    currentList.setItemCount(items.size());
    this.currentList.setValue(currentList);

    HashMap<String, List<Item>> listHashMap = new HashMap<String, List<Item>>();

    final String[] categories = context.getResources().getStringArray(R.array.categories);

    List<Item> itemsInCategory = new ArrayList<>();

    for (final String category : categories) {
      itemsInCategory = itemRepository.selectByCategory(category);
      if (!itemsInCategory.isEmpty()) {
        listHashMap.put(category, itemsInCategory);
      }
    }

    return listHashMap;
  }

  public ShoppingList getCurrentShoppingList() {
    return repository.getCurrentShoppingList();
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
}