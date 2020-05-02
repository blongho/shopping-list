package com.blongho.householdexpenses.database.local;

import android.app.Application;
import android.os.AsyncTask;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ShoppingListRepository {

  private final ItemRepository itemRepository;
  private static final String TAG = "ShoppingListRepository";
  private final ShoppingListDao dao;

  public ShoppingListRepository(Application application) {
    this.dao = AppDatabase.getInstance(application).shoppingListDao();
    itemRepository = new ItemRepository(application);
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

  public void resetCurrentList() {
    new ResetCurrentAsync(dao).execute();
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

  public long count() {
    long count = 0;
    try {
      count = new CountShoppingListAsync(dao).execute().get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "count: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "count: not good");
    }
    return count;
  }

  public ShoppingList selectById(final long id) {
    ShoppingList shoppingList = null;
    try {
      shoppingList = new SelectShoppingListByIdAsync(dao).execute(id).get();
      getItemsAndCost(shoppingList);
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "selectById: not good");
    } catch (InterruptedException e) {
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
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "selectByName: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "selectByName: not good");
    }
    return shoppingList;
  }

  public List<Item> getItemsInShoppingList(final long id) {
    List<Item> items = null;
    try {
      items = new ItemsInShoppingListAsync(dao).execute(id).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getItemsInShoppingList: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getItemsInShoppingList: not good");
    }
    return items;
  }

  public long getShoppingListId(final String listName) {
    long id = 0;
    try {
      id = new ShoppingListIdFromName(dao).execute(listName).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getShoppingListId: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getShoppingListId: not good");
    }
    return id;
  }

  public ShoppingList getCurrentShoppingList() {
    ShoppingList list = null;
    try {
      list = new CurrentShoppingListAsync(dao).execute().get();
      getItemsAndCost(list);
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getCurrentShoppingList:  not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getCurrentShoppingList:  not good");
    }
    return list;
  }

  public List<ShoppingList> getUserShoppingLists(final long userId) {
    List<ShoppingList> shoppingLists = null;
    try {
      shoppingLists = new ShoppingListsByUser(dao).execute(userId).get();
      for (final ShoppingList shoppingList : shoppingLists) {
        getItemsAndCost(shoppingList);
      }
    } catch (ExecutionException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getUserShoppingLists: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
      AppLogger.error(TAG, "getUserShoppingLists: not good");
    }
    return shoppingLists;
  }

  private void getItemsAndCost(final ShoppingList list) {
    if (list != null) {
      final List<Item> items = getItemsInShoppingList(list.getId());
      list.setItems(items);
      list.setItemCount(items.size());
      list.setCost(Stream.of(items)
          .filterNot(Item::isBought)
          .mapToDouble(Item::getCost).sum());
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

  private static class ResetCurrentAsync extends AsyncTask<Void, Void, Void> {

    private final ShoppingListDao dao;

    private ResetCurrentAsync(
        final ShoppingListDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final Void... voids) {
      dao.resetPreviousCurrent();
      return null;
    }
  }
}
