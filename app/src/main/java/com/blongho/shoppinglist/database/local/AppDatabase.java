package com.blongho.shoppinglist.database.local;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.ShoppingListItemJointTable;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;

@Database(entities = {User.class, Item.class, ShoppingList.class,
    ShoppingListItemJointTable.class}, version = 2, exportSchema = true)
@TypeConverters({Converters.class})
abstract class AppDatabase extends RoomDatabase {

  private static final String TAG = "AppDatabase";
  private final static String dbname = "com.blongho.shoppinglist_db";
  private static AppDatabase instance;
  private final static RoomDatabase.Callback ROOM_CALLBACK = new RoomDatabase.Callback() {
    @Override
    public void onCreate(@NonNull SupportSQLiteDatabase db) {
      super.onCreate(db);
      final HandlerThread handlerThread = new HandlerThread("InitDbThread");
      handlerThread.start();
      final Handler handler = new Handler(handlerThread.getLooper());
      if (instance != null) {
        handler.post(() -> {
          final long users = instance.userDao().count();
          if (users == 0) {
            instance.userDao().insert(new User());
          }
        });
        handlerThread.quitSafely();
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


}
