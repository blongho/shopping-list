package com.blongho.shoppinglist.util;

import android.view.View;

import androidx.navigation.Navigation;

import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;

public class ItemManager {

    private final ItemViewModel itemViewModel;
    private final View view;


    public ItemManager(final ItemViewModel itemViewModel, final View view) {
        this.itemViewModel = itemViewModel;
        this.view = view;
    }

    public void deleteItem(Item item) {
        item.setDeleted(true);
        itemViewModel.update(item);
    }

    public void markItemComplete(Item item) {
        item.setBought(true);
        itemViewModel.update(item);
    }

    public void editItem(Item item) {
        itemViewModel.setSelectedItem(item);
        Navigation.findNavController(view)
                .navigate(R.id.action_global_navigation_edit_item);
    }

    public void markItemUnComplete(final Item item) {
        item.setBought(false);
        itemViewModel.update(item);
    }
}
