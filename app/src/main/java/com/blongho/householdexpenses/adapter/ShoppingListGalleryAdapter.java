package com.blongho.householdexpenses.adapter;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DiffUtil.ItemCallback;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.householdexpenses.BR;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListGalleryAdapter.ShoppingListViewHolder;
import com.blongho.householdexpenses.databinding.LayoutShoppingListGalleryItemBinding;
import com.blongho.householdexpenses.model.ShoppingList;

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

  public ShoppingListGalleryAdapter() {
    super(diffCallback);
  }

  private OnShoppingListMenuItemClicked listener;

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
      popupMenu.getMenuInflater().inflate(R.menu.menu_shopping_list, popupMenu.getMenu());
      popupMenu.setOnMenuItemClickListener(item -> {
        listener.onMenuSelected(list, item);
        return true;
      });
      popupMenu.show();
    });
  }

  public void setListener(
      final OnShoppingListMenuItemClicked listener) {
    this.listener = listener;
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

  public interface OnShoppingListMenuItemClicked {

    void onMenuSelected(final ShoppingList shoppingList, final MenuItem item);
  }
}
