package com.blongho.householdexpenses.service;

import android.app.Application;
import android.app.IntentService;
import android.content.Intent;
import com.blongho.householdexpenses.database.local.ItemCategoryRepository;
import com.blongho.householdexpenses.database.local.ItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListItemRepository;
import com.blongho.householdexpenses.database.local.ShoppingListRepository;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ItemCategory;

/**
 * An {@link IntentService} subclass for handling asynchronous task requests in a service on a
 * separate handler thread.
 * <p>
 * TODO: Customize class - update intent actions, extra parameters and static helper methods.
 */
public class DatabaseUpdateService extends IntentService {

  private static final String TAG = "UpdateCrossTableService";
  private static final String ACTION_INSERT = "com.blongho.householdexpenses.action.INSERT";
  private static final String ACTION_UPDATE = "com.blongho.householdexpenses.action.UPDATE_CATEGORY";
  private static final String LIST_ID = "com.blongho.householdexpenses.extra.LIST_ID";
  private static final String ITEM_ID = "com.blongho.householdexpenses.extra.ITEM_ID";
  private static final String ITEM_NAME = "com.blongho.householdexpenses.extra.ITEM_NAME";
  private static final String ITEM_CATEGORY = "com.blongho.householdexpenses.extra.ITEM_CATEGORY";
  private static ItemRepository itemRepository;
  private static ShoppingListRepository shoppingListRepository;
  private static ShoppingListItemRepository jointTable;
  private static ItemCategoryRepository itemCategoryRepository;

  public DatabaseUpdateService() {
    super("UpdateCrossTableService");
  }

  /**
   * Starts this service to perform action Foo with the given parameters. If the service is already
   * performing a task this action will be queued.
   *
   * @see IntentService
   */
  public static void insert(Application application, String listName, String itemName) {
    Intent intent = new Intent(application, DatabaseUpdateService.class);
    jointTable = new ShoppingListItemRepository(application);
    itemRepository = new ItemRepository(application);
    shoppingListRepository = new ShoppingListRepository(application);
    intent.setAction(ACTION_INSERT);
    intent.putExtra(LIST_ID, listName);
    intent.putExtra(ITEM_ID, itemName);
    application.getApplicationContext().startService(intent);
  }


  public static void updateItemCategory(Application application, final Item item) {
    Intent intent = new Intent(application, DatabaseUpdateService.class);
    itemCategoryRepository = new ItemCategoryRepository(application);
    intent.setAction(ACTION_UPDATE);
    intent.putExtra(ITEM_NAME, item.getName());
    intent.putExtra(ITEM_CATEGORY, item.getCategory());
    application.getApplicationContext().startService(intent);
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
        final String item = intent.getStringExtra(ITEM_NAME);
        final String category = intent.getStringExtra(ITEM_CATEGORY);
        handleUpdateItemCategoryTable(item, category);
      }
    }
  }

  /**
   * Handle action Foo in the provided background thread with the provided parameters.
   */
  private void handleInsertIntoItemListJointTable(final String list, final String item) {
    final long listId = shoppingListRepository.getShoppingListId(list);
    final long itemId = itemRepository.getItemId(item);
    jointTable
        .insert(new com.blongho.householdexpenses.model.ShoppingListItemJointTable(listId, itemId));
  }

  /**
   * Handle action Baz in the provided background thread with the provided parameters.
   */
  private void handleUpdateItemCategoryTable(String item, String category) {
    final ItemCategory itemCategory = new ItemCategory(category, item);
    itemCategoryRepository.insert(itemCategory);
  }
}
