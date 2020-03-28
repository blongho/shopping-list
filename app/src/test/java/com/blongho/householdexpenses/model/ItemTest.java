package com.blongho.householdexpenses.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.blongho.householdexpenses.model.Item.ItemCategory;
import org.junit.Test;

public class ItemTest {

  @Test
  public void anItemIsMutable() {
    Item item = new Item();
    item.setId(2);
    assertEquals(2, item.getId());
    item.setBought(true);
    assertTrue(item.isBought());
    item.setCategory(ItemCategory.FOOD);
    assertSame(ItemCategory.FOOD.toLowerCase(), item.getCategory());
    item.setCost(20);
    assertEquals(20.0, item.getCost(), 0.0);
    item.setName("Mango");
    assertSame("Mango", item.getName());
  }
}