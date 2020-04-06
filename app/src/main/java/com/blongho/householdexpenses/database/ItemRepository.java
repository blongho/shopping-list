package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.AppUtils;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ItemRepository {

  private static final String TAG = "ItemRepository";
  private ItemDao itemDao;
  private LiveData<List<Item>> allNotes;

  public ItemRepository(Application application) {
    ItemDatabase database = ItemDatabase.getInstance(application);
    itemDao = database.itemDao();
    allNotes = itemDao.getAll();
  }

  public void insert(final Item... items) {
    new InsertNoteAsyncTask(itemDao).execute(items);
  }

  public void update(final Item... items) {
    new UpdateNoteAsyncTask(itemDao).execute(items);
  }

  public void delete(final Item... items) {
    new DeleteNoteAsyncTask(itemDao).execute(items);
  }

  public Item selectById(final int itemId) {
    try {
      return new SelectAsyncById(itemDao).execute(itemId).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    }
    return new Item();
  }

  public Item selectByName(final String itemName) {
    try {
      return new SelectAsyncByName(itemDao).execute(itemName).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    }
    return new Item();
  }

  public void deleteAllNotes() {
    new DeleteAllNoteAsyncTask(itemDao).execute();
  }

  public LiveData<List<Item>> getAll() {
    return allNotes;
  }

  public int count() {
    try {
      return new CountItemsAsync(itemDao).execute().get();
    } catch (ExecutionException e) {
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    } catch (InterruptedException e) {
      AppUtils.error(TAG, getClass().getName() + " " + e.getMessage());
    }
    return -1;
  }

  public LiveData<List<Item>> selectByCategory(final String category) {
    return itemDao.getItemsFromCategory(category);
  }

  private static class InsertNoteAsyncTask extends AsyncTask<Item, Void, Void> {

    private ItemDao dao;

    private InsertNoteAsyncTask(ItemDao ItemDao) {
      this.dao = ItemDao;
    }

    @Override
    protected Void doInBackground(final Item... items) {
      dao.insert(items);
      return null;
    }
  }

  private static class UpdateNoteAsyncTask extends AsyncTask<Item, Void, Void> {

    private ItemDao itemDao;

    private UpdateNoteAsyncTask(ItemDao itemDao) {
      this.itemDao = itemDao;
    }

    @Override
    protected Void doInBackground(final Item... items) {
      itemDao.update(items);
      return null;
    }
  }

  private static class DeleteNoteAsyncTask extends AsyncTask<Item, Void, Void> {

    private ItemDao itemDao;

    private DeleteNoteAsyncTask(ItemDao itemDao) {
      this.itemDao = itemDao;
    }

    @Override
    protected Void doInBackground(Item... items) {
      itemDao.delete(items);
      return null;
    }
  }

  private static class DeleteAllNoteAsyncTask extends AsyncTask<Void, Void, Void> {

    private ItemDao itemDao;

    private DeleteAllNoteAsyncTask(ItemDao itemDao) {
      this.itemDao = itemDao;
    }

    @Override
    protected Void doInBackground(Void... voids) {
      itemDao.deleteAll();
      return null;
    }
  }

  private static class SelectAsyncById extends AsyncTask<Integer, Void, Item> {

    private ItemDao itemDao;

    private SelectAsyncById(final ItemDao itemDao) {
      this.itemDao = itemDao;
    }

    @Override
    protected Item doInBackground(final Integer... integers) {
      return itemDao.selectById(integers[0]);
    }
  }

  private static class SelectAsyncByName extends AsyncTask<String, Void, Item> {

    private ItemDao itemDao;

    private SelectAsyncByName(final ItemDao itemDao) {
      this.itemDao = itemDao;
    }

    @Override
    protected Item doInBackground(final String... strings) {
      return itemDao.selectByName(strings[0]);
    }
  }

  private static class CountItemsAsync extends AsyncTask<Void, Void, Integer> {

    private ItemDao itemDao;

    private CountItemsAsync(final ItemDao dao) {
      this.itemDao = dao;
    }

    @Override
    protected Integer doInBackground(final Void... voids) {
      return itemDao.count();
    }
  }
}
