package com.blongho.shoppinglist.database.local;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.annimon.stream.Stream;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;

import java.util.ArrayList;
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

    public LiveData<List<Item>> itemsInCurrentList(final long listId) {
        return dao.itemsInCurrentList(listId);
    }

    public LiveData<List<ShoppingList>> getAll() {
        MutableLiveData<List<ShoppingList>> mutableLiveData = new MutableLiveData<>();
        LiveData<List<ShoppingList>> listLiveData = dao.getAll();
        List<ShoppingList> shoppingLists = new ArrayList<>();
        if (listLiveData.getValue() != null) {
            shoppingLists = listLiveData.getValue();
            for (final ShoppingList shoppingList : shoppingLists) {
                getItemsAndCost(shoppingList);
            }
        }
        mutableLiveData.setValue(shoppingLists);

        return mutableLiveData;
    }

    public LiveData<Long> count() {
        return dao.count();
    }

    public ShoppingList selectById(final long id) {
        ShoppingList shoppingList = null;
        try {
            shoppingList = new SelectShoppingListByIdAsync(dao).execute(id).get();
            getItemsAndCost(shoppingList);
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectById: not good");
        }
        return shoppingList;
    }

    public ShoppingList selectByName(final String name) {
        ShoppingList shoppingList = null;
        try {
            shoppingList = new SelectShoppingListByName(dao).execute(name).get();
            getItemsAndCost(shoppingList);
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectByName: not good");
        }
        return shoppingList;
    }

    private List<Item> getItemsInShoppingList(final long id) {
        List<Item> items = null;
        try {
            items = new ItemsInShoppingListAsync(dao).execute(id).get();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "getItemsInShoppingList: not good");
        }
        return items;
    }

    public long getShoppingListId(final String listName) {
        long id = 0;
        try {
            id = new ShoppingListIdFromName(dao).execute(listName).get();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "getShoppingListId: not good");
        }
        return id;
    }


    public List<ShoppingList> getShoppingListsByUserId(final long userId) {
        List<ShoppingList> list = null;
        try {
            list = new ShoppingListByUserId(dao).execute(userId).get();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "getShoppingListsByUserId: not good");
        }
        if (list != null) {
            Stream.of(list).forEach(this::getItemsAndCost);
        }
        return list;
    }

    private void getItemsAndCost(final ShoppingList list) {
        if (list != null) {
            final List<Item> items = getItemsInShoppingList(list.getId());
            list.setItems(items);
            list.setItemCount(items.size());
            list.setCost(Stream.of(items)
                    .mapToDouble(Item::getCost).sum());
            final int completedItems = (int) Stream.of(items).filter(Item::isBought).count();
            list.setCompletedItems(completedItems);
        }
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

    private static class ShoppingListByUserId extends AsyncTask<Long, Void, List<ShoppingList>> {

        private final ShoppingListDao dao;

        private ShoppingListByUserId(final ShoppingListDao dao) {
            this.dao = dao;
        }

        @Override
        protected List<ShoppingList> doInBackground(final Long... longs) {
            return dao.getUserShoppingLists(longs[0]);
        }
    }
}
