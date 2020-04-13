package com.blongho.householdexpenses.model;

import androidx.databinding.BaseObservable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.util.Date;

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
        @Index(value = {"name"})
    }
)
public class ShoppingList extends BaseObservable {

  @PrimaryKey(autoGenerate = true)
  private long id;
  private long userId; // User id
  private String name;

  private Date createdAt;

  @Ignore
  public ShoppingList(final String name, final long userId) {
    this.name = name;
    this.userId = userId;
    createdAt = new Date();
  }

  @Ignore
  public ShoppingList(final String name) {
    this.name = name;
    createdAt = new Date();
  }

  public ShoppingList() {
    this("unnamed");
    createdAt = new Date();
  }


  public void setName(final String name) {
    this.name = name;
  }

  public String getName() {
    return name;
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

  @Override
  public String toString() {
    final StringBuffer sb = new StringBuffer("ShoppingList{");
    sb.append("id=").append(id);
    sb.append(", userId=").append(userId);
    sb.append(", name='").append(name).append('\'');
    sb.append(", createdAt=").append(createdAt);
    sb.append('}');
    return sb.toString();
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Date createdAt) {
    this.createdAt = createdAt;
  }

}
