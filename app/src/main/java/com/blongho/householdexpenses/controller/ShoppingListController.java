package com.blongho.householdexpenses.controller;

import androidx.lifecycle.LiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import java.util.List;

public class ShoppingListController {

  private final ShoppingListViewModel listViewModel;

  public ShoppingListController(final ShoppingListViewModel listViewModel) {
    this.listViewModel = listViewModel;
  }

  public boolean isValid(final String shoppingListName) {
    final ShoppingList list = listViewModel.selectByName(shoppingListName.toLowerCase());
    return list == null;
  }


  public boolean isValid(final ShoppingList list) {
    return listViewModel.selectByName(list.getName().toLowerCase()) == null;
  }

  public boolean isDuplicateItem(final String itemName, final long listId) {
    LiveData<List<Item>> itemsInList = listViewModel.getItemsInShoppingList(listId);
    boolean duplicate = false;
    if (itemsInList != null) {
      final List<Item> itemList = itemsInList.getValue();
      if (itemList != null) {
        duplicate = Stream.of(itemList)
            .anyMatch(item -> item.getName().trim().equalsIgnoreCase(itemName.trim()));
      }
    }
    return duplicate;
  }
}
