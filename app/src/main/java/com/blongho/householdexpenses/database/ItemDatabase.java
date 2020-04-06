package com.blongho.householdexpenses.database;

import android.content.Context;
import android.os.AsyncTask;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.blongho.householdexpenses.model.Item;
import com.github.javafaker.Faker;

import java.util.Date;
import java.util.Locale;

@Database(entities = {Item.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
abstract class ItemDatabase extends RoomDatabase {

    private static ItemDatabase instance;

    abstract ItemDao itemDao();

    static ItemDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room
                    .databaseBuilder(context.getApplicationContext(), ItemDatabase.class, "item_db")
                    .fallbackToDestructiveMigration()
                    .addCallback(ROOM_CALLBACK)
                    .build();
        }
        return instance;
    }

    private static RoomDatabase.Callback ROOM_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            new PopulateDbAsyncTask(instance).execute();
        }

        /**
         * Called after the database was destructively migrated
         *
         * @param db The database.
         */
        @Override
        public void onDestructiveMigration(@NonNull final SupportSQLiteDatabase db) {
            super.onDestructiveMigration(db);
            db.execSQL("DROP TABLE IF EXISTS items");
        }
    };


    private static class PopulateDbAsyncTask extends AsyncTask<Void, Void, Void> {

        private ItemDao itemDao;

        private PopulateDbAsyncTask(ItemDatabase db) {
            this.itemDao = db.itemDao();
        }

        private static Faker faker = Faker.instance(new Locale(Locale.getDefault().getLanguage()));
        private static int anInt = 0;

        @Override
        protected Void doInBackground(Void... voids) {
            for (int i = 0; i < 10; i++) {
                itemDao.insert(create());
            }
            return null;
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
            item.setCreated(new Date());
            item.setUpdated(new Date());
            return item;
        }
    }
}


