package com.blongho.householdexpenses.database;

import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.Item.ItemCategory;

public class ItemDatabase {

  public static class Factory {

    private static int anInt = 0;

    public static Item create() {
      final int id = (++anInt);
      Item item = new Item(id, "Item " + id, ItemCategory.UNDEFINED, false, (id * 2.5));
      item.setDescription("A descriptive text");
      return item;
    }
  }
}
