package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;

import java.util.List;
import java.util.concurrent.ExecutionException;

public class ShoppingListRepository {

    private static final String TAG = "ShoppingListRepository";
    private final ShoppingListDao dao;

    public ShoppingListRepository(Application application) {
        this.dao = AppDatabase.getInstance(application).shoppingListDao();
        getAll();
    }

    public void insert(final ShoppingList... shoppingLists) {
        new InsertShoppingListAsync(dao).execute(shoppingLists);
    }

    public void update(final ShoppingList... shoppingLists) {
        new UpdateShoppingListAsync(dao).execute(shoppingLists);
    }

    public void delete(final ShoppingList... shoppingLists) {
        new DeleteShoppingListAsync(dao).execute(shoppingLists);
    }

    public void deleteAll() {
        new DeleteAllShoppingListAsync(dao).execute();
    }

    public LiveData<List<ShoppingList>> getAll() {
        return dao.getAll();
    }

    public long count() {
        try {
            return new CountShoppingListAsync(dao).execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "count: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "count: not good");
        }
        return 0L;
    }

    public ShoppingList selectById(final long id) {
        try {
            return new SelectShoppingListByIdAsync(dao).execute(id).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectById: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectById: not good");
        }
        return null;
    }

    public ShoppingList selectByName(final String name) {
        try {
            return new SelectShoppingListByName(dao).execute(name).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByName: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByName: not good");
        }
        return null;
    }

    public List<Item> getItemsInShoppingList(final long id) {
        try {
            return new ItemsInShoppingListAsync(dao).execute(id).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "getItemsInShoppingList: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "getItemsInShoppingList: not good");
        }
        return null;
    }

    public long getShoppingListId(final String listName) {
        try {
            return new ShoppingListIdFromName(dao).execute(listName).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "getShoppingListId: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "getShoppingListId: not good");
        }
        return 0L;
    }

    public ShoppingList getCurrentShoppingList() {
        try {
            return new CurrentShoppingListAsync(dao).execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "getCurrentShoppingList:  not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "getCurrentShoppingList:  not good");
        }
        return null;
    }

    public List<ShoppingList> getUserShoppingLists(final long userId) {
        try {
            return new ShoppingListsByUser(dao).execute(userId).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "getUserShoppingLists: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "getUserShoppingLists: not good");
        }
        return null;
    }

    // ================================== ASYNC TASKS ==============================
    private static class InsertShoppingListAsync extends AsyncTask<ShoppingList, Void, Void> {

        private final ShoppingListDao dao;

        private InsertShoppingListAsync(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Void doInBackground(final ShoppingList... shoppingLists) {
            dao.insert(shoppingLists);
            return null;
        }
    }

    private static class UpdateShoppingListAsync extends AsyncTask<ShoppingList, Void, Void> {

        private final ShoppingListDao dao;

        private UpdateShoppingListAsync(
                final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Void doInBackground(final ShoppingList... shoppingLists) {
            dao.update(shoppingLists);
            return null;
        }
    }

    private static class DeleteShoppingListAsync extends AsyncTask<ShoppingList, Void, Void> {

        private final ShoppingListDao dao;

        private DeleteShoppingListAsync(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Void doInBackground(final ShoppingList... shoppingLists) {
            dao.delete(shoppingLists);
            return null;
        }
    }

    private static class DeleteAllShoppingListAsync extends AsyncTask<Void, Void, Void> {

        private final ShoppingListDao dao;

        private DeleteAllShoppingListAsync(
                final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Void doInBackground(final Void... voids) {
            dao.deleteAll();
            return null;
        }
    }

    private static class CountShoppingListAsync extends AsyncTask<Void, Void, Long> {

        private final ShoppingListDao dao;

        private CountShoppingListAsync(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Long doInBackground(final Void... voids) {
            return dao.count();
        }
    }

    private static class SelectShoppingListByIdAsync extends AsyncTask<Long, Void, ShoppingList> {

        private final ShoppingListDao dao;

        private SelectShoppingListByIdAsync(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected ShoppingList doInBackground(final Long... longs) {
            return dao.selectById(longs[0]);
        }
    }


    private static class SelectShoppingListByName extends AsyncTask<String, Void, ShoppingList> {

        private final ShoppingListDao dao;

        private SelectShoppingListByName(
                final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected ShoppingList doInBackground(final String... strings) {
            return dao.selectByName(strings[0].toLowerCase());
        }
    }

    private static class ItemsInShoppingListAsync extends AsyncTask<Long, Void, List<Item>> {

        private final ShoppingListDao dao;

        private ItemsInShoppingListAsync(
                final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected List<Item> doInBackground(final Long... longs) {
            return dao.getItemsInShoppingList(longs[0]);
        }
    }

    private static class ShoppingListIdFromName extends AsyncTask<String, Void, Long> {

        private final ShoppingListDao dao;

        private ShoppingListIdFromName(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected Long doInBackground(final String... strings) {
            return dao.getShoppingListId(strings[0].toLowerCase());
        }
    }

    private static class CurrentShoppingListAsync extends AsyncTask<Void, Void, ShoppingList> {

        private final ShoppingListDao dao;

        private CurrentShoppingListAsync(
                final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected ShoppingList doInBackground(final Void... voids) {
            return dao.currentShoppingList();
        }
    }

    private static class ShoppingListsByUser extends AsyncTask<Long, Void, List<ShoppingList>> {
        private final ShoppingListDao dao;

        private ShoppingListsByUser(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected List<ShoppingList> doInBackground(final Long... longs) {
            return dao.getUserShoppingLists(longs[0]);
        }
    }
}
