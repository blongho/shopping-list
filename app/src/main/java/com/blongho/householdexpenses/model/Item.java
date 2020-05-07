package com.blongho.householdexpenses.model;

import android.content.Context;
import android.content.res.Resources;
import androidx.databinding.Bindable;
import androidx.databinding.library.baseAdapters.BR;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.util.AppUtils;
import java.io.Serializable;

/**
 * An Item can be in one or more Shopping List An Item has a unique name An Item has properties
 * common to other models. These commonalities are encapsulated in BaseModel
 */
@Entity(tableName = "items",
    indices = {
        @Index(value = "id", unique = true),
        @Index(value = "name", unique = true)
    })
public class Item extends BaseModel implements Serializable {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private String name;
  private String category;
  @ColumnInfo(name = "bought")
  private boolean isBought;
  private double cost;
  private String description;
  private int quantity;
  private double unitCost;

  @Ignore
  public Item(final String name, final String category, final boolean isBought, final double cost) {
    super();
    this.name = name;
    this.category = category;
    this.isBought = isBought;
    this.cost = cost;
    quantity = 1;
    description = "";
  }


  @Ignore
  public Item(final String name, final String category, final double cost) {
    this(name, category, false, cost);
  }

  @Ignore
  public Item(final String name) {
    this(name, "undefined", 0);
  }

  public Item() {
    this("", "", 0.0);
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

  @Bindable
  public double getCost() {
    return cost;
  }

  public void setCost(final double cost) {
    this.cost = cost;
    notifyPropertyChanged(BR.cost);
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(final int quantity) {
    this.quantity = quantity;
  }

  public double getUnitCost() {
    return unitCost;
  }

  public void setUnitCost(final double unitCost) {
    this.unitCost = unitCost;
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
    sb.append(", quantity=").append(quantity);
    sb.append(", unitCost=").append(unitCost);
    sb.append('}').append(", ").append(super.toString());
    return sb.toString();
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

    if (id != item.id) {
      return false;
    }
    return name.equals(item.name);
  }

  @Override
  public int hashCode() {
    int result = (int) (id ^ (id >>> 32));
    result = 31 * result + name.hashCode();
    return result;
  }

  /**
   * Implement the printable version of the model
   *
   * @return the print-friendly version of the model
   */
  @Ignore
  @Override
  public String printable(Context context) {
    final Resources res = context.getResources();
    return name + " (" + description
        + "), " + res.getString(R.string.quantity) + "=" + quantity
        + ", " + res.getString(R.string.estimated_cost) + "= "
        + (cost == 0 ? res.getString(R.string.unknown) : AppUtils.formatCurrency(context, cost))
        + ".";
  }
}
