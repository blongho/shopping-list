package com.blongho.householdexpenses;

import static org.junit.Assert.assertEquals;

import com.blongho.householdexpenses.model.ShoppingList;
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

}