package com.blongho.householdexpenses.model;

import com.annimon.stream.Stream;
import java.util.ArrayList;
import java.util.List;

/**
 * A shopping list is made by a user, it has a name and contains items
 */
public class ShoppingList {

  private final String name;
  private int id;
  private String owner; // A username
  private List<Item> items;

  public ShoppingList(final String name, final List<Item> items) {
    this.name = name;
    this.items = items;
  }

  public ShoppingList(final String name) {
    this(name, new ArrayList<>());
    owner = "anonymous";
  }

  public ShoppingList() {
    this("unnamed");
  }

  public String getName() {
    return name;
  }

  public String getOwner() {
    return owner;
  }

  public void setOwner(final String owner) {
    this.owner = owner;
  }

  public List<Item> getItems() {
    return (items == null ? new ArrayList<>() : items);
  }

  public void setItems(final List<Item> items) {
    this.items = (items == null ? new ArrayList<>() : items);
  }

  public void addItem(final Item... item) {
    items.addAll(Stream.of(item).toList());
  }

  public double getCost() {
    double cost = 0.0;
    for (final Item item : items) {
      cost += item.getCost();
    }
    return cost;
  }


  public boolean isComplete() {
    if (items.size() == 0) {
      return false;
    }
    for (final Item item : items) {
      if (!item.isBought()) {
        return false;
      }
    }
    return true;
  }

  public int getId() {
    return id;
  }

  public void setId(final int id) {
    this.id = id;
  }
}
