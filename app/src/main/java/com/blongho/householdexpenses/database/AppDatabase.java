package com.blongho.householdexpenses.database;

import android.content.Context;
import android.os.AsyncTask;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.blongho.householdexpenses.database.dao.ItemDao;
import com.blongho.householdexpenses.database.dao.ShoppingListCrossReferenceDao;
import com.blongho.householdexpenses.database.dao.ShoppingListDao;
import com.blongho.householdexpenses.database.dao.UserDao;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.ShoppingListItemCrossRef;
import com.blongho.householdexpenses.model.User;
import com.github.javafaker.Faker;
import java.util.Date;
import java.util.Locale;

@Database(entities = {User.class, Item.class, ShoppingList.class,
    ShoppingListItemCrossRef.class}, version = 1, exportSchema = true)
@TypeConverters({Converters.class})
abstract class AppDatabase extends RoomDatabase {

  private final static String dbname = "com.blongho.householdexpenses_db";
  private static AppDatabase instance;

  public static AppDatabase getInstance(final Context context) {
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

  private static RoomDatabase.Callback ROOM_CALLBACK = new RoomDatabase.Callback() {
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
      db.execSQL("DROP TABLE IF EXISTS users");
      db.execSQL("DROP TABLE IF EXISTS items");
      db.execSQL("DROP TABLE IF EXISTS shopping_list");
      db.execSQL("DROP TABLE IF EXISTS ShoppingListItemCrossRef");
    }
  };

  abstract UserDao userDao();

  abstract ItemDao itemDao();

  abstract ShoppingListDao shoppingListDao();

  abstract ShoppingListCrossReferenceDao shoppingListCrossReferenceDao();



  public static class PopulateDbAsyncTask extends AsyncTask<Void, Void, Void> {

    private static Faker faker = Faker.instance(new Locale(Locale.getDefault().getLanguage()));
    private static int anInt = 0;
    private ItemDao itemDao;

    PopulateDbAsyncTask(final ItemDao dao) {
      this.itemDao = dao;
    }

    static Item create() {
      final int id = (++anInt);
      Item item = new Item();
      if (id % 2 == 0) {
        item.setName(faker.food().fruit());
        item.setCategory("food");
      } else if (id % 3 == 0) {
        item.setName(faker.book().title());
        item.setCategory("education");
      } else {
        item.setName(faker.dog().name());
        item.setCategory("pet");
      }
      item.setCost(faker.number().randomDouble(2, 10, 1000));
      item.setDescription(faker.lorem().sentence(5));
      item.setCreatedAt(new Date());
      item.setUpdatedAt(new Date());
      return item;
    }

    @Override
    protected Void doInBackground(Void... voids) {
      for (int i = 0; i < 30; i++) {
        itemDao.insert(create());
      }
      return null;
    }
  }

}
