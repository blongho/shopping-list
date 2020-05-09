package com.blongho.householdexpenses.database.local;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.ItemCategory;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ItemCategoryRepository {

  private final ItemCategoryDao dao;

  public ItemCategoryRepository(Application application) {
    dao = AppDatabase.getInstance(application).itemCategoryDao();
    getAll();
    categories();
  }

  public void insert(final ItemCategory... categories) {
    new InsertAsync(dao).execute(categories);
  }

  public void update(final ItemCategory... categories) {
    new UpdateAsync(dao).execute();
  }

  public void delete(final ItemCategory... categories) {
    new DeleteAsync(dao).execute();
  }

  public void deleteAll() {
    new DeleteAllAsync(dao).execute();
  }

  public ItemCategory selectById(final int id) {
    ItemCategory itemCategory = null;
    try {
      itemCategory = new SelectByIdAsync(dao).execute(id).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    return itemCategory;
  }

  public ItemCategory selectByName(final String category) {
    ItemCategory itemCategory = null;
    try {
      itemCategory = new SelectByNameAsync(dao).execute(category).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    return itemCategory;
  }

  public LiveData<List<ItemCategory>> getAll() {
    return dao.getAll();
  }

  public LiveData<List<String>> categories() {
    return dao.categories();
  }

  public long count() {
    long counter = 0;
    try {
      counter = new CountAsync(dao).execute().get();
    } catch (ExecutionException e) {
      e.printStackTrace();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    return counter;
  }

  /////////       ASYNC TASKS FOR DB OPERATIONS ///
  private static class CountAsync extends AsyncTask<Void, Void, Long> {

    private final ItemCategoryDao dao;

    private CountAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected Long doInBackground(final Void... voids) {
      return dao.count();
    }
  }

  private static class SelectByNameAsync extends AsyncTask<String, Void, ItemCategory> {

    private final ItemCategoryDao dao;

    private SelectByNameAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected ItemCategory doInBackground(final String... strings) {
      return dao.selectByName(strings[0].toLowerCase());
    }
  }

  private static class SelectByIdAsync extends AsyncTask<Integer, Void, ItemCategory> {

    private final ItemCategoryDao dao;

    private SelectByIdAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected ItemCategory doInBackground(final Integer... integers) {
      final long correct = Long.parseLong(integers[0] + "");
      return dao.selectById(correct);
    }
  }

  private static class UpdateAsync extends AsyncTask<ItemCategory, Void, Void> {

    private final ItemCategoryDao dao;

    private UpdateAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final ItemCategory... categories) {
      dao.update(categories);
      return null;
    }
  }

  private static class InsertAsync extends AsyncTask<ItemCategory, Void, Void> {

    private final ItemCategoryDao dao;

    private InsertAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final ItemCategory... categories) {
      dao.insert(categories);
      return null;
    }
  }

  private static class DeleteAsync extends AsyncTask<ItemCategory, Void, Void> {

    private final ItemCategoryDao dao;

    private DeleteAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final ItemCategory... categories) {
      dao.delete(categories);
      return null;
    }
  }

  private static class DeleteAllAsync extends AsyncTask<Void, Void, Void> {

    private final ItemCategoryDao dao;

    private DeleteAllAsync(final ItemCategoryDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final Void... voids) {
      dao.deleteAll();
      return null;
    }
  }
}
