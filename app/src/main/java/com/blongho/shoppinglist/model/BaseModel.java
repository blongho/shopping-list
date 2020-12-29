package com.blongho.shoppinglist.model;

import android.content.Context;
import androidx.databinding.BaseObservable;
import androidx.room.Ignore;
import com.google.firebase.database.Exclude;
import com.google.firebase.encoders.annotations.Encodable;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @author Bernard Longho
 * @since 2020-05-02 <br>
 * <p>The BaseModel for Item and ShoppingList. These share common attributes
 * like creation/updated date and whether or not they should be hidden
 * </p>
 */
abstract class BaseModel extends BaseObservable implements Serializable {

  /**
   * When the Item or ShoppingList was created
   */
  private Date createdAt;
  /**
   * When the Item or ShoppingList was updated
   */
  private Date updatedAt;
  /**
   * By design, an Item and ShoppingList are never deleted. They are just hidden to be re-used as
   * history
   */
  @Exclude
  private boolean isDeleted;
  /**
   * Whether or not an Item or ShoppingList has been updated. An Item is updated when any of its
   * properties changes. A Shopping list is updated when its name is changed or an item is added or
   * deleted from it
   */
  private boolean isUpdated;

  /**
   * Saving the entity to the a remote nosql db will need an identifier for the object that relates
   * to the other entity.
   * <p>For a {@link ShoppingList}, the owner will be the user whereas for an {@link Item}, the
   * owner will be the {@link ShoppingList}</p>
   */
  @Ignore
  private String owner;

  @Ignore
  private String firebaseId;

  BaseModel() {
    isDeleted = false;
    isUpdated = false;
    createdAt = new Date();
    updatedAt = new Date();
  }

  public boolean isDeleted() {
    return isDeleted;
  }

  public void setDeleted(final boolean deleted) {
    isDeleted = deleted;
  }


  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final Date createdAt) {
    this.createdAt = createdAt;
  }

  public Date getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(final Date updatedAt) {
    this.updatedAt = updatedAt;
    setUpdated(true);
  }

  public boolean isUpdated() {
    return isUpdated;
  }

  public void setUpdated(final boolean updated) {
    isUpdated = updated;
  }

  /**
   * Get a HashMap representation of this object
   *
   * @return a hashmap of the item
   */
  @Encodable.Ignore
  @Ignore
  @Exclude
  public abstract Map<String, Object> toHashMap();

  @Override
  public String toString() {
    return "MetaData{" + "createdAt=" + createdAt
        + ", updatedAt=" + updatedAt
        + ", isDeleted=" + isDeleted
        + ", isUpdated=" + isUpdated
        + '}';
  }

  /**
   * Implement the printable version of the model
   *
   * @return the print-friendly version of the model
   */
  abstract String printable(Context context);

  /**
   * Get the owner of this item
   *
   * @return to which entity is this item related to?
   */
  public String getOwner() {
    return owner;
  }

  /**
   * Set the owner of this item
   *
   * @param owner the entity to which this item belongs
   */
  public void setOwner(final String owner) {
    this.owner = owner;
  }

  public String getFirebaseId() {
    return firebaseId;
  }

  public void setFirebaseId(final String firebaseId) {
    this.firebaseId = firebaseId;
  }
}
