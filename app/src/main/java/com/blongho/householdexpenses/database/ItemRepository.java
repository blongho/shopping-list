package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.Item;
import java.util.List;

public class ItemRepository {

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

  public void deleteAllNotes() {
    new DeleteAllNoteAsyncTask(itemDao).execute();
  }

  public LiveData<List<Item>> getAll() {
    return allNotes;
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

}
