package com.blongho.householdexpenses.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/*
Cross-reference table between ShoppingList and items
 */
@Entity(
    tableName = "shopping_list_items",
    foreignKeys = {
        @ForeignKey(
            entity = Item.class,
            parentColumns = "item_id",
            childColumns = "item"
        ),
        @ForeignKey(
            entity = ShoppingList.class,
            parentColumns = "shopping_list_id",
            childColumns = "list_id"
        )
    },
    indices = {
        @Index(value = {"id"}, unique = true),
        @Index(value = {"item"}),
        @Index(value = {"list_id"})
    })
public class ShoppingListItem {
@PrimaryKey(autoGenerate = true)
  private long id;
  private long list_id;
  private long item;
  public ShoppingListItem(){}
@Ignore
  public ShoppingListItem(final long listId, final long itemId) {
    this.list_id = listId;
    this.item = itemId;
  }

  public long getList_id() {
    return list_id;
  }

  public void setList_id(final long list_id) {
    this.list_id = list_id;
  }

  public long getItemId() {
    return item;
  }

  public void setItemId(final long itemId) {
    this.item = itemId;
  }


  public long getItem() {
    return item;
  }

  public void setItem(final long item) {
    this.item = item;
  }
  public long getId() {
    return id;
  }

  public void setId(final long id) {
    this.id = id;
  }

}
