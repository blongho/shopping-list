package com.blongho.householdexpenses.database;

import android.app.Application;
import android.os.AsyncTask;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.database.dao.UserDao;
import com.blongho.householdexpenses.model.User;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class UserRepository {

  private static final String TAG = "UserRepository";
  private final UserDao dao;

  public UserRepository(Application application) {
    this.dao = AppDatabase.getInstance(application).userDao();
    getAll();
  }

  public void insert(final User... users) {
    new AddUserAsyncTask(dao).execute(users);
  }

  public void update(final User... users) {
    new UpdateUserAsyncTask(dao).execute(users);
  }

  public void delete(final User... users) {
    new DeleteUserAsyncTask(dao).execute(users);
  }

  public User selectItemById(final int id) {
    try {
      return new SelectUserByIdAsyncTask(dao).execute(id).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      Log.e(TAG, "selectItemById: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      Log.e(TAG, "selectItemById: not good");
    }
    return new User();
  }

  public void deleteAll() {
    new DeleteAllUsersAsyncTask(dao).execute();
  }

  public User getItemsWithAttribute(final String attribute) {

    try {
      return new SelectUserByUserNameAsyncTask(dao).execute(attribute).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      Log.e(TAG, "getItemsWithAttribute: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      Log.e(TAG, "getItemsWithAttribute: not good");
    }
    return new User();
  }

  public LiveData<List<User>> getAll() {
    return dao.getAll();
  }


  // Async task for the User dao
  private static class AddUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final UserDao dao;

    private AddUserAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final User... users) {
      dao.insert(users);
      return null;
    }
  }

  private static class DeleteUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final UserDao dao;

    private DeleteUserAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final User... users) {
      dao.delete(users);
      return null;
    }
  }

  private static class UpdateUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final UserDao dao;

    private UpdateUserAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final User... users) {
      dao.update(users);
      return null;
    }
  }

  private static class DeleteAllUsersAsyncTask extends AsyncTask<Void, Void, Void> {

    private final UserDao dao;

    private DeleteAllUsersAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final Void... voids) {
      dao.deleteAll();
      return null;
    }
  }

  private static class SelectUserByIdAsyncTask extends AsyncTask<Integer, Void, User> {

    private final UserDao dao;

    private SelectUserByIdAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected User doInBackground(final Integer... integers) {
      final long correct = Long.parseLong(integers[0] + "");
      return dao.selectById(correct);
    }
  }

  private static class SelectUserByUserNameAsyncTask extends AsyncTask<String, Void, User> {

    private final UserDao dao;

    private SelectUserByUserNameAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected User doInBackground(final String... strings) {
      return dao.getUserByEmailOrEmail(strings[0]);
    }
  }

}
