package com.blongho.householdexpenses.service;

import android.app.Application;
import android.app.IntentService;
import android.content.Intent;
import com.blongho.householdexpenses.database.ItemRepository;
import com.blongho.householdexpenses.database.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.ShoppingListRepository;
import com.blongho.householdexpenses.model.ShoppingListItemJointTable;

/**
 * An {@link IntentService} subclass for handling asynchronous task requests in a service on a
 * separate handler thread.
 * <p>
 * TODO: Customize class - update intent actions, extra parameters and static helper methods.
 */
public class UpdateCrossTableService extends IntentService {

  private static final String TAG = "UpdateCrossTableService";
  private static ItemRepository itemRepository;
  private static ShoppingListRepository shoppingListRepository;
  private static ShoppingListItemRepository jointTable;
  private static final String ACTION_INSERT = "com.blongho.householdexpenses.action.INSERT";
  private static final String ACTION_UPDATE = "com.blongho.householdexpenses.action.UPDATE";

  private static final String LIST_ID = "com.blongho.householdexpenses.extra.LIST_ID";
  private static final String ITEM_ID = "com.blongho.householdexpenses.extra.ITEM_ID";

  public UpdateCrossTableService() {
    super("UpdateCrossTableService");
  }

  /**
   * Starts this service to perform action Foo with the given parameters. If the service is already
   * performing a task this action will be queued.
   *
   * @see IntentService
   */
  public static void insert(Application application, String listName, String itemName) {
    Intent intent = new Intent(application, UpdateCrossTableService.class);
    jointTable = new ShoppingListItemRepository(application);
    itemRepository = new ItemRepository(application);
    shoppingListRepository = new ShoppingListRepository(application);
    intent.setAction(ACTION_INSERT);
    intent.putExtra(LIST_ID, listName);
    intent.putExtra(ITEM_ID, itemName);
    application.getApplicationContext().startService(intent);
  }

  /**
   * Starts this service to perform action Baz with the given parameters. If the service is already
   * performing a task this action will be queued.
   *
   * @see IntentService
   */
  // TODO: Expose when necessary
  private static void update(Application application, String param1, String param2) {
    Intent intent = new Intent(application, UpdateCrossTableService.class);
    jointTable = new ShoppingListItemRepository(application);
    itemRepository = new ItemRepository(application);
    shoppingListRepository = new ShoppingListRepository(application);
    intent.setAction(ACTION_UPDATE);
    intent.putExtra(LIST_ID, param1);
    intent.putExtra(ITEM_ID, param2);
    application.startService(intent);
  }

  @Override
  protected void onHandleIntent(Intent intent) {
    if (intent != null) {
      final String action = intent.getAction();
      if (ACTION_INSERT.equals(action)) {
        final String listId = intent.getStringExtra(LIST_ID);
        final String itemId = intent.getStringExtra(ITEM_ID);
        handleInsertIntoItemListJointTable(listId, itemId);
      } else if (ACTION_UPDATE.equals(action)) {
        final String param1 = intent.getStringExtra(LIST_ID);
        final String param2 = intent.getStringExtra(ITEM_ID);
        handleUpdateIntoItemListJointTable(param1, param2);
      }
    }
  }

  /**
   * Handle action Foo in the provided background thread with the provided parameters.
   */
  private void handleInsertIntoItemListJointTable(final String list, final String item) {
    final long listId = shoppingListRepository.getShoppingListId(list);
    final long itemId = itemRepository.getItemId(item);
    jointTable.insert(new ShoppingListItemJointTable(listId, itemId));
  }

  /**
   * Handle action Baz in the provided background thread with the provided parameters.
   */
  private void handleUpdateIntoItemListJointTable(String param1, String param2) {
    // TODO: Handle action Baz
    throw new UnsupportedOperationException("Not yet implemented");
  }
}
