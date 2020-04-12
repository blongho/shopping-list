package com.blongho.householdexpenses.model;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class UserWithShoppingListAndItems {

  @Embedded
  public User user;
  @Relation(
      entity = ShoppingList.class,
      parentColumn = "uid",
      entityColumn = "userId"
  )
  public List<ShoppingListWithItems> shoppingList;
}
