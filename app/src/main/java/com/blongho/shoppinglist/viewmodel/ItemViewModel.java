package com.blongho.shoppinglist.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.blongho.shoppinglist.database.ItemRepository;
import com.blongho.shoppinglist.model.Item;

import java.util.List;

public class ItemViewModel extends AndroidViewModel {

    private static final String TAG = "ItemViewModel";
    private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
    private final ItemRepository repository;
    private final MutableLiveData<Item> editableItem = new MutableLiveData<>();
    private final LiveData<List<Item>> allItems;

    public ItemViewModel(Application application) {
        super(application);
        repository = new ItemRepository(application);
        allItems = repository.getAll();
    }


    public LiveData<List<Item>> getAllItems() {
        return allItems;
    }

    public void delete(final Item item) {
        repository.delete(item);
    }

    public void update(final Item items) {
        repository.update(items);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public void insert(final Item item) {
        repository.insert(item);

    }

    public Item getItemById(final int itemId) {
        return repository.findById(itemId);
    }

    public Item getItemByName(final String name) {
        return repository.findByName(name);
    }

    public LiveData<Long> count() {
        return repository.count();
    }

    public LiveData<Item> getSelectedItem() {
        return selectedItem;
    }

    public void setSelectedItem(final Item item) {
        selectedItem.setValue(item);
    }

    public MutableLiveData<Item> getEditableItem() {
        editableItem.setValue(new Item());
        return editableItem;
    }

    public void setEditableItem(Item item) {
        this.editableItem.setValue(item);
    }

}