package com.blongho.shoppinglist.interfaces;

import com.blongho.shoppinglist.model.Item;

public interface ItemClickListener {

  void onItemClicked(final Item item);

  void onCheckBoxClicked(final Item item);
}
