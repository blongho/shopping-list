package com.blongho.shoppinglist.database.local;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AppLogger;

import java.util.List;
import java.util.concurrent.ExecutionException;

public class ItemRepository {

    private static final String TAG = "ItemRepository";
    private final ItemDao itemDao;
    private final Application app;
    private final LiveData<List<Item>> allItems;

    public ItemRepository(Application application) {
        itemDao = AppDatabase.getInstance(application).itemDao();
        allItems = itemDao.getAll();
        this.app = application;
    }

    public void insert(final Item... items) {
        new InsertItemAsyncTask(itemDao).execute(items);
        DatabaseUpdateService.updateItemCategory(app, items[0]);
    }

    public void update(final Item... items) {
        new UpdateItemAsyncTask(itemDao).execute(items);
    }

    public void delete(final Item... items) {
        new DeleteItemAsyncTask(itemDao).execute(items);
    }

    public Item selectById(final int itemId) {
        Item item = null;
        try {
            item = new SelectAsyncById(itemDao).execute(itemId).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectById: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectById: not good");
        }
        return item;
    }

    LiveData<List<Item>> getAllNotBought() {
        return itemDao.getAllNotBought();
    }

    public Item selectByName(final String itemName) {
        Item item = null;
        try {
            item = new SelectAsyncByName(itemDao).execute(itemName).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectByName: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectByName: not good");
        }
        return item;
    }

    public void deleteAllNotes() {
        new DeleteAllItemAsyncTask(itemDao).execute();
    }

    public LiveData<List<Item>> getAll() {
        return allItems;
    }

    public List<String> selectItemNamesInCategory(final String category) {
        List<String> names = null;
        try {
            names = new SelectItemNamesInCategoryAsyncTask(itemDao).execute(category).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectItemNamesInCategory: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectItemNamesInCategory: not good");
        }
        return names;
    }

    public Long count() {
        long counter = 0;
        try {
            counter = new CountItemsAsync(itemDao).execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "count: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "count: not good");
        }
        return counter;
    }

    public List<Item> selectByCategory(final String category) {
        List<Item> items = null;
        try {
            items = new SelectItemByCategoryAsyncTask(itemDao).execute(category).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectByCategory: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "selectByCategory: not good");
        }
        return items;
    }

    public long getItemId(final String itemName) {
        long id = 0;
        try {
            id = new GetItemIdAsync(itemDao).execute(itemName).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "getItemId: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            AppLogger.error(TAG, "getItemId: not good");
        }
        return id;
    }

    // ================================= ASYNC TASKS ===============================
    private static class InsertItemAsyncTask extends AsyncTask<Item, Void, Void> {

        private final ItemDao dao;

        private InsertItemAsyncTask(ItemDao ItemDao) {
            this.dao = ItemDao;
        }

        @Override
        protected Void doInBackground(final Item... items) {
            dao.insert(items);
            return null;
        }
    }

    private static class UpdateItemAsyncTask extends AsyncTask<Item, Void, Void> {

        private final ItemDao itemDao;

        private UpdateItemAsyncTask(ItemDao itemDao) {
            this.itemDao = itemDao;
        }

        @Override
        protected Void doInBackground(final Item... items) {
            itemDao.update(items);
            return null;
        }
    }

    private static class DeleteItemAsyncTask extends AsyncTask<Item, Void, Void> {

        private final ItemDao itemDao;

        private DeleteItemAsyncTask(ItemDao itemDao) {
            this.itemDao = itemDao;
        }

        @Override
        protected Void doInBackground(Item... items) {
            itemDao.delete(items);
            return null;
        }
    }

    private static class DeleteAllItemAsyncTask extends AsyncTask<Void, Void, Void> {

        private final ItemDao itemDao;

        private DeleteAllItemAsyncTask(ItemDao itemDao) {
            this.itemDao = itemDao;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            itemDao.deleteAll();
            return null;
        }
    }

    private static class SelectAsyncById extends AsyncTask<Integer, Void, Item> {

        private final ItemDao itemDao;

        private SelectAsyncById(final ItemDao itemDao) {
            this.itemDao = itemDao;
        }

        @Override
        protected Item doInBackground(final Integer... integers) {
            final long compat = Long.parseLong(integers[0] + "");
            return itemDao.selectById(compat);
        }
    }

    private static class SelectAsyncByName extends AsyncTask<String, Void, Item> {

        private final ItemDao itemDao;

        private SelectAsyncByName(final ItemDao itemDao) {
            this.itemDao = itemDao;
        }

        @Override
        protected Item doInBackground(final String... strings) {
            return itemDao.selectByName(strings[0]);
        }
    }

    private static class CountItemsAsync extends AsyncTask<Void, Void, Long> {

        private final ItemDao itemDao;

        private CountItemsAsync(final ItemDao dao) {
            this.itemDao = dao;
        }

        @Override
        protected Long doInBackground(final Void... voids) {
            return itemDao.count();
        }
    }

    private static class SelectItemByCategoryAsyncTask extends AsyncTask<String, Void, List<Item>> {

        private final ItemDao itemDao;

        private SelectItemByCategoryAsyncTask(
                final ItemDao itemDao) {
            this.itemDao = itemDao;
        }


        @Override
        protected List<Item> doInBackground(final String... strings) {
            return itemDao.getItemsFromCategory(strings[0].toLowerCase());
        }
    }

    private static class SelectItemNamesInCategoryAsyncTask extends
            AsyncTask<String, Void, List<String>> {

        private final ItemDao dao;

        private SelectItemNamesInCategoryAsyncTask(
                final ItemDao dao) {
            this.dao = dao;
        }

        @Override
        protected List<String> doInBackground(final String... strings) {
            return dao.getItemNamesInCategory(strings[0].toLowerCase());
        }
    }

    private static class GetItemIdAsync extends AsyncTask<String, Void, Long> {

        private final ItemDao dao;

        private GetItemIdAsync(final ItemDao dao) {
            this.dao = dao;
        }

        @Override
        protected Long doInBackground(final String... strings) {
            return dao.getItemId(strings[0].toLowerCase());
        }
    }
}
