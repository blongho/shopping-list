package com.blongho.householdexpenses.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.annimon.stream.Stream;
import java.util.List;

/**
 * A shopping list is made by a user, it has a name and contains items
 * Deleting a user, deletes all the shopping lists
 */
@Entity(tableName = "shopping_list",
    indices = {
        @Index(value = {"shopping_list_id"}, unique = true),
        @Index(value = {"name"}, unique = true),
        @Index(value = {"user"})
    },
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "user_id",
            childColumns = "user",
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    }
)
public class ShoppingList {
  @PrimaryKey(autoGenerate = true)
  @ColumnInfo(name = "shopping_list_id")
  private long id;

  private String name;
  private String user; // A username

@Ignore
  public ShoppingList(final String name) {
    this.name = name;
    user = "anonymous";
  }

  public ShoppingList() {
    this("unnamed");
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public String getUser() {
    return user;
  }

  public void setUser(final String user) {
    this.user = user;
  }


  public long getId() {
    return id;
  }

  public void setId(final long id) {
    this.id = id;
  }

}
