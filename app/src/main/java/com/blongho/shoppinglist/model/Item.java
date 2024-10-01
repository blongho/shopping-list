package com.blongho.shoppinglist.model;

import android.content.Context;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.databinding.Bindable;

import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppUtils;

/**
 * An Item can be in one or more Shopping List An Item has a unique name An Item has properties common to other models.
 * These commonalities are encapsulated in BaseModel
 */

public class Item extends BaseModel {

    private long id;
    private String name;
    private boolean isBought;
    private double cost;
    private String description;
    private double quantity;
    private double unitCost;
    private boolean updated;

    /**
     * Instantiates a new Item.
     *
     * @param name     the name
     * @param isBought the is bought
     */
    public Item(final String name, final boolean isBought, final double unitCost) {
        super();
        this.name = name;
        this.isBought = isBought;
        quantity = 1.0;
        description = "";
        this.unitCost = unitCost;
        this.cost = quantity * unitCost;
    }


    /**
     * Instantiates a new Item.
     *
     * @param name the name
     * @param cost the cost
     */
    public Item(final String name, final double cost) {
        this(name, false, cost);
    }

    /**
     * Instantiates a new Item.
     *
     * @param name the name
     */
    public Item(final String name) {
        this(name, false, 0.0);
    }

    /**
     * Instantiates a new Item.
     */
    public Item() {
        this("", false, 0.0);
    }

    /**
     * Clone item.
     *
     * @param item the item
     * @return the item
     */
    public static Item clone(final Item item) {
        Item other = new Item(item.name, item.isBought, item.cost);
        if (item.description.isEmpty()) {
            other.setDescription(item.description);
        }
        other.setUnitCost(item.unitCost);
        other.setQuantity(item.quantity);
        other.setCreatedAt(item.getCreatedAt());
        return other;
    }

    public void setUpdated(){
        updated = true;
    }

    @Bindable
    public boolean isUpdated() {
        return updated;
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(final long id) {
        this.id = id;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(final String name) {
        this.name = (name.isEmpty() ? name : name.trim());
    }

    /**
     * Is bought boolean.
     *
     * @return the boolean
     */
    public boolean isBought() {
        return isBought;
    }

    /**
     * Sets bought.
     *
     * @param bought the bought
     */
    public void setBought(final boolean bought) {
        isBought = bought;
    }

    /**
     * Gets cost.
     *
     * @return the cost
     */
    @Bindable
    public double getCost() {
        return cost;
    }

    /**
     * Sets cost.
     *
     * @param cost the cost
     */
    public void setCost(final double cost) {
        this.cost = cost;
        notifyPropertyChanged(BR.cost);
    }

    /**
     * Gets description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets description.
     *
     * @param description the description
     */
    public void setDescription(final String description) {
        this.description = (description.isEmpty() ? description : description.trim());
    }

    /**
     * Gets quantity.
     *
     * @return the quantity
     */
    public double getQuantity() {
        return quantity;
    }

    /**
     * Sets quantity.
     *
     * @param quantity the quantity
     */
    public void setQuantity(final double quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets unit cost.
     *
     * @return the unit cost
     */
    public double getUnitCost() {
        return unitCost;
    }

    /**
     * Sets unit cost.
     *
     * @param unitCost the unit cost
     */
    public void setUnitCost(final double unitCost) {
        this.unitCost = unitCost;
    }

    @NonNull
    @Override
    public String toString() {
        return "Item{" + "id=" + id
                + ", name='" + name + '\''
                + ", isBought=" + isBought
                + ", cost=" + cost
                + ", description='" + description + '\''
                + ", quantity=" + quantity
                + ", unitCost=" + unitCost
                + '}' + ", " + super.toString();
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

        if (id != item.id) {
            return false;
        }
        return name.equals(item.name);
    }

    @Override
    public int hashCode() {
        int result = Long.hashCode(id);
        result = 31 * result + name.hashCode();
        return result;
    }

    /**
     * Implement the printable version of the model
     *
     * @return the print-friendly version of the model
     */
    @Override
    public String printable(Context context) {
        final Resources res = context.getResources();
        return name + (!description.isEmpty() ? " (" + description
                + "), " : " ") + res.getString(R.string.quantity) + "=" + quantity
                + ", " + res.getString(R.string.estimated_cost) + "= "
                + (cost == 0 ? res.getString(R.string.unknown) : AppUtils.formatCurrency(context, cost))
                + ".";
    }
}
