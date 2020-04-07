package com.blongho.householdexpenses.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.model.Item;

import java.util.List;

public class ItemViewModel extends AndroidViewModel {

    private ItemRepository repository;
    private final MutableLiveData<Item> selectedItem = new MutableLiveData<>();
    private MutableLiveData<Item> editableItem = new MutableLiveData<>();

    public ItemViewModel(Application application) {
        super(application);
        repository = new ItemRepository(application);
        getAll();
    }


    public LiveData<List<Item>> getLiveData() {
        return repository.getAll();
    }

    public void delete(final Item item) {
        repository.delete(item);
    }

    public void update(final Item item) {
        repository.update(item);
    }

    public void deleteAll() {
        repository.deleteAllNotes();
    }

    public void insert(final Item item) {
        repository.insert(item);
    }

    public LiveData<List<Item>> getAll() {
        return repository.getAll();
    }

    public Item getItemById(final int itemId) {
        return repository.selectById(itemId);
    }

    public Item getItemByName(final String name) {
        return repository.selectByName(name);
    }

    public int count() {
        return repository.count();
    }

    public LiveData<Item> getSelectedItem() {
        return selectedItem;
    }

    public void select(final Item item) {
        selectedItem.setValue(item);
    }

    public MutableLiveData<Item> getEditableItem() {
        return editableItem;
    }

    public LiveData<List<Item>> getItemsFromCategory(final String category) {
        return repository.selectByCategory(category);
    }
}