package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.model.Item;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class ItemViewModel extends AndroidViewModel {

  private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
  private ItemRepository repository;
  private MutableLiveData<Item> editableItem = new MutableLiveData<>();
  private LiveData<List<Item>> liveData;

  public ItemViewModel(Application application) {
    super(application);
    repository = new ItemRepository(application);
    liveData = repository.getAll();
  }


  public LiveData<List<Item>> getLiveData() {
    return liveData;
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

  public HashMap<String, List<String>> getData() {
    HashMap<String, List<String>> expandableListDetail = new HashMap<String, List<String>>();
    List<Item> food = repository.selectByCategory("food");
    List<Item> pets = repository.selectByCategory("pet");
    List<Item> education = repository.selectByCategory("education");
    if (!food.isEmpty()) {
      expandableListDetail.put("Food", Stream.of(food).map(Item::getName).toList());

    }
    if (!pets.isEmpty()) {
      expandableListDetail.put("Pet", Stream.of(pets).map(Item::getName).toList());
    }
    if (!education.isEmpty()) {
      expandableListDetail.put("education", Stream.of(education).map(Item::getName).toList());
    }
    return expandableListDetail;
  }
}