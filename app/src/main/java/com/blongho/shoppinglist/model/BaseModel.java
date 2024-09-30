package com.blongho.shoppinglist.model;

import android.content.Context;

import androidx.databinding.BaseObservable;

import java.io.Serializable;
import java.util.Date;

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
     * By design, an Item and ShoppingList are never deleted. They are just hidden to be re-used as history
     */
    private boolean isDeleted;
    /**
     * Whether or not an Item or ShoppingList has been updated. An Item is updated when any of its properties changes. A
     * Shopping list is updated when its name is changed or an item is added or deleted from it
     */
    private boolean isUpdated;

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
}
