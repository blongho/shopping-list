package com.blongho.shoppinglist.interfaces;

import com.blongho.shoppinglist.model.Item;

/**
 * Defines the interface  when an {@link Item} is clicked.
 */
public interface ItemClickListener {

  /**
   * An item is clicked
   *
   * @param item the {@link Item} with the click action
   */
  void onItemClicked(final Item item);

  /**
   * The checkbox has been clicked
   *
   * @param item the {@link Item} to take action
   */
  void onCheckBoxClicked(final Item item);
}
