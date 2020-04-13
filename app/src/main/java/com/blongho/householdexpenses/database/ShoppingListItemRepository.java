package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.ShoppingListItemJointTable;
import java.util.List;

public class ShoppingListItemRepository {

  private final ShoppingListCrossReferenceDao dao;

  public ShoppingListItemRepository(Application application) {
    dao = AppDatabase.getInstance(application).shoppingListCrossReferenceDao();
  }

  public void insert(ShoppingListItemJointTable... itemCrossRef) {
    new InsertAsync(dao).execute(itemCrossRef);
  }

  public void update(ShoppingListItemJointTable... itemCrossRef) {
    new UpdateAsync(dao).execute(itemCrossRef);
  }

  public void delete(ShoppingListItemJointTable... itemCrossRefs) {
    new DeleteAsync(dao).execute(itemCrossRefs);
  }

  public void deleteAll() {
    new DeleteAllAsync(dao).execute();
  }

  public LiveData<List<ShoppingListItemJointTable>> getAll() {
    return dao.getAll();
  }

  private static class InsertAsync extends AsyncTask<ShoppingListItemJointTable, Void, Void> {

    private final ShoppingListCrossReferenceDao referenceDao;

    private InsertAsync(
        final ShoppingListCrossReferenceDao referenceDao) {
      this.referenceDao = referenceDao;
    }

    @Override
    protected Void doInBackground(final ShoppingListItemJointTable... itemCrossRefs) {
      referenceDao.insert(itemCrossRefs);
      return null;
    }
  }

  private static class UpdateAsync extends AsyncTask<ShoppingListItemJointTable, Void, Void> {

    private final ShoppingListCrossReferenceDao referenceDao;

    private UpdateAsync(
        final ShoppingListCrossReferenceDao referenceDao) {
      this.referenceDao = referenceDao;
    }

    @Override
    protected Void doInBackground(final ShoppingListItemJointTable... itemCrossRefs) {
      referenceDao.update(itemCrossRefs);
      return null;
    }
  }

  private static class DeleteAsync extends AsyncTask<ShoppingListItemJointTable, Void, Void> {

    private final ShoppingListCrossReferenceDao referenceDao;

    private DeleteAsync(
        final ShoppingListCrossReferenceDao referenceDao) {
      this.referenceDao = referenceDao;
    }

    @Override
    protected Void doInBackground(final ShoppingListItemJointTable... itemCrossRefs) {
      referenceDao.delete(itemCrossRefs);
      return null;
    }
  }

  private static class DeleteAllAsync extends AsyncTask<Void, Void, Void> {

    private final ShoppingListCrossReferenceDao referenceDao;

    private DeleteAllAsync(
        final ShoppingListCrossReferenceDao referenceDao) {
      this.referenceDao = referenceDao;
    }

    @Override
    protected Void doInBackground(final Void... voids) {
      referenceDao.deleteAll();
      return null;
    }
  }


}
