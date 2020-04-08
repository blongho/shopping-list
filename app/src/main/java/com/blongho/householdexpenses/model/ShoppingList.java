package com.blongho.householdexpenses.model;

import com.annimon.stream.Stream;
import java.util.List;

/**
 * A shopping list is made by a user, it has a name and contains items
 */
public class ShoppingList {

  private final String name;
  private int id;
  private String owner; // A username
  private List<ShoppingListCategory> listCategories;


  public ShoppingList(final String name) {
    this.name = name;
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


  public void addItem(final Item... item) {

  }

  public double getCost() {
    return Stream.of(listCategories).mapToDouble(ShoppingListCategory::getCategoryCost).sum();
  }


  public boolean isComplete() {
    return Stream.of(listCategories).allMatch(ShoppingListCategory::isAllBought);
  }

  public int getId() {
    return id;
  }

  public void setId(final int id) {
    this.id = id;
  }

  public void setListCategories(
      final List<ShoppingListCategory> listCategories) {
    this.listCategories = listCategories;
  }

  public static class ShoppingListCategory {

    private String categoryName;
    private List<Item> itemList;
    private double categoryCost;

    public ShoppingListCategory(final String categoryName,
        final List<Item> itemList) {
      this.categoryName = categoryName;
      this.itemList = itemList;
    }

    public String getCategoryName() {
      return categoryName;
    }

    public void setCategoryName(final String categoryName) {
      this.categoryName = categoryName;
    }

    public List<Item> getItemList() {
      return itemList;
    }

    public void setItemList(final List<Item> itemList) {
      this.itemList = itemList;
    }


    public double getCategoryCost() {
      categoryCost = Stream.of(itemList).mapToDouble(Item::getCost).sum();
      return categoryCost;
    }

    public void setCategoryCost(final double categoryCost) {
      this.categoryCost = categoryCost;
    }

    public boolean isAllBought() {
      return Stream.of(itemList).allMatch(Item::isBought);
    }
  }
}
