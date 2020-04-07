package com.blongho.householdexpenses.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.blongho.householdexpenses.database.DbOperations;
import com.blongho.householdexpenses.model.User;

import java.util.List;

public class UserViewModel extends AndroidViewModel implements DbOperations<User> {
    public UserViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void insert(User... users) {

    }

    @Override
    public void update(User... users) {

    }

    @Override
    public void delete(User... users) {

    }

    @Override
    public User selectItemById(int id) {
        return null;
    }

    @Override
    public void deleteAll() {

    }

    @Override
    public LiveData<List<User>> getItemsWithAttribute(String attribute) {
        return null;
    }

    @Override
    public LiveData<List<User>> getAll() {
        return null;
    }
}
