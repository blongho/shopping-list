package com.blongho.householdexpenses.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import java.util.List;

public class ShoppingListWithItems {

  @Embedded
  public ShoppingList shoppingList;
  @Relation(
      parentColumn = "list_id",
      entityColumn = "item_id",
      associateBy = @Junction(ShoppingListItemCrossRef.class)
  )
  public List<Item> shoppingLists;

}
