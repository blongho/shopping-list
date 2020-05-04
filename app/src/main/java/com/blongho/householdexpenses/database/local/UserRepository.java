package com.blongho.householdexpenses.database.local;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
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

  public long getUserIdFromEmailOrUserName(final String usernameOrEmail) {
    long id = 0;
    try {
      id = new GetUserIdAsync(dao).execute(usernameOrEmail).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getUserId: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getUserId: not good");
    }
    return id;
  }

  public User selectById(final int id) {
    User user = null;
    try {
      user = new SelectUserByIdAsyncTask(dao).execute(id).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "selectItemById: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "selectItemById: not good");
    }
    return user;
  }

  public void deleteAll() {
    new DeleteAllUsersAsyncTask(dao).execute();
  }

  public User getItemsWithAttribute(final String attribute) {
    User user = null;
    try {
      user = new SelectUserByUserNameAsyncTask(dao).execute(attribute).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getItemsWithAttribute: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getItemsWithAttribute: not good");
    }
    return user;
  }

  public LiveData<List<User>> getAll() {
    return dao.getAll();
  }

  public List<ShoppingList> getShoppingLists(final int id) {
    final long correct = Long.parseLong(id + "");
    List<ShoppingList> shoppingLists = null;
    try {
      shoppingLists = new GetShoppingListsAsync(dao).execute(correct).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getShoppingLists: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getShoppingLists: not good");
    }
    return shoppingLists;
  }

  public User getCurrentUser() {
    User user = null;
    try {
      user = new GetCurrentUser(dao).execute().get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getCurrentUser: not good");
    } catch (InterruptedException e) {
      AppLogger.error(TAG, "getCurrentUser: not good");
    }
    return user;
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
      return dao.getUserByEmailOrEmail(strings[0].toLowerCase());
    }
  }

  private static class GetShoppingListsAsync extends AsyncTask<Long, Void, List<ShoppingList>> {

    private final UserDao dao;

    private GetShoppingListsAsync(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected List<ShoppingList> doInBackground(final Long... longs) {
      return dao.getShoppingList(longs[0]);
    }
  }

  private static class GetUserIdAsync extends AsyncTask<String, Void, Long> {

    private final UserDao dao;

    private GetUserIdAsync(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Long doInBackground(final String... strings) {
      return dao.getUserId(strings[0].toLowerCase());
    }
  }

  private static class GetCurrentUser extends AsyncTask<Void, Void, User> {

    private final UserDao dao;

    public GetCurrentUser(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected User doInBackground(final Void... voids) {
      return dao.currentUser();
    }
  }
}
