package com.blongho.shoppinglist.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "shopping_list_item",
        foreignKeys = {
                @ForeignKey(
                        entity = Item.class,
                        parentColumns = "id",
                        childColumns = "itemId",
                        onUpdate = ForeignKey.CASCADE,
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = ShoppingList.class,
                        parentColumns = "id",
                        childColumns = "listId",
                        onUpdate = ForeignKey.CASCADE,
                        onDelete = ForeignKey.CASCADE
                )
        },
        // gradle build complains if these indices are not defined separately
        indices = {
                @Index(value = {"id"}, unique = true),
                @Index(value = {"listId"}),
                @Index(value = {"itemId"})
        }
)
public class ShoppingListItemJointTable {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long listId;
    private long itemId;

    public ShoppingListItemJointTable() {
    }

    @Ignore
    public ShoppingListItemJointTable(final long listId, final long itemId) {
        this.listId = listId;
        this.itemId = itemId;
    }

    public long getId() {
        return id;
    }

    public void setId(final long id) {
        this.id = id;
    }

    public long getListId() {
        return listId;
    }

    public void setListId(final long listId) {
        this.listId = listId;
    }

    public long getItemId() {
        return itemId;
    }

    public void setItemId(final long itemId) {
        this.itemId = itemId;
    }

    @Override
    public String toString() {
        return "ShoppingListItemCrossRef{" + "id=" + id
                + ", listId=" + listId
                + ", itemId=" + itemId
                + '}';
    }
}
