package com.blongho.householdexpenses.database.local;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ItemCategory;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListItemJointTable;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import java.util.UUID;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Item.class, ShoppingList.class,
    ShoppingListItemJointTable.class, ItemCategory.class}, version = 1, exportSchema = true)
@TypeConverters({Converters.class})
abstract class AppDatabase extends RoomDatabase {

  private static final String TAG = "AppDatabase";
  private final static String dbname = "com.blongho.householdexpenses_db";
  private static AppDatabase instance;
  private static RoomDatabase.Callback ROOM_CALLBACK = new RoomDatabase.Callback() {
    @Override
    public void onCreate(@NonNull SupportSQLiteDatabase db) {
      super.onCreate(db);
      long start = System.currentTimeMillis();
      Executors.newCachedThreadPool().submit(() -> {
        if (instance != null) {
          final String username = UUID.randomUUID().toString();
          instance.userDao().insert(new User(username, username + "@anonymous.com"));
          instance.itemCategoryDao().insert(
              new ItemCategory("Food", "An edible item"),
              new ItemCategory("Pet", "Any thing related to pet"),
              new ItemCategory("Education", "Education"),
              new ItemCategory("Housing", "Rents, renovation"),
              new ItemCategory("Insurance", "E.g. Car insurance, house insurance, life insurance"),
              new ItemCategory("Loans", "E.g. Mortgage, school loans"),
              new ItemCategory("Entertainment", "E.g. TV subscription, movie etc"),
              new ItemCategory("Personal Care", "E.g. Hair cuts, body lotion, etc"),
              new ItemCategory("Transportation", "E.g. Car fuel, communal train/bus ticket etc")
          );
        }
        AppLogger.info(TAG, "onCreate: db created " + (System.currentTimeMillis() - start));
      });
    }

    /**
     * Called after the database was destructively migrated
     *
     * @param db The database.
     */
    @Override
    public void onDestructiveMigration(@NonNull final SupportSQLiteDatabase db) {
      super.onDestructiveMigration(db);
      AppLogger.info(TAG, "onDestructiveMigration: db destroyed");
    }
  };

  static AppDatabase getInstance(final Context context) {
    if (instance == null) {
      synchronized (AppDatabase.class) {
        if (instance == null) {
          instance = Room.databaseBuilder(context, AppDatabase.class, dbname)
              .fallbackToDestructiveMigration()
              .addCallback(ROOM_CALLBACK)
              .build();
        }
      }
    }
    return instance;
  }

  static void destroyInstance() {
    if (instance != null) {
      synchronized (AppDatabase.class) {
        instance = null;
      }
    }
  }

  abstract UserDao userDao();

  abstract ItemDao itemDao();

  abstract ShoppingListDao shoppingListDao();

  abstract ShoppingListItemDao shoppingListCrossReferenceDao();

  abstract ItemCategoryDao itemCategoryDao();

}
