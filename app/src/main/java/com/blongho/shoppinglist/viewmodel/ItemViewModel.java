package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.database.local.ItemRepository;
import com.blongho.shoppinglist.database.remote.RemoteItemRepository;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.List;

public class ItemViewModel extends AndroidViewModel implements RemoteDatabaseListener<Item> {

  private static final String TAG = "ItemViewModel";
  private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
  private final ItemRepository repository;
  private final MutableLiveData<Item> editableItem = new MutableLiveData<>();
  private final LiveData<List<Item>> allItems;
  private final RemoteItemRepository remoteItemRepository;

  public ItemViewModel(Application application) {
    super(application);
    remoteItemRepository = new RemoteItemRepository(application);
    remoteItemRepository.setListener(this);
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

  public void update(final Item... items) {
    for (final Item item : items) {
      item.setUpdatedAt(new Date());
    }
    repository.update(items);
    remoteItemRepository.update(items[0]);
  }

  public void deleteAll() {
    repository.deleteAllItems();
  }

  public void insert(final Item... item) {
    repository.insert(item);
    remoteItemRepository.insert(item[0]);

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

  /**
   * On success.
   *
   * @param item the t
   */
  @Override
  public void onSuccess(@Nullable final Item item) {
    Toasty.success(getApplication(), item.getName() + " added successfully").show();
  }

  /**
   * On failure.
   *
   * @param error the error
   */
  @Override
  public void onFailure(final String error) {
    Toasty.error(getApplication(), error).show();
  }

  /**
   * On completion.
   */
  @Override
  public void onCompletion() {
    Toasty.info(getApplication(), "Operation Completed").show();
  }
}