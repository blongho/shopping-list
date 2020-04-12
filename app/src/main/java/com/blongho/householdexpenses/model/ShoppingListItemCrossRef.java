package com.blongho.householdexpenses.model;

import androidx.room.Entity;
import androidx.room.Index;

@Entity(primaryKeys = {"item_id", "list_id"},
    indices = {
        @Index(value = "list_id", unique = true),
        @Index(value = "item_id", unique = true),
    })
public class ShoppingListItemCrossRef {

  public long item_id;
  public long list_id;
}
