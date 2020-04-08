package com.blongho.householdexpenses.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.io.Serializable;
import java.util.Date;

/*
 * An Item can be in one or more Shopping List
 * An Item has a unique name
 */
@Entity(tableName = "items")
public class Item implements Serializable {

  @PrimaryKey(autoGenerate = true)
  private int id;
  private String name;
  private String category;
  @ColumnInfo(name = "bought")
  private boolean isBought;
  private double cost;
  private String description;
  @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date created;
  @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date updated;

  @Ignore
  public Item(final String name, final String category, final double cost) {
    this.name = name;
    this.category = category;
    this.cost = cost;
    this.isBought = false;
    created = new Date();
    updated = new Date();
  }

  @Ignore
  public Item(final int id, final String name, final String category,
      final boolean isBought,
      final double cost) {
    this(name, category, cost);
    this.id = id;
    this.isBought = isBought;
  }

  @Ignore
  public Item(final String name) {
    this(name, "undefined", 0);
  }

  public Item() {
    this("", "", 0.0);
  }

  public int getId() {
    return id;
  }

  public void setId(final int id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(final String category) {
    this.category = category;
  }

  public boolean isBought() {
    return isBought;
  }

  public void setBought(final boolean bought) {
    isBought = bought;
  }

  public double getCost() {
    return cost;
  }

  public void setCost(final double cost) {
    this.cost = cost;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    final Item item = (Item) o;

    return name.trim().equalsIgnoreCase(item.name.trim());
  }

  @Override
  public int hashCode() {
    return name.hashCode();
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public Date getCreated() {
    return created;
  }

  public void setCreated(final Date created) {
    this.created = created;
  }

  public Date getUpdated() {
    return updated;
  }

  public void setUpdated(final Date updated) {
    this.updated = updated;
  }

  public String costToString() {
    return getCost() + " ";
  }

  @Override
  @NonNull
  public String toString() {
    final StringBuffer sb = new StringBuffer("Item{");
    sb.append("id=").append(id);
    sb.append(", name='").append(name).append('\'');
    sb.append(", category='").append(category).append('\'');
    sb.append(", isBought=").append(isBought);
    sb.append(", cost=").append(cost);
    sb.append(", description='").append(description).append('\'');
    sb.append(", created=").append(created);
    sb.append(", updated=").append(updated);
    sb.append('}');
    return sb.toString();
  }

}
