package com.blongho.householdexpenses.model;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.blongho.householdexpenses.BR;
import com.blongho.householdexpenses.database.local.Converters;
import java.io.Serializable;
import java.util.Date;

/*
 * An Item can be in one or more Shopping List
 * An Item has a unique name
 */
@Entity(tableName = "items",
    indices = {
        @Index(value = "id", unique = true),
        @Index(value = "name", unique = true)
    })
public class Item extends BaseObservable implements Parcelable, Serializable {

  public static final Creator<Item> CREATOR = new Creator<Item>() {
    @Override
    public Item createFromParcel(Parcel in) {
      return new Item(in);
    }

    @Override
    public Item[] newArray(int size) {
      return new Item[size];
    }
  };
  @PrimaryKey(autoGenerate = true)
  private long id;
  private String name;
  private String category;
  @ColumnInfo(name = "bought")
  private boolean isBought;
  private double cost;
  private String description;
  @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date createdAt;
  @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date updatedAt;
  private boolean isUpdated;
  private int quantity;
  private double unitCost;

  @Ignore
  public Item(final String name, final String category, final boolean isBought, final double cost) {
    this.name = name;
    this.category = category;
    this.isBought = isBought;
    this.cost = cost;
    this.createdAt = new Date();
    this.updatedAt = new Date();
    quantity = 1;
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

  @Ignore
  public Item(Parcel in) {
    id = in.readLong();
    name = in.readString();
    category = in.readString();
    description = in.readString();
    isBought = Boolean.getBoolean(in.readString());
    cost = in.readDouble();
    createdAt = Converters.fromTimestamp(Long.parseLong(in.readString()));
    updatedAt = Converters.fromTimestamp(Long.parseLong(in.readString()));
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

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Date created_at) {
    this.createdAt = created_at;
  }

  public Date getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(final Date updated_at) {
    this.updatedAt = updated_at;
  }

  public boolean getUpdated() {
    return isUpdated;
  }

  public void setUpdated(final boolean updated) {
    isUpdated = updated;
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
    sb.append(", created=").append(createdAt);
    sb.append(", updated=").append(updatedAt);
    sb.append('}');
    return sb.toString();
  }

  /**
   * Describe the kinds of special objects contained in this Parcelable instance's marshaled
   * representation. For example, if the object will include a file descriptor in the output of
   * {@link #writeToParcel(Parcel, int)}, the return value of this method must include the {@link
   * #CONTENTS_FILE_DESCRIPTOR} bit.
   *
   * @return a bitmask indicating the set of special object types marshaled by this Parcelable
   * object instance.
   */
  @Override
  public int describeContents() {
    return 0;
  }

  /**
   * Flatten this object in to a Parcel.
   *
   * @param dest The Parcel in which the object should be written.
   * @param flags Additional flags about how the object should be written. May be 0 or {@link
   * #PARCELABLE_WRITE_RETURN_VALUE}.
   */
  @Override
  public void writeToParcel(final Parcel dest, final int flags) {
    dest.writeLong(id);
    dest.writeString(name);
    dest.writeString(category);
    dest.writeString(description);
    dest.writeString(String.valueOf(isBought));
    dest.writeDouble(cost);
    dest.writeString(createdAt.toString());
    dest.writeString(updatedAt.toString());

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
}
