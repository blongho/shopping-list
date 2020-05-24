package com.blongho.shoppinglist.util;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import androidx.navigation.Navigation;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import java.util.List;

public class ShoppingListManager {

  private final Context context;
  private final ShoppingListViewModel listViewModel;
  private final View view;
  private ItemViewModel itemViewModel;
  private static final String TAG = "ShoppingListManager";

  public ShoppingListManager(
      final ShoppingListViewModel listViewModel, final View view) {
    this.listViewModel = listViewModel;
    this.view = view;
    this.context = view.getContext().getApplicationContext();
  }

  public void setItemViewModel(final ItemViewModel itemViewModel) {
    this.itemViewModel = itemViewModel;
  }

  public void renameList(ShoppingList shoppingList) {
    final Bundle edit_bundle = new Bundle();
    edit_bundle.putString("command", "edit");
    edit_bundle.putString("list", shoppingList.getName());
    listViewModel.setCurrentList(shoppingList);
    Navigation.findNavController(view)
        .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
    AppLogger.info(TAG, "Editing " + shoppingList.getName());
  }



  public void deleteAllItemsInList(ShoppingList shoppingList) {
    List<Item> items = shoppingList.getItems();
    Stream.of(items).forEach(
        item -> {
          item.setDeleted(true);
          itemViewModel.update(item);
        }
    );
  }

  public void markAllItemsInListAsComplete(ShoppingList shoppingList) {
    List<Item> items = shoppingList.getItems();
    Stream.of(items).forEach(
        item -> {
          item.setBought(true);
          itemViewModel.update(item);
        }
    );
  }

  public void deleteList(ShoppingList shoppingList) {
    shoppingList.setDeleted(true);
    listViewModel.update(shoppingList);
    AppLogger.info(TAG, shoppingList.getName() + " deleted ");
  }
}
