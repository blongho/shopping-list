package com.blongho.householdexpenses.database;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.core.util.TimeUtils;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListItemJointTable;
import com.blongho.householdexpenses.model.User;
import java.util.Timer;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Item.class, ShoppingList.class,
    ShoppingListItemJointTable.class}, version = 1, exportSchema = true)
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
      Log.i(TAG, "onCreate: " );
      if (instance != null) {
        Log.i(TAG, "onCreate: db created " + (System.currentTimeMillis() - start));
        start = System.currentTimeMillis();
        final long finalStart = start;
        Executors.newSingleThreadExecutor().submit(() -> {
          Log.i(TAG, "onCreate: Inserting user...");
          instance.userDao().insert(new User());
          Log.i(TAG, "onCreate: User inserted..." + (System.currentTimeMillis() - finalStart));
        });
      }
    }


    /**
     * Called after the database was destructively migrated
     *
     * @param db The database.
     */
    @Override
    public void onDestructiveMigration(@NonNull final SupportSQLiteDatabase db) {
      super.onDestructiveMigration(db);
      db.execSQL("DROP TABLE IF EXISTS users");
      db.execSQL("DROP TABLE IF EXISTS items");
      db.execSQL("DROP TABLE IF EXISTS shopping_list");
      db.execSQL("DROP TABLE IF EXISTS shopping_list_item");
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
}
