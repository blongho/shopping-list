package com.blongho.householdexpenses.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.householdexpenses.BR;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ItemAdapter.ItemHolder;
import com.blongho.householdexpenses.databinding.ItemViewBinding;
import com.blongho.householdexpenses.model.Item;

public class ItemAdapter extends ListAdapter<Item, ItemHolder> {

  private static final DiffUtil.ItemCallback<Item> DIFF_CALLBACK = new ItemCallback<Item>() {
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
      return oldItem.getId() == newItem.getId();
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
    ItemViewBinding binding = DataBindingUtil
        .inflate(LayoutInflater.from(parent.getContext()), R.layout.item_view, parent, false);
    return new ItemHolder(binding);
  }


  @Override
  public void onBindViewHolder(@NonNull final ItemHolder holder, final int position) {
    final Item item = getItem(position);
    holder.bind(item);
    holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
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

  @Override
  public int getItemCount() {
    return super.getItemCount();
  }


  public interface OnItemClickListener {

    void onItemClick(final Item item);
  }

  /**
   * Item view holder
   */
  static class ItemHolder extends RecyclerView.ViewHolder {

    private final ItemViewBinding itemViewBinding;

    ItemHolder(ItemViewBinding binding) {
      super(binding.getRoot());
      this.itemViewBinding = binding;
    }

    void bind(Object obj) {
      itemViewBinding.setVariable(BR.item, obj);
      itemViewBinding.executePendingBindings();
    }
  }
}
