package com.blongho.householdexpenses.model;

import androidx.databinding.BaseObservable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Stores a category and item name. This will serve as an auto-complete list that will grow as the
 * application is used by the users. This is a stand-alone object. It will save each item name and
 * category into the database.
 */
@Entity(
    tableName = "item_category",
    indices = {
        @Index(value = "id", unique = true),
        @Index(value = "name", unique = true),
        @Index(value = "item")
    }
)

public class ItemCategory extends BaseObservable {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private String name;
  private String item;

  @Ignore
  public ItemCategory(final String name, final String item) {
    this.name = name;
    this.item = item;
  }

  @Ignore
  public ItemCategory(final String name) {
    this(name, "");
  }

  public ItemCategory() {
  }

  public long getId() {
    return id;
  }

  public void setId(final long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getItem() {
    return item;
  }

  public void setItem(final String item) {
    this.item = item;
  }

  @Override
  public String toString() {
    final StringBuffer sb = new StringBuffer("ItemCategory{");
    sb.append("id=").append(id);
    sb.append(", name='").append(name).append('\'');
    sb.append(", item='").append(item).append('\'');
    sb.append('}');
    return sb.toString();
  }
}
