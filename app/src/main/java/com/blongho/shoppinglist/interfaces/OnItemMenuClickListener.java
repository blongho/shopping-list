package com.blongho.shoppinglist.interfaces;

import android.view.MenuItem;
import com.blongho.shoppinglist.model.Item;

public interface OnItemMenuClickListener {

  /**
   * Implement logic when a menu is clicked
   *
   * @param item     the item that this action should affect
   * @param menuItem the menu item selected
   */
  void OnItemMenuClicked(final Item item, final MenuItem menuItem);
}
