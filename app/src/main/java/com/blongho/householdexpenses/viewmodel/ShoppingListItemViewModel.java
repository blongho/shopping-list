package com.blongho.householdexpenses.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.database.ShoppingListItemRepository;
import com.blongho.householdexpenses.model.ShoppingListItemCrossRef;
import java.util.List;

public class ShoppingListItemViewModel extends AndroidViewModel {

  private final ShoppingListItemRepository repository;

  public ShoppingListItemViewModel(@NonNull final Application application) {
    super(application);
    repository = new ShoppingListItemRepository(application);
  }

  public void insert(final ShoppingListItemCrossRef... itemCrossRefs) {
    repository.insert(itemCrossRefs);
  }

  public void update(final ShoppingListItemCrossRef... itemCrossRefs) {
    repository.update(itemCrossRefs);
  }

  public void delete(final ShoppingListItemCrossRef... itemCrossRefs) {
    repository.delete(itemCrossRefs);
  }

  public void deleteAll() {
    repository.deleteAll();
  }

  LiveData<List<ShoppingListItemCrossRef>> getAll() {
    return repository.getAll();
  }
}