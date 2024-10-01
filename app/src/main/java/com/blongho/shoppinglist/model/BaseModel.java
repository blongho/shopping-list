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


    BaseModel() {
        createdAt = new Date();
        updatedAt = new Date();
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
    }


    @Override
    public String toString() {
        return "MetaData{" + "createdAt=" + createdAt
                + ", updatedAt=" + updatedAt
                + '}';
    }

    /**
     * Implement the printable version of the model
     *
     * @return the print-friendly version of the model
     */
    abstract String printable(Context context);
}
