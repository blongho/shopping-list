package com.blongho.householdexpenses.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class AppPreferences {

  public final static String CURRENT_USER_NAME = "com.blongho.householdexpenses.current_user";
  public final static String CURRENT_USER_ID = "com.blongho.householdexpenses.current_user_id";

  public final static String CURRENT_SHOPPING_LIST = "com.blongho.householdexpenses.current_shopping_list";
  public final static String CURRENT_LANGUAGE = "com.blongho.householdexpenses.app_language";
  public final static String APP_LANGUAGE_SET = "com.blongho.householdexpenses.app_language_set";
  private final SharedPreferences.Editor editor;
  private final SharedPreferences preferences;
  private static volatile AppPreferences instance = null;

  public static AppPreferences getInstance(Context context) {
    if (instance != null) {
      return instance;
    }
    synchronized (AppPreferences.class) {
      if (instance == null) {
        instance = new AppPreferences(context);
      }
    }
    return instance;
  }

  @SuppressLint("CommitPrefEdits")
  private AppPreferences(Context context) {
    editor = context.getApplicationContext()
        .getSharedPreferences(context.getApplicationContext().getPackageName() + ".pref",
            Context.MODE_PRIVATE).edit();
    preferences = context.getApplicationContext()
        .getSharedPreferences(context.getApplicationContext().getPackageName() + ".pref",
            Context.MODE_PRIVATE);
  }

  /**
   * Update A string value in
   *
   * @param key the key
   * @param value the value to be updated
   */
  public void updateString(@NonNull final String key, @Nullable final String value) {
    editor.putString(key, value).commit();
  }

  /**
   * Updates a long value
   *
   * @param key the key
   * @param value the value
   */
  public void updateLong(final String key, @NonNull final Long value) {
    editor.putLong(key, value).commit();
  }

  public void updateBoolean(final String key, @NonNull final Boolean value) {
    editor.putBoolean(key, value).commit();
  }

  public void updateInteger(final String key, @NonNull final Integer value) {
    editor.putInt(key, value).commit();
  }

  public final String getString(final String key, @Nullable final String defaultValue) {
    return preferences.getString(key, (defaultValue == null ? " " : defaultValue));
  }

  public final Long getLong(final String key, final Long defaultValue) {
    return preferences.getLong(key, defaultValue);
  }

  public final Integer getInteger(final String key, final int defaultValue) {
    return preferences.getInt(key, defaultValue);
  }

  public final Boolean getBoolean(final String key, final boolean defaultValue) {
    return preferences.getBoolean(key, defaultValue);
  }

}
