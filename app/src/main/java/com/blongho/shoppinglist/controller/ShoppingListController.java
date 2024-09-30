package com.blongho.shoppinglist.controller;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;

import java.util.List;

public class ShoppingListController {

    private final ShoppingListViewModel listViewModel;

    public ShoppingListController(final ShoppingListViewModel listViewModel) {
        this.listViewModel = listViewModel;
    }

    public boolean isValid(final String shoppingListName) {
        final ShoppingList list = listViewModel.selectByName(shoppingListName);
        return list == null;
    }


    public boolean isValid(final ShoppingList list) {
        return listViewModel.selectByName(list.getName()) == null;
    }

    public boolean isDuplicateItem(final String itemName, final long listId) {
        final ShoppingList list = listViewModel.selectById(listId);
        final List<Item> items = list.getItems();
        return Stream.of(items).anyMatch(item -> item.getName().equalsIgnoreCase(itemName));
    }

    public boolean isDuplicateItem(final String itemName, final String listName) {
        final ShoppingList list = listViewModel.selectByName(listName);
        final List<Item> items = list.getItems();
        return Stream.of(items)
                .anyMatch(item -> item.getName().trim().equalsIgnoreCase(itemName.trim()));
    }
}
