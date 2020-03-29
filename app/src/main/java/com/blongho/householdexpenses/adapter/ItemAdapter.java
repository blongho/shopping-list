package com.blongho.householdexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.Adapter;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter.ItemHolder;
import com.blongho.householdexpenses.model.Item;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;

public class ItemAdapter extends ListAdapter<Item, ItemHolder> {

  private static final DiffUtil.ItemCallback<Item> DIFF_CALLBACK = new ItemCallback<Item>() {
    /**
     * Called to check whether two objects represent the same item.
     * <p>
     * For example, if your items have unique ids, this method should check their id equality.
     * <p>
     * Note: {@code null} items in the list are assumed to be the same as another {@code null}
     * item and are assumed to not be the same as a non-{@code null} item. This callback will
     * not be invoked for either of those cases.
     *
     * @param oldItem The item in the old list.
     * @param newItem The item in the new list.
     * @return True if the two items represent the same object or false if they are different.
     * @see Callback#areItemsTheSame(int, int)
     */
    @Override
    public boolean areItemsTheSame(@NonNull final Item oldItem, @NonNull final Item newItem) {
      return oldItem.getId() == newItem.getId();
    }

    /**
     * Called to check whether two items have the same data.
     * <p>
     * This information is used to detect if the contents of an item have changed.
     * <p>
     * This method to check equality instead of {@link Object#equals(Object)} so that you can
     * change its behavior depending on your UI.
     * <p>
     * For example, if you are using DiffUtil with a {@link Adapter RecyclerView.Adapter}, you
     * should return whether the items' visual representations are the same.
     * <p>
     * This method is called only if {@link #areItemsTheSame(T, T)} returns {@code true} for
     * these items.
     * <p>
     * Note: Two {@code null} items are assumed to represent the same contents. This callback
     * will not be invoked for this case.
     *
     * @param oldItem The item in the old list.
     * @param newItem The item in the new list.
     * @return True if the contents of the items are the same or false if they are different.
     * @see Callback#areContentsTheSame(int, int)
     */
    @Override
    public boolean areContentsTheSame(@NonNull final Item oldItem, @NonNull final Item newItem) {
      return oldItem.equals(newItem);
    }
  };

  private OnItemClickListener listener;

  public ItemAdapter() {
    super(DIFF_CALLBACK);
  }

  @NonNull
  @Override
  public ItemHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
    View itemView = LayoutInflater.from(parent.getContext())
        .inflate(R.layout.shopping_item, parent, false);
    return new ItemHolder(itemView);
  }

  @Override
  public void onBindViewHolder(@NonNull final ItemHolder holder, final int position) {
    Item item = getItem(position);
    holder.itemName.setText(item.getName());
    holder.itemDescription.setText(item.getDescription());
    holder.itemCost.setText(String.valueOf(item.getCost()));
  }

  /**
   * Set the ItemClickListener
   *
   * @param listener the listener
   */
  public void setListener(final OnItemClickListener listener) {
    this.listener = listener;
  }

  /**
   * Get an item at a position in the list
   *
   * @param position The current position
   * @return The item at this position
   */
  public Item getItemAt(final int position) {
    return getItem(position);
  }



  /**
   * Item view holder
   */
  class ItemHolder extends RecyclerView.ViewHolder {

    private ImageView itemDelete, itemBought;
    private TextView itemName;
    private TextView itemDescription;
    private TextView itemCost;

    public ItemHolder(@NonNull final View itemView) {
      super(itemView);
      itemName = itemView.findViewById(R.id.item_name);
      itemDescription = itemView.findViewById(R.id.item_description);
      itemCost = itemView.findViewById(R.id.item_cost);
      itemDelete = itemView.findViewById(R.id.item_delete);
      toggleDelete();
      itemBought = itemView.findViewById(R.id.item_bought);
      toggleBought();

      itemView.setOnClickListener(new OnClickListener() {
        @Override
        public void onClick(final View v) {
          if (listener == null) {
            throw new IllegalStateException(
                this.getClass().getName() + " Item click listener must be set!");
          }
          final int position = getAdapterPosition();
          if (position != RecyclerView.NO_POSITION) {
            listener.onItemClick(getItem(position));
          }
        }
      });
    }

    public void toggleDelete() {
      if (itemDelete.getVisibility() == View.VISIBLE) {
        itemDelete.setVisibility(View.INVISIBLE);
      }
    }

    public void toggleBought() {
      if (itemBought.getVisibility() == View.VISIBLE) {
        itemBought.setVisibility(View.INVISIBLE);
      }
    }


  }

  public interface OnItemClickListener {

    void onItemClick(final Item item);
  }
}
