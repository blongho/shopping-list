package com.blongho.shoppinglist.model;

import android.content.Context;
import android.content.res.Resources;
import androidx.databinding.Bindable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.Utils;
import com.google.firebase.database.Exclude;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

/**
 * An Item can be in one or more Shopping List An Item has a unique name An Item has properties
 * common to other models. These commonalities are encapsulated in BaseModel
 */
@Entity(tableName = "items",
    indices = {
        @Index(value = "id", unique = true),
        @Index(value = "name", unique = true)
    })
public class Item extends BaseModel {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private String name;
  private String category;
  @ColumnInfo(name = "bought")
  private boolean isBought;
  private double cost;
  private String description;
  private double quantity;
  private double unitCost;
  @Ignore
  private String shoppingList;

  /**
   * Instantiates a new Item.
   *
   * @param name the name
   */
  @Ignore
  public Item(final String name) {
    this(name, "undefined", 0);
  }


  /**
   * Instantiates a new Item.
   *
   * @param name     the name
   * @param category the category
   * @param cost     the cost
   */
  @Ignore
  public Item(final String name, final String category, final double cost) {
    this(name, category, false, cost);
  }

  /**
   * Instantiates a new Item.
   *
   * @param name     the name
   * @param category the category
   * @param isBought the is bought
   * @param cost     the cost
   */
  @Ignore
  public Item(final String name, final String category, final boolean isBought, final double cost) {
    super();
    this.name = name;
    this.category = category;
    this.isBought = isBought;
    this.cost = cost;
    quantity = 1.0;
    description = "";
  }

  /**
   * Instantiates a new Item.
   */
  public Item() {
    this("", "", 0.0);
  }

  /**
   * Get a HashMap representation of this object
   *
   * @return a hashmap of the item
   */
  @Override
  @Exclude
  public Map<String, Object> toHashMap() {
    final Map<String, Object> map = new HashMap<>();
    map.put("id", getFirebaseId());
    map.put("name", name);
    map.put("description", description);
    map.put("bought", isBought);
    map.put("owner", getOwner());
    map.put("quantity", quantity);
    map.put("unitcost", unitCost);
    map.put("cost", cost);
    map.put("created", getCreatedAt());
    map.put("updated", getUpdatedAt());
    return map;
  }


  /**
   * Clone item.
   *
   * @param item the item
   * @return the item
   */
  @Ignore
  public static Item clone(final Item item) {
    Item other = new Item(item.getName(), item.getCategory(), item.isBought(), item.getCost());
    if (item.getDescription().isEmpty()) {
      other.setDescription(item.getDescription());
    }
    other.setUnitCost(item.getUnitCost());
    other.setQuantity(item.getQuantity());
    other.setUpdated(item.isUpdated());
    other.setCreatedAt(item.getCreatedAt());
    other.setDeleted(false);
    return other;
  }


  /**
   * Gets id.
   *
   * @return the id
   */
  public long getId() {
    return id;
  }

  /**
   * Sets id.
   *
   * @param id the id
   */
  public void setId(final long id) {
    this.id = id;
  }

  /**
   * Gets name.
   *
   * @return the name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets name.
   *
   * @param name the name
   */
  public void setName(final String name) {
    this.name = (name.isEmpty() ? name : name.trim());
  }

  /**
   * Gets category.
   *
   * @return the category
   */
  public String getCategory() {
    return category;
  }

  /**
   * Sets category.
   *
   * @param category the category
   */
  public void setCategory(final String category) {
    this.category = (category.isEmpty() ? category : category.trim());
  }

  /**
   * Is bought boolean.
   *
   * @return the boolean
   */
  public boolean isBought() {
    return isBought;
  }

  /**
   * Sets bought.
   *
   * @param bought the bought
   */
  public void setBought(final boolean bought) {
    isBought = bought;
  }

  /**
   * Gets cost.
   *
   * @return the cost
   */
  @Bindable
  public double getCost() {
    return cost;
  }

  /**
   * Sets cost.
   *
   * @param cost the cost
   */
  public void setCost(final double cost) {
    this.cost = cost;
    notifyPropertyChanged(BR.cost);
  }

  /**
   * Gets description.
   *
   * @return the description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Sets description.
   *
   * @param description the description
   */
  public void setDescription(final String description) {
    this.description = (description.isEmpty() ? description : description.trim());
  }

  /**
   * Gets quantity.
   *
   * @return the quantity
   */
  public double getQuantity() {
    return quantity;
  }

  /**
   * Sets quantity.
   *
   * @param quantity the quantity
   */
  public void setQuantity(final double quantity) {
    this.quantity = quantity;
  }

  /**
   * Gets unit cost.
   *
   * @return the unit cost
   */
  public double getUnitCost() {
    return unitCost;
  }

  /**
   * Sets unit cost.
   *
   * @param unitCost the unit cost
   */
  public void setUnitCost(final double unitCost) {
    this.unitCost = unitCost;
  }

  @NotNull
  @Override
  public String toString() {
    return "Item{" + "id=" + id
        + ", name='" + name + '\''
        + ", category='" + category + '\''
        + ", isBought=" + isBought
        + ", cost=" + cost
        + ", description='" + description + '\''
        + ", quantity=" + quantity
        + ", unitCost=" + unitCost
        + '}' + ", " + super.toString();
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
    return name + (!description.isEmpty() ? " (" + description
        + "), " : " ") + res.getString(R.string.quantity) + "=" + quantity
        + ", " + res.getString(R.string.estimated_cost) + "= "
        + (cost == 0 ? res.getString(R.string.unknown) : Utils.formatCurrency(context, cost))
        + ".";
  }

  @Override
  public int hashCode() {
    int result = (int) (id ^ (id >>> 32));
    result = 31 * result + name.hashCode();
    return result;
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

  @Ignore
  public String getShoppingList() {
    return shoppingList;
  }

  @Ignore
  public void setShoppingList(final String shoppingList) {
    this.shoppingList = shoppingList;
  }
}
