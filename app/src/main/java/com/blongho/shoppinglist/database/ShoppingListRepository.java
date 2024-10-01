package com.blongho.shoppinglist.database;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;

import java.util.Date;
import java.util.List;

public class ShoppingListRepository extends BaseRepository<ShoppingList> {
    public ShoppingListRepository(Context context) {
        super(context);
    }

    @Override
    public void insert(ShoppingList shoppingList) {

    }

    @Override
    public ShoppingList update(ShoppingList shoppingList) {

        shoppingList.setUpdatedAt(new Date());
        return shoppingList;
    }

    @Override
    public void delete(ShoppingList shoppingList) {

    }

    @Override
    public ShoppingList findById(int id) {
        return null;
    }

    @Override
    public ShoppingList findByName(String name) {
        return null;
    }

    @Override
    public LiveData<List<ShoppingList>> getAll() {
        return null;
    }

    @Override
    public void deleteAll() {

    }

    @Override
    public LiveData<Long> count() {
        return null;
    }

    public List<ShoppingList> getShoppingListsByUserId(final long userId){
        return null;
    }

    public LiveData<List<Item>> itemsInCurrentList(final long listId) {
        return null;
    }
}
