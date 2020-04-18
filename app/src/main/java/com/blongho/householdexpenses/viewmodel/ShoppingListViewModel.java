package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.database.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.ShoppingListRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import java.util.ArrayList;
import java.util.Collections;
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
    jointRepo = new ShoppingListItemRepository(application);
    currentList.setValue(repository.getCurrentShoppingList());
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

  public void setCurrentList(final ShoppingList list) {
    currentList.setValue(list);
  }

  public HashMap<String, List<String>> getData(final String shoppingList) {
    final ShoppingList currentList = selectByName(shoppingList);
    final long id = currentList.getId();
    final List<Item> items = repository.getItemsInShoppingList(id);
    if (items.isEmpty()) {
      return new HashMap<>();
    }
    final double cost = Stream.of(items).mapToDouble(Item::getCost).sum();
    currentList.setCost(cost);
    this.currentList.postValue(currentList);

    HashMap<String, List<String>> listHashMap = new HashMap<String, List<String>>();

    final String[] categories = context.getResources().getStringArray(R.array.categories);

    List<String> itemsInCategory = new ArrayList<>();

    for (final String category : categories) {
      itemsInCategory = itemRepository.selectItemNamesInCategory(category);

      if (!itemsInCategory.isEmpty()) {
        Collections.sort(itemsInCategory, (o1, o2) -> o1.toLowerCase().compareTo(o2.toLowerCase()));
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