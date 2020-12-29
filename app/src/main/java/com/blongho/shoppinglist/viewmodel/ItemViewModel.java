package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.BuildConfig;
import com.blongho.shoppinglist.database.local.ItemRepository;
import com.blongho.shoppinglist.database.remote.RemoteItemRepository;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import java.util.Date;
import java.util.List;

public class ItemViewModel extends AndroidViewModel {

  private static final String TAG = "ItemViewModel";
  private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
  private final ItemRepository repository;
  private final MutableLiveData<Item> editableItem = new MutableLiveData<>();
  private final LiveData<List<Item>> allItems;
  private final RemoteItemRepository remoteItemRepository;

  public ItemViewModel(Application application) {
    super(application);
    remoteItemRepository = new RemoteItemRepository(application);
    repository = new ItemRepository(application);
    allItems = repository.getAll();
  }


  public LiveData<List<Item>> getAllItems() {
    return allItems;
  }

  public void delete(final Item item) {
    item.setDeleted(true);
    repository.delete(item);
  }

  public void update(final Item item) {

    item.setUpdatedAt(new Date());
    repository.update(item);
    if (!BuildConfig.isFreemium) {
      remoteItemRepository.update(item);
    }
  }

  public void deleteAll() {
    repository.deleteAllItems();
  }

  public void insert(final Item item) {
    repository.insert(item);
    if (!BuildConfig.isFreemium) {
      remoteItemRepository.insert(item);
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

  long getItemId(final String itemName) {
    return repository.getItemId(itemName);
  }


  public void setDatabaseListener(final RemoteDatabaseListener<Item> listener) {
    remoteItemRepository.setListener(listener);
  }

  public LiveData<List<Item>> getItemsInShoppingList(final String shoppingListName) {
    return remoteItemRepository.getItemsInList(shoppingListName);
  }
}