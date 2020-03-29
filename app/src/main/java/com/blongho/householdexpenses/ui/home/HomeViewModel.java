package com.blongho.householdexpenses.ui.home;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.blongho.householdexpenses.database.ItemDatabase;
import com.blongho.householdexpenses.model.Item;
import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends ViewModel {

  private MutableLiveData<List<Item>> liveData;

  public HomeViewModel() {
    liveData = new MutableLiveData<>();
    createItems(10);
  }

  private void createItems(final int number) {
    List<Item> items = new ArrayList<>();
    for (int i = 0; i < number; i++) {
      items.add(ItemDatabase.Factory.create());
    }
    liveData.setValue(items);
  }

  public MutableLiveData<List<Item>> getLiveData() {
    return liveData;
  }
  void delete(final Item item){
    liveData.getValue().remove(item);
  }
}