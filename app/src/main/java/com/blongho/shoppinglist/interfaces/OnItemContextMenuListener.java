package com.blongho.shoppinglist.interfaces;

import android.view.MenuItem;
import com.blongho.shoppinglist.model.Item;

public interface OnItemContextMenuListener {
  void onItemClick(final Item item, final MenuItem menuItem);
}
