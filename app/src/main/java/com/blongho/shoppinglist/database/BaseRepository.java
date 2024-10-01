package com.blongho.shoppinglist.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.keymanager.APITokenManager;

import java.util.List;


public abstract class BaseRepository<T> {

    private ApiResponse apiResponse;

    private final APITokenManager manager;

    public BaseRepository(final Context context) {
        manager = new APITokenManager(context);
    }

    public final String retrieveToken() {
        return manager.getToken();
    }

    // update the api token in the shared preferences
    public final void updateToken(final String token) {
        manager.saveToken(token);
    }

    /**
     * Perform the create logic here
     *
     * @param t
     */
    public abstract void insert(final T t);

    /**
     * Update the
     *
     * @param t
     */
    public abstract T update(final T t);

    /**
     * Delete the {@param t}
     *
     * @param t
     */
    public abstract void delete(final T t);

    /**
     * Get on of the {@param T} using its id
     *
     * @param id the id of the object
     */
    public abstract T findById(final int id);


    public abstract T findByName(final String name);

    public abstract LiveData<List<T>> getAll();

    public abstract void deleteAll();

    public abstract LiveData<Long> count();

    public void setApiResponse(final @NonNull ApiResponse response) {
        apiResponse = response;
    }
}
