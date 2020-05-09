package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import android.content.Context;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.database.local.ItemCategoryRepository;
import com.blongho.householdexpenses.database.local.ItemRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ItemCategory;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class ItemViewModel extends AndroidViewModel {

  private static final String TAG = "ItemViewModel";
  private final Context context;
  private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
  private ItemRepository repository;
  private MutableLiveData<Item> editableItem = new MutableLiveData<>();
  private LiveData<List<Item>> allItems;
  private final ItemCategoryRepository itemCategoryRepository;

  public ItemViewModel(Application application) {
    super(application);
    repository = new ItemRepository(application);
    context = application.getApplicationContext();
    allItems = repository.getAll();
    itemCategoryRepository = new ItemCategoryRepository(application);
  }


  public LiveData<List<Item>> getAllItems() {
    return allItems;
  }

  public void delete(final Item item) {
    repository.delete(item);
  }

  public void update(final Item item) {
    item.setUpdatedAt(new Date());
    item.setUpdated(true);
    repository.update(item);
  }

  public void deleteAll() {
    repository.deleteAllNotes();
  }

  public void insert(final Item item) {
    repository.insert(item);
    if (item.getCategory() != null) {
      itemCategoryRepository.insert(new ItemCategory(item.getCategory()));
    }
  }

  public Item getItemById(final int itemId) {
    return repository.selectById(itemId);
  }

  public Item getItemByName(final String name) {
    return repository.selectByName(name);
  }

  public long count() {
    return repository.count();
  }

  public LiveData<Item> getSelectedItem() {
    return selectedItem;
  }

  public void setSelectedItem(final Item item) {
    selectedItem.setValue(item);
  }

  public MutableLiveData<Item> getEditableItem() {
    editableItem.setValue(new Item());
    return editableItem;
  }

  public void setEditableItem(Item item) {
    this.editableItem.setValue(item);
  }

  public List<Item> getItemsFromCategory(final String category) {
    return repository.selectByCategory(category);
  }

  public List<String> getItemNamesInCategory(final String category) {
    return repository.selectItemNamesInCategory(category);
  }

  public HashMap<String, List<String>> getData() {
    HashMap<String, List<String>> listHashMap = new HashMap<String, List<String>>();
    final String[] categories = context.getResources().getStringArray(R.array.categories);
    for (final String category : categories) {
      List<String> items = getItemNamesInCategory(category);
      if (!items.isEmpty()) {
        Collections.sort(items, (o1, o2) -> o1.toLowerCase().compareTo(o2.toLowerCase()));
        listHashMap.put(category, items);
      }
    }

    return listHashMap;
  }

  long getItemId(final String itemName) {
    return repository.getItemId(itemName);
  }
}