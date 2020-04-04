package com.blongho.householdexpenses.model;

import static java.lang.annotation.RetentionPolicy.SOURCE;

import androidx.annotation.StringDef;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import com.blongho.householdexpenses.BR;
import java.io.Serializable;
import java.lang.annotation.Retention;
import java.util.Date;

@Entity(tableName = "items")
public class Item extends BaseObservable implements Serializable {

  @PrimaryKey(autoGenerate = true)
  private int id;
  private String name;
  @ItemCategory
  private String category;
  private boolean isBought;
  private double cost;
  private String description;
  @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date created;
  @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date updated;

  @Ignore
  public Item(final String name, @ItemCategory final String category, final double cost) {
    this.name = name;
    this.category = category;
    this.cost = cost;
    this.isBought = false;
    created = new Date();
    updated = new Date();
  }

  @Ignore
  public Item(final int id, final String name, @ItemCategory final String category,
      final boolean isBought,
      final double cost) {
    this(name, category, cost);
    this.id = id;
    this.isBought = false;
  }

  public Item() {
  }

  @Bindable
  public int getId() {
    return id;
  }

  public void setId(final int id) {
    this.id = id;
    notifyPropertyChanged(BR.id);
  }

  @Bindable
  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
    notifyPropertyChanged(BR.name);
  }

  @ItemCategory
  @Bindable
  public String getCategory() {
    return category;
  }

  public void setCategory(@ItemCategory final String category) {
    this.category = category;
    notifyPropertyChanged(BR.category);
  }

  @Bindable
  public boolean isBought() {
    return isBought;
  }

  public void setBought(final boolean bought) {
    isBought = bought;
    notifyPropertyChanged(BR.bought);
  }

  @Bindable
  public double getCost() {
    return cost;
  }

  public void setCost(final double cost) {
    this.cost = cost;
    notifyPropertyChanged(BR.cost);
  }

  /**
   * An item is same if the name, and category are the same
   *
   * @param o an Object to compare
   * @return true if both name and category are the same
   */
  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    final Item item = (Item) o;

    if (!name.equals(item.name)) {
      return false;
    }
    return category.equals(item.category);
  }

  @Override
  public int hashCode() {
    int result = name.hashCode();
    result = 31 * result + category.hashCode();
    return result;
  }

  @Bindable
  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
    notifyPropertyChanged(BR.description);
  }

  @Bindable
  public Date getCreated() {
    return created;
  }

  public void setCreated(final Date created) {
    this.created = created;
    notifyPropertyChanged(BR.created);
  }

  @Bindable
  public Date getUpdated() {
    return updated;
  }

  public void setUpdated(final Date updated) {
    this.updated = updated;
    notifyPropertyChanged(BR.updated);
  }

  public String costToString(){
    return getCost() + " ";
  }

  @Override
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

  /**
   * Declare the different "known" categories of items
   */
  @Retention(SOURCE)
  @StringDef({
      ItemCategory.EDUCATION,
      ItemCategory.ENTERTAINMENT,
      ItemCategory.FOOD,
      ItemCategory.GIFT,
      ItemCategory.HOUSING,
      ItemCategory.INSURANCE,
      ItemCategory.LOAN,
      ItemCategory.PERSONAL_CARE,
      ItemCategory.PET,
      ItemCategory.TRANSPORTATION,
      ItemCategory.UNKNOWN

  })
  public @interface ItemCategory {

    String EDUCATION = "education";
    String ENTERTAINMENT = "entertainment";
    String FOOD = "food";
    String GIFT = "gift";
    String HOUSING = "housing";
    String INSURANCE = "insurance";
    String LOAN = "loans";
    String PERSONAL_CARE = "personal care";
    String PET = "pets";
    String TRANSPORTATION = "transportation";
    String UNKNOWN = "unknown";
  }
}
