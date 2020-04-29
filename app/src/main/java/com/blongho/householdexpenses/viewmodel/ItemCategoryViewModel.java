package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.database.local.ItemCategoryRepository;
import com.blongho.householdexpenses.model.ItemCategory;
import java.util.List;
import java.util.concurrent.Executors;

public class ItemCategoryViewModel extends AndroidViewModel {

  private ItemCategoryRepository repository;
  private LiveData<List<ItemCategory>> allCategories;
  private final MutableLiveData<ItemCategory> category = new MutableLiveData<>();
  private List<String> categoryNames;

  public ItemCategoryViewModel(Application application) {
    super(application);
    repository = new ItemCategoryRepository(application);
    allCategories = repository.getAll();
    Executors.newCachedThreadPool().submit(
        () -> categoryNames = Stream.of(allCategories.getValue()).map(ItemCategory::getName)
            .toList());
  }

  public LiveData<List<ItemCategory>> getAllCategories() {
    return allCategories;
  }

  public void setItemCategory(final String itemCategory) {
    final ItemCategory cat = repository.selectByName(itemCategory);
    category.setValue(cat);
  }

  public void setItemCategory(final ItemCategory itemCategory) {
    category.setValue(itemCategory);
  }

  public ItemCategory selectById(final int id) {
    return repository.selectById(id);
  }

  public ItemCategory selectByName(final String name) {
    return repository.selectByName(name);
  }

  public long count() {
    return repository.count();
  }

  public void delete(final ItemCategory category) {
    repository.delete(category);
  }

  public void deleteAl() {
    repository.deleteAll();
  }

  public void update(final ItemCategory... category) {
    repository.update(category);
  }

  public List<String> getCategoryNames() {
    return categoryNames;
  }
}