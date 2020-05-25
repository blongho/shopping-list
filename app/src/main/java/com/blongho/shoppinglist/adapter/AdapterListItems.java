package com.blongho.shoppinglist.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems.ItemHolder;
import com.blongho.shoppinglist.databinding.LayoutItemViewBinding;
import com.blongho.shoppinglist.interfaces.OnItemContextMenuListener;
import com.blongho.shoppinglist.model.Item;

public class AdapterListItems extends ListAdapter<Item, ItemHolder> {

  private static final ItemCallback<Item> DIFF_CALLBACK = new ItemCallback<Item>() {
    /*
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
      return oldItem.equals(newItem);
    }

    /*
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
      return oldItem.getId() == newItem.getId();
    }
  };

  private OnItemContextMenuListener listener;

  public AdapterListItems() {
    super(DIFF_CALLBACK);
  }

  @NonNull
  @Override
  public ItemHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
    LayoutItemViewBinding binding = LayoutItemViewBinding
        .inflate(LayoutInflater.from(parent.getContext()), parent, false);
    return new ItemHolder(binding);
  }


  @Override
  public void onBindViewHolder(@NonNull final ItemHolder holder, final int position) {
    final Item item = getItem(position);
    holder.bind(item);
    /*
    if(item.isBought()){
      holder.itemViewBinding.itemContainer
          .setBackgroundColor(holder.context.getResources().getColor(R.color.browser_actions_bg_grey));
    }*/
    holder.itemViewBinding.itemMenu.setOnClickListener(
        v -> {
          final PopupMenu popupMenu = new PopupMenu(holder.itemView.getContext(), v);
          popupMenu.getMenuInflater().inflate(R.menu.menu_shopping_item, popupMenu.getMenu());
          if(item.isBought()){
            popupMenu.getMenu().removeItem(R.id.menu_shop_item_done);
          }
          popupMenu.setOnMenuItemClickListener(menu -> {
            listener.onItemClick(item, menu);

            return true;
          });
          popupMenu.show();
        }
    );
  }

  /**
   * Set the ItemClickListener
   *
   * @param listener the listener
   */
  public void setListener(
      final OnItemContextMenuListener listener) {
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

  @Override
  public int getItemCount() {
    return super.getItemCount();
  }


  /**
   * Item view holder
   */
  static class ItemHolder extends RecyclerView.ViewHolder {
    final Context context;
    private final LayoutItemViewBinding itemViewBinding;

    ItemHolder(LayoutItemViewBinding binding) {
      super(binding.getRoot());
      context = binding.getRoot().getContext().getApplicationContext();
      this.itemViewBinding = binding;
    }

    void bind(Object obj) {
      itemViewBinding.setVariable(BR.item, obj);
      itemViewBinding.executePendingBindings();
    }
  }
}
