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
    }
)

public class ItemCategory extends BaseObservable {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private String name;
  private String description;

  @Ignore
  public ItemCategory(final String name, final String description) {
    this.name = name;
    this.description = description;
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

  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  @Override
  public String toString() {
    final StringBuffer sb = new StringBuffer("ItemCategory{");
    sb.append("id=").append(id);
    sb.append(", name='").append(name).append('\'');
    sb.append(", description='").append(description).append('\'');
    sb.append('}');
    return sb.toString();
  }
}
