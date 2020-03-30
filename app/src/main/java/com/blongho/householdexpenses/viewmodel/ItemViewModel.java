package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.model.Item;
import java.util.List;

public class ItemViewModel extends AndroidViewModel {

  private ItemRepository repository;
  private LiveData<List<Item>> liveData;

  public ItemViewModel(Application application) {
    super(application);
    repository = new ItemRepository(application);
    liveData = getAll();
  }

  public LiveData<List<Item>> getLiveData() {
    return liveData;
  }

  public void delete(final Item item) {
    repository.delete(item);
  }

  public void update(final Item item) {
    repository.update(item);
  }

  public void deleteAll() {
    repository.deleteAllNotes();
  }

  public void insert(final Item item) {
    repository.insert(item);
  }

  public LiveData<List<Item>> getAll() {
    return repository.getAll();
  }

  public Item getItemById(final int itemId) {
    return repository.selectById(itemId);
  }

  public Item getItemByName(final String name) {
    return repository.selectByName(name);
  }
}