package com.blongho.shoppinglist.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems.ItemHolder;
import com.blongho.shoppinglist.databinding.LayoutItemViewBinding;
import com.blongho.shoppinglist.interfaces.ItemClickListener;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AppLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdapterListItems extends ListAdapter<Item, ItemHolder> implements Filterable {

    private static final String TAG = "AdapterListItems";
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

    private OnItemMenuClickListener listener;
    private ItemClickListener itemClickListener;

    private List<Item> items = new ArrayList<>();
    private final Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(final CharSequence constraint) {
            List<Item> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList = new ArrayList<>(getItems());
            } else {
                final String filteredPattern = constraint.toString().toLowerCase().trim();
                List<Item> items = getItems();
                filteredList.addAll(
                        Stream.of(items).filter(it -> it.getName().toLowerCase().contains(filteredPattern))
                                .distinct()
                                .toList());
                filteredList.addAll(Stream.of(items)
                        .filter(it -> it.getDescription().toLowerCase().contains(filteredPattern))
                        .distinct()
                        .toList());
                if (TextUtils.isDigitsOnly(filteredPattern)) {
                    try {
                        filteredList.addAll(
                                Stream.of(items)
                                        .filter(it -> String.valueOf(it.getCost()).contains(filteredPattern))
                                        .distinct()
                                        .toList());
                    } catch (Exception ex) {
                        AppLogger.error(TAG, "Error parsing cost -> " + ex.getLocalizedMessage());
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(final CharSequence constraint, final FilterResults results) {
            submitList(Collections.unmodifiableList((List<Item>) results.values));
        }
    };

    public AdapterListItems() {
        super(DIFF_CALLBACK);
    }

    public List<Item> getItems() {
        return items;
    }

    /**
     * Submit the item list and create a copy of it for the search view
     *
     * @param itemList The items for this list
     */
    public void setItems(final List<Item> itemList) {
        submitList(itemList);
        items = new ArrayList<>(itemList);
    }

    @NonNull
    @Override
    public ItemHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        LayoutItemViewBinding binding = LayoutItemViewBinding
                .inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemHolder(binding);
    }

    /**
     * Set the ItemClickListener
     *
     * @param listener the listener
     */
    public void setListener(
            final OnItemMenuClickListener listener) {
        this.listener = listener;
    }

    public void setItemClickListener(final ItemClickListener itemClickListener) {
        this.itemClickListener = itemClickListener;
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

    @Override
    public void onBindViewHolder(@NonNull final ItemHolder holder, final int position) {
        final Item item = getItem(position);
        holder.bind(item);
        if (itemClickListener != null) {
            holder.itemView.setOnClickListener(v -> itemClickListener.onItemClicked(item));
        }

        holder.itemViewBinding.itemMenu.setOnClickListener(
                v -> {
                    final PopupMenu popupMenu = new PopupMenu(holder.itemView.getContext(), v);
                    MenuInflater inflater = popupMenu.getMenuInflater();
                    if (item.isBought()) {
                        inflater.inflate(R.menu.menu_completed_item, popupMenu.getMenu());
                    } else {
                        popupMenu.getMenuInflater().inflate(R.menu.menu_shopping_item, popupMenu.getMenu());
                    }
                    popupMenu.setOnMenuItemClickListener(menu -> {
                        listener.OnItemMenuClicked(item, menu);

                        return true;
                    });
                    popupMenu.show();
                }
        );
    }

    /**
     * <p>Returns a filter that can be used to constrain data with a filtering
     * pattern.</p>
     *
     * <p>This method is usually implemented by {@link Adapter}
     * classes.</p>
     *
     * @return a filter used to constrain data
     */
    @Override
    public Filter getFilter() {
        return filter;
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

        void bind(Item obj) {
            itemViewBinding.setVariable(BR.item, obj);
            itemViewBinding.executePendingBindings();
        }
    }
}
