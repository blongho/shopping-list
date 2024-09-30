package com.blongho.shoppinglist.adapter;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.blongho.shoppinglist.BR;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.ShoppingListGalleryAdapter.ShoppingListViewHolder;
import com.blongho.shoppinglist.databinding.LayoutShoppingListGalleryItemBinding;
import com.blongho.shoppinglist.model.ShoppingList;

public class ShoppingListGalleryAdapter extends ListAdapter<ShoppingList, ShoppingListViewHolder> {

    private static final DiffUtil.ItemCallback<ShoppingList> diffCallback = new ItemCallback<ShoppingList>() {
        @Override
        public boolean areItemsTheSame(@NonNull final ShoppingList oldItem,
                                       @NonNull final ShoppingList newItem) {
            return oldItem.getName().equalsIgnoreCase(newItem.getName());
        }

        @Override
        public boolean areContentsTheSame(@NonNull final ShoppingList oldItem,
                                          @NonNull final ShoppingList newItem) {
            return newItem.equals(oldItem);
        }
    };
    private ShoppingListItemListener listener;

    public ShoppingListGalleryAdapter() {
        super(diffCallback);
    }

    @NonNull
    @Override
    public ShoppingListViewHolder onCreateViewHolder(@NonNull final ViewGroup parent,
                                                     final int viewType) {
        LayoutShoppingListGalleryItemBinding itemBinding = LayoutShoppingListGalleryItemBinding
                .inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ShoppingListViewHolder(itemBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ShoppingListViewHolder holder, final int position) {
        final ShoppingList list = getItem(position);
        holder.bind(list);
        holder.itemBinding.shoppingListActions.setOnClickListener(v -> {
            final PopupMenu popupMenu = new PopupMenu(holder.itemView.getContext(), v);
            final Menu menu = popupMenu.getMenu();
            if (list.isCompleted()) {
                popupMenu.getMenuInflater().inflate(R.menu.menu_history_item, menu);
            } else {
                popupMenu.getMenuInflater().inflate(R.menu.menu_shopping_list_card, menu);
            }
            popupMenu.setOnMenuItemClickListener(item -> {
                listener.onMenuSelected(list, item);
                return true;
            });
            popupMenu.show();
        });
        holder.itemView.setOnClickListener(v -> listener.onCardClicked(list));
    }

    public void setListener(
            final ShoppingListItemListener listener) {
        this.listener = listener;
    }

    public interface ShoppingListItemListener {

        /**
         * A menu item has been selected, pass on the menu id and shopping list
         *
         * @param shoppingList the ShoppingList with this menu item
         * @param item         The menu item selected
         */
        void onMenuSelected(final ShoppingList shoppingList, final MenuItem item);

        /**
         * A Card has been clicked. Pass on the ShoppingList and do something with it
         *
         * @param shoppingList the ShoppingList card clicked
         */
        void onCardClicked(final ShoppingList shoppingList);
    }


    static class ShoppingListViewHolder extends RecyclerView.ViewHolder {

        private final LayoutShoppingListGalleryItemBinding itemBinding;

        ShoppingListViewHolder(@NonNull final LayoutShoppingListGalleryItemBinding itemBinding) {
            super(itemBinding.getRoot());
            this.itemBinding = itemBinding;
        }

        void bind(Object object) {
            itemBinding.setVariable(BR.shoppingList, object);
            itemBinding.executePendingBindings();
        }


    }
}
