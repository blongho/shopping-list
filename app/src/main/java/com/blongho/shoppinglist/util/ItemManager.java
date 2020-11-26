package com.blongho.shoppinglist.util;

import android.view.View;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;

/**
 * The type Item manager.
 */
public class ItemManager {

  private final ItemViewModel itemViewModel;
  private final View view;


  /**
   * Instantiates a new Item manager.
   *
   * @param itemViewModel the item view model
   * @param view          the view
   */
  public ItemManager(final ItemViewModel itemViewModel, final View view) {
    this.itemViewModel = itemViewModel;
    this.view = view;
  }

  /**
   * Delete item.
   *
   * @param item the item
   */
  public void deleteItem(Item item) {
    item.setDeleted(true);
    itemViewModel.update(item);
  }

  /**
   * Mark item complete.
   *
   * @param item the item
   */
  public void markItemComplete(Item item) {
    item.setBought(true);
    itemViewModel.update(item);
   // Navigation.findNavController(view).navigate(R.id.action_navigation_shopping_list_items_self);
  }

  /**
   * Mark item un complete.
   *
   * @param item the item
   */
  public void markItemUnComplete(final Item item) {
    item.setBought(false);
    itemViewModel.update(item);
  }

  /**
   * Edit item.
   *
   * @param item the item
   */
  public void editItem(Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(view)
        .navigate(R.id.action_global_navigation_edit_item);
  }


}
