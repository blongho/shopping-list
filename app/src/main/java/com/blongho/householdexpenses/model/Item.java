package com.blongho.householdexpenses.model;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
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
  private int id;
  private String name;
  private String category;
  @ColumnInfo(name = "bought")
  private boolean isBought;
  private double cost;
  private String description;
  @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date created_at;
  @ColumnInfo(name = "updated_at", defaultValue = "CURRENT_TIMESTAMP")
  private Date updated_at;
  private boolean isUpdated;

  @Ignore
  public Item(final String name, final String category, final double cost) {
    this.name = name;
    this.category = category;
    this.cost = cost;
    this.isBought = false;
    created_at = new Date();
    updated_at = new Date();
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

  @Ignore
  public Item(Parcel in) {
    id = in.readInt();
    name = in.readString();
    category = in.readString();
    description = in.readString();
    isBought = Boolean.getBoolean(in.readString());
    cost = in.readDouble();
    created_at = new Date(in.readString());
    updated_at = new Date(in.readString());

  }

  public int getId() {
    return id;
  }

  public void setId(final int id) {
    this.id = id;
  }

  @Bindable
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

  public Date getCreated_at() {
    return created_at;
  }

  public void setCreated_at(final Date created_at) {
    this.created_at = created_at;
  }

  public Date getUpdated_at() {
    return updated_at;
  }

  public void setUpdated_at(final Date updated_at) {
    this.updated_at = updated_at;
  }

  public String formattedCost() {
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
    sb.append(", created=").append(created_at);
    sb.append(", updated=").append(updated_at);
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
    dest.writeInt(id);
    dest.writeString(name);
    dest.writeString(category);
    dest.writeString(description);
    dest.writeString(String.valueOf(isBought));
    dest.writeDouble(cost);
    dest.writeString(created_at.toString());
    dest.writeString(updated_at.toString());

  }

  public boolean getUpdated() {
    return isUpdated;
  }

  public void setUpdated(final boolean updated) {
    isUpdated = updated;
  }

}
