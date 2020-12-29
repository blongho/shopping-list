package com.blongho.shoppinglist.model;

import android.content.Context;
import android.content.res.Resources;
import androidx.databinding.Bindable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.Utils;
import com.google.firebase.database.Exclude;
import com.google.firebase.encoders.annotations.Encodable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

/**
 * A shopping list is made by a user, it has a name and contains items Deleting a user, deletes all
 * the shopping lists
 */
@Entity(tableName = "shopping_list",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "id",
            childColumns = "userId",
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
    },
    indices = {
        @Index(value = {"id"}, unique = true),
        @Index(value = {"userId"}),
        @Index(value = {"name"}, unique = true)
    }
)
public class ShoppingList extends BaseModel {

  @PrimaryKey(autoGenerate = true)
  @Exclude
  private long id;
  private long userId; // User id
  private String name;
  private Date completedAt;
  private double cost;
  @Exclude
  private int itemCount;
  @Exclude
  private int completedItems;
  private double budget;

  @Ignore
  @Exclude
  private double balance;

  @Ignore
  @Exclude
  private List<Item> items = new ArrayList<>();

  @Ignore
  public ShoppingList(final String name, final long userId) {
    super();
    this.name = name;
    this.userId = userId;

  }

  public ShoppingList() {
    this("");
    itemCount = 0;
    cost = 0.0;
  }

  /**
   * Get a HashMap representation of this object
   *
   * @return a hashmap of the item
   */
  @Encodable.Ignore
  @Ignore
  @Override

  public Map<String, Object> toHashMap() {
    final Map<String, Object> map = new HashMap<>();
    map.put("name", name);
    map.put("owner", getOwner());
    map.put("id", getFirebaseId());
    map.put("cost", cost);
    map.put("budget", budget);
    map.put("balance", balance);
    map.put("created", getCreatedAt());
    map.put("updated", getCreatedAt());
    map.put("completed", getCompletedAt());
    map.put("iscomplete", isCompleted());
    final Map<String, Object> itemsMap = new HashMap<>();
    Stream.of(getItems()).forEach(item -> itemsMap.put(item.getName(), item.toHashMap()));
    map.put("items", itemsMap);
    return map;
  }

  @Ignore
  public ShoppingList(final String name) {
    this.name = (name.isEmpty() ? name : name.trim());
  }

  @Ignore
  public static ShoppingList clone(final ShoppingList shoppingList) {
    ShoppingList other = new ShoppingList(shoppingList.getName(), shoppingList.getUserId());
    other.setItems(shoppingList.getItems());
    other.setBudget(shoppingList.getBudget());
    other.setBalance(shoppingList.getBalance());
    other.setCreatedAt(other.getCompletedAt());
    other.setCompletedAt(shoppingList.getCompletedAt());
    other.setItemCount(shoppingList.getItemCount());
    other.setCost(other.getCost());
    other.setUpdated(shoppingList.isUpdated());
    other.setDeleted(false);
    return other;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = (name.isEmpty() ? name : name.trim());
  }

  public long getId() {
    return id;
  }

  public void setId(final long id) {
    this.id = id;
  }

  public long getUserId() {
    return userId;
  }

  public void setUserId(final long uid) {
    this.userId = uid;
  }

  public boolean isCompleted() {
    if (completedItems == 0) {
      return false;
    }
    return Stream.of(items).allMatch(Item::isBought);
  }

  public Date getCompletedAt() {
    return completedAt;
  }

  public void setCompletedAt(final Date completedAt) {
    this.completedAt = completedAt;
  }

  @Bindable
  public double getCost() {
    return cost;
  }

  public void setCost(final double cost) {
    this.cost = cost;
    notifyPropertyChanged(BR.cost);
  }

  @Bindable
  public int getCompletedItems() {
    return completedItems;
  }

  public void setCompletedItems(final int completedItems) {
    this.completedItems = completedItems;
    notifyPropertyChanged(BR.completedItems);
  }

  @Bindable
  public int getItemCount() {
    return itemCount;
  }

  public void setItemCount(final int itemCount) {
    this.itemCount = itemCount;
    notifyPropertyChanged(BR.itemCount);
  }

  @Bindable
  public List<Item> getItems() {
    return items;
  }

  public void setItems(final List<Item> items) {
    this.items = items;
    notifyPropertyChanged(BR.items);
  }

  @Ignore
  @Bindable
  public double getBalance() {
    return getBudget() - getCost();
  }

  public void setBalance(final double balance) {
    this.balance = balance;
    notifyPropertyChanged(BR.balance);
  }

  @Ignore
  @Override
  public int hashCode() {
    int result = (int) (id ^ (id >>> 32));
    result = 31 * result + (int) (userId ^ (userId >>> 32));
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

    final ShoppingList that = (ShoppingList) o;

    if (id != that.id) {
      return false;
    }
    if (userId != that.userId) {
      return false;
    }
    return name.equals(that.name);
  }

  @Bindable
  public double getBudget() {
    return budget;
  }

  public void setBudget(final double budget) {
    this.budget = budget;
    notifyPropertyChanged(BR.budget);
  }

  @NotNull
  @Override
  public String toString() {
    final StringBuffer sb = new StringBuffer("ShoppingList{");
    sb.append("id=").append(id);
    sb.append(", userId=").append(userId);
    sb.append(", name='").append(name).append('\'');
    sb.append(", completedAt=").append(completedAt);
    sb.append(", cost=").append(cost);
    sb.append(", itemCount=").append(itemCount);
    sb.append(", items=[").append(items);
    if (items != null) {
      for (final Item item : items) {
        sb.append(item);
      }
    }
    sb.append(']');
    sb.append(super.toString());
    return sb.toString();
  }

  /**
   * Implement the printable version of the model
   *
   * @return the print-friendly version of the model
   */
  @Ignore
  @Override
  public String printable(Context context) {
    final Resources resources = context.getResources();
    StringBuilder builder = new StringBuilder();
    builder.append(name);
    builder.append(", ");
    builder.append(resources
        .getString(R.string.shopping_list_budget, Utils.formatCurrency(context, budget)));
    builder.append(" ");
    if (items.isEmpty()) {
      builder.append(", ").append(resources.getString(R.string.shopping_list_empty, ""))
          .append(".");
    } else {
      builder.append(", ")
          .append(resources.getString(R.string.has))
          .append(" ")
          .append(itemCount)
          .append(" ")
          .append(resources.getString(R.string.items))
          .append(", ")
          .append(resources.getString(R.string.estimated_cost))
          .append(" = ")
          .append(Utils.formatCurrency(context, cost))
          .append("\n\n");
      int idx = 0;
      final List<Item> sorted =
          Stream.of(items).sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName())).toList();
      for (final Item item : sorted) {
        if (item != null) {
          builder.append(++idx).append(". ");
          builder.append(item.printable(context));
          builder.append("\n");
        }
        builder.append("\n");
      }
    }
    builder.append("");
    return builder.toString();
  }
}
