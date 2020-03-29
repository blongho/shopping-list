package com.blongho.householdexpenses.database;

import android.media.browse.MediaBrowser.ItemCallback;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.Item.ItemCategory;
import com.github.javafaker.Faker;
import java.lang.reflect.Field;
import java.util.Locale;

public class ItemFactoryGenerator {

  public static class Factory {

    private static int anInt = 0;
    private static final Field[] fields = ItemCategory.class.getFields();
    private static Faker faker = Faker.instance(new Locale(Locale.getDefault().getLanguage()));

    public static Item create() {
      final int id = (++anInt);
      final int idx = id % fields.length;
      Item item = new Item();
      item.setId(id);
      if (id % 2 == 0) {
        item.setName(faker.food().fruit());
        item.setCategory(ItemCategory.FOOD);
      }
      else if (id % 3 == 0) {
        item.setName(faker.book().title());
        item.setCategory(ItemCategory.EDUCATION);
      }else{
        item.setName(faker.dog().name());
        item.setCategory(ItemCategory.PETS);
      }
      item.setCost(faker.number().randomDouble(2, 10, 1000));
      item.setDescription(faker.lorem().sentence(5));
      return item;
    }
  }
}
