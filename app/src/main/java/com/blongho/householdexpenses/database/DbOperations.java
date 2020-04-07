package com.blongho.householdexpenses.database;

import androidx.lifecycle.LiveData;

import java.util.List;

public interface DbOperations<T> {

    void insert(T... ts);

    void update(T... ts);

    void delete(T... ts);

    T selectItemById(final int id);

    void deleteAll();

    LiveData<List<T>> getItemsWithAttribute(final String attribute);

    LiveData<List<T>> getAll();
}
