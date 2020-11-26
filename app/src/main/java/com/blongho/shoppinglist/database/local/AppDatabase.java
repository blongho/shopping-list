package com.blongho.shoppinglist.database.local;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.blongho.shoppinglist.model.AppNotification;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.ShoppingListItemJointTable;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;

@Database(entities = {User.class, Item.class, ShoppingList.class,
    ShoppingListItemJointTable.class, AppNotification.class}, version = 3, exportSchema = true)
@TypeConverters({Converters.class})
abstract class AppDatabase extends RoomDatabase {

  private static final String TAG = "AppDatabase";
  private final static String dbname = "com.blongho.shoppinglist_db";
  private final static RoomDatabase.Callback ROOM_CALLBACK = new RoomDatabase.Callback() {
    @Override
    public void onCreate(@NonNull SupportSQLiteDatabase db) {
      super.onCreate(db);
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
  /*
   private long id;
    private String topic;
    private String body;
    private boolean read;
    private final Date deliveryDate;
    private Date readDate;
   */
  private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
    /**
     * Should run the necessary migrations.
     * <p>
     * This class cannot access any generated Dao in this method.
     * <p>
     * This method is already called inside a transaction and that transaction might actually be a
     * composite transaction of all necessary {@code Migration}s.
     *
     * @param database The database instance
     */
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase database) {
      database.execSQL("CREATE TABLE IF NOT EXISTS `notifications`" +
          " (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
          "`topic` TEXT, " +
          "`body` TEXT, " +
          "`read` INTEGER NOT NULL, " +
          "`deliveryDate` INTEGER," +
          " `readDate` INTEGER" +
          ");");
      database.execSQL("ALTER TABLE `shopping_list` ADD COLUMN budget REAL;");
      AppLogger.info(TAG, "notifications table created");
    }
  };
  private static AppDatabase instance;

  static AppDatabase getInstance(final Context context) {
    if (instance == null) {
      synchronized (AppDatabase.class) {
        if (instance == null) {
          instance = Room.databaseBuilder(context, AppDatabase.class, dbname)
              .fallbackToDestructiveMigration()
              .addCallback(ROOM_CALLBACK)
              .addMigrations(MIGRATION_2_3)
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

  abstract NotificationDao notificationDao();


}
