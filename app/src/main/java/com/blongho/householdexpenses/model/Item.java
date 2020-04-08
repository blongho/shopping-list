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
import com.blongho.householdexpenses.BR;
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

  @Ignore
  public Item(Parcel in) {
    id = in.readInt();
    name = in.readString();
    category = in.readString();
    description = in.readString();
    isBought = Boolean.getBoolean(in.readString());
    cost = in.readDouble();
    created = new Date(in.readString());
    updated = new Date(in.readString());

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

  @Bindable
  public String getCategory() {
    return category;
  }

  public void setCategory(final String category) {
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
  }

  @Bindable
  public Date getUpdated() {
    return updated;
  }

  public void setUpdated(final Date updated) {
    this.updated = updated;
    notifyPropertyChanged(BR.updated);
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
    sb.append(", created=").append(created);
    sb.append(", updated=").append(updated);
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
    dest.writeString(created.toString());
    dest.writeString(updated.toString());

  }
}
