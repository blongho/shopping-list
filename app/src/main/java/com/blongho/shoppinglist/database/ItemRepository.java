package com.blongho.shoppinglist.database;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.Item;

import java.util.List;

public class ItemRepository extends BaseRepository<Item> {
    public ItemRepository(Context context) {
        super(context);
    }

    @Override
    public void insert(Item item) {

    }

    @Override
    public Item update(Item item) {
        return null;
    }

    @Override
    public void delete(Item item) {

    }

    @Override
    public Item findById(int id) {
        return null;
    }

    @Override
    public Item findByName(String name) {
        return null;
    }

    @Override
    public LiveData<List<Item>> getAll() {
        return null;
    }

    @Override
    public void deleteAll() {

    }

    @Override
        public LiveData<Long> count() {
        return null;
    }
}
