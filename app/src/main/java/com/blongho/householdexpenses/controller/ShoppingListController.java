package com.blongho.householdexpenses.controller;

import com.annimon.stream.Stream;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;

import java.util.List;

public class ShoppingListController {
    private final ShoppingListViewModel listViewModel;

    public ShoppingListController(final ShoppingListViewModel listViewModel) {
        this.listViewModel = listViewModel;
    }

    public boolean isValid(final String shoppingListName) {
        final ShoppingList list = listViewModel.selectByName(shoppingListName);
        return list != null;
    }


    public boolean isValid(final ShoppingList list) {
        return listViewModel.selectByName(list.getName()) != null;
    }

    public boolean isDuplicateItem(final String itemName, final long listId) {
        final List<Item> itemList = listViewModel.getItemsInShoppingList(listId);
        return Stream.of(itemList).anyMatch(item -> item.getName().trim().equalsIgnoreCase(itemName.trim()));
    }
}
