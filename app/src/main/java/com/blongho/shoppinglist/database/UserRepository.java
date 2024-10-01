package com.blongho.shoppinglist.database;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.POST;

public final class UserRepository extends BaseRepository<User> {

    public UserRepository(Context context) {
        super(context);
    }

    @POST("register")
    public void register(final User user) {

    }

    @POST("login")
    public void login(final String email, final String password) {

    }

    @Override

    public void insert(User user) {

    }

    @Override
    public User update(User user) {
        return null;
    }

    @Override
    public void delete(User user) {

    }

    @Override
    public User findById(int id) {
        return null;
    }

    @Override
    public User findByName(String name) {
        return null;
    }

    @Override
    public LiveData<List<User>> getAll() {
        return null;
    }

    @Override
    public void deleteAll() {

    }

    @Override
    public LiveData<Long> count() {
        return null;
    }

    public List<ShoppingList> getShoppingLists(final int userId){
        return null;
    }

    public LiveData<User> getCurrentUser(){
        return null;
    }
    public interface ApiService {

        @POST("users")
        Call<Object> getUserData();  // Endpoint that requires authentication
    }
}
