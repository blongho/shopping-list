package com.blongho.shoppinglist.util;

import android.os.Bundle;
import android.view.View;

import androidx.navigation.Navigation;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ShoppingListManager {

    private static final String TAG = "ShoppingListManager";
    private final ShoppingListViewModel listViewModel;
    private final View view;
    private ItemViewModel itemViewModel;

    public ShoppingListManager(final ShoppingListViewModel listViewModel, final View view) {
        this.listViewModel = listViewModel;
        this.view = view;
    }

    public void setItemViewModel(final ItemViewModel itemViewModel) {
        this.itemViewModel = itemViewModel;
    }

    public void renameList(ShoppingList shoppingList) {
        final Bundle edit_bundle = new Bundle();
        edit_bundle.putString("command", "edit");
        edit_bundle.putString("list", shoppingList.getName());
        listViewModel.setCurrentList(shoppingList);
        Navigation.findNavController(view)
                .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
        AppLogger.info(TAG, "Editing " + shoppingList.getName());
    }


    public void deleteAllItemsInList(final ShoppingList shoppingList) {
        List<Item> items = shoppingList.getItems();
        Stream.of(items).forEach(
                item -> {
                    item.setDeleted(true);
                    itemViewModel.update(item);
                }
        );
    }

    public void markAllItemsInListAsComplete(final ShoppingList shoppingList) {
        List<Item> items = shoppingList.getItems();
        Stream.of(items).forEach(
                item -> {
                    item.setBought(true);
                    itemViewModel.update(item);
                }
        );
    }

    public void deleteList(final ShoppingList shoppingList) {
        shoppingList.setDeleted(true);
        listViewModel.update(shoppingList);
        Snackbar.make(view, shoppingList.getName() + " deleted", Snackbar.LENGTH_LONG)
                .setAction(view.getContext().getString(R.string.undo), v -> {
                    shoppingList.setDeleted(false);
                    listViewModel.update(shoppingList);
                });
        AppLogger.info(TAG, shoppingList.getName() + " deleted ");

    }

    public void reuse(final ShoppingList shoppingList) {
        final ShoppingList copy = new ShoppingList(shoppingList.getName() + "_" + listViewModel.count(),
                shoppingList.getUserId());
        listViewModel.insert(copy);
        final List<Item> items = shoppingList.getItems();
        for (final Item item : items) {
            Item it = new Item(item.getName(), item.getCategory(), false, item.getCost());
            it.setDescription(item.getDescription());
            itemViewModel.insert(it);
            DatabaseUpdateService
                    .insert(itemViewModel.getApplication(), copy.getName(), itemViewModel.getItemByName(it.getName()).getName());
        }
        listViewModel.update(copy);
        listViewModel.setCurrentList(copy);
        Bundle bundle = new Bundle();
        bundle.putString("label", copy.getName());
        Navigation.findNavController(view)
                .navigate(R.id.action_global_navigation_shoppinglist_gallery_details, bundle);
        AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
    }
}
