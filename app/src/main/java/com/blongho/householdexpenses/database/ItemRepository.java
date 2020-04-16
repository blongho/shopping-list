package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.blongho.householdexpenses.model.Item;

import java.util.List;
import java.util.concurrent.ExecutionException;

public class ItemRepository {

    private static final String TAG = "ItemRepository";
    private final ItemDao itemDao;
    private LiveData<List<Item>> allItems;

    public ItemRepository(Application application) {
        itemDao = AppDatabase.getInstance(application).itemDao();
        allItems = itemDao.getAll();
    }

    public void insert(final Item... items) {
        new InsertItemAsyncTask(itemDao).execute(items);
    }

    public void update(final Item... items) {
        new UpdateItemAsyncTask(itemDao).execute(items);
    }

    public void delete(final Item... items) {
        new DeleteItemAsyncTask(itemDao).execute(items);
    }

    public Item selectById(final int itemId) {
        try {
            return new SelectAsyncById(itemDao).execute(itemId).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectById: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectById: not good");
        }
        return null;
    }

    public Item selectByName(final String itemName) {
        try {
            return new SelectAsyncByName(itemDao).execute(itemName).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByName: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByName: not good");
        }
        return null;
    }

    public void deleteAllNotes() {
        new DeleteAllItemAsyncTask(itemDao).execute();
    }

    public LiveData<List<Item>> getAll() {
        return allItems;
    }

    public List<String> selectItemNamesInCategory(final String category) {
        try {
            return new SelectItemNamesInCategoryAsyncTask(itemDao).execute(category).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectItemNamesInCategory: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectItemNamesInCategory: not good");
        }
        return null;
    }

    public Long count() {
        try {
            return new CountItemsAsync(itemDao).execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "count: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "count: not good");
        }
        return 0L;
    }

    public List<Item> selectByCategory(final String category) {
        try {
            return new SelectItemByCategoryAsyncTask(itemDao).execute(category).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByCategory: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "selectByCategory: not good");
        }
        return null;
    }

    public long getItemId(final String itemName) {
        try {
            return new GetItemIdAsync(itemDao).execute(itemName).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
            Log.e(TAG, "getItemId: not good");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Log.e(TAG, "getItemId: not good");
        }
        return 0L;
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
