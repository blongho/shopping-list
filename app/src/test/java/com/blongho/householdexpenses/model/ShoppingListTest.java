package com.blongho.householdexpenses.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.annimon.stream.Collector;
import com.annimon.stream.Collectors;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ShoppingListTest {

  private ShoppingList shoppingList;

  @Before
  public void setUp() {
    shoppingList = new ShoppingList();
  }

  @Test
  public void anUnNamedShoppingListIsCalled_unnamed() {
    assertEquals(shoppingList.getName(), "unnamed");
  }

  @Test
  public void anUnIdentifiedShoppingListListIsOwnedByAnonymous() {
    assertEquals(shoppingList.getOwner(), "anonymous");
  }
   @Test
  public void aShoppingListWithItemsNotBoughtIsInComplete(){
    assertFalse(shoppingList.isComplete());
    shoppingList.addItem(new Item(2,"item", "category",true, 45));
    assertTrue(shoppingList.isComplete());
   }
}