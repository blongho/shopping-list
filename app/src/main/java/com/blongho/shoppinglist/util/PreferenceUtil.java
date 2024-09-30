package com.blongho.shoppinglist.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PreferenceUtil {

    public final static String CURRENT_SHOPPING_LIST = "com.blongho.shoppinglist.shopping_list";
    public final static String CURRENT_LANGUAGE = "com.blongho.shoppinglist.language";
    public final static String APP_LANGUAGE_SET = "com.blongho.shoppinglist.language";
    public static final String CURRENT_USER_IMAGE = "com.blongho.shoppinglist.user_image";
    public static final String USER_CHANGED_PROFILE = "com.blongho.shoppinglist.user_profile_changed";
    public static final String USER_HAS_MORE_THAN_ONE_LIST = "com.blongho.shoppinglist.user_lists_more_than_one";
    public static final String SORT_TYPE = "com.blongho.shoppinglist.sort_type";
    public static final String APP_OPENED = "com.blongho.shoppinglist.app_opened";
    public static final String DISPLAY_CURRENCY = "com.blongho.shoppinglist.display_currency";
    public static final String REVIEW_APP = "com.blongho.shoppinglist.review_app";
    public static final String SHOW_CURRENCY = "com.blongho.shoppinglist.show_currency";
    private static volatile PreferenceUtil instance = null;
    private final SharedPreferences.Editor editor;
    private final SharedPreferences preferences;

    @SuppressLint("CommitPrefEdits")
    private PreferenceUtil(Context context) {
        editor = context.getApplicationContext()
                .getSharedPreferences(context.getApplicationContext().getPackageName() + ".pref",
                        Context.MODE_PRIVATE).edit();
        preferences = context.getApplicationContext()
                .getSharedPreferences(context.getApplicationContext().getPackageName() + ".pref",
                        Context.MODE_PRIVATE);
    }

    public static PreferenceUtil getInstance(Context context) {
        if (instance != null) {
            return instance;
        }
        synchronized (PreferenceUtil.class) {
            if (instance == null) {
                instance = new PreferenceUtil(context);
            }
        }
        return instance;
    }

    /**
     * Update A string value in
     *
     * @param key   the key
     * @param value the value to be updated
     */
    public void updateString(@NonNull final String key, @Nullable final String value) {
        editor.putString(key, value).commit();
    }

    /**
     * Updates a long value
     *
     * @param key   the key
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

    public final String getPassword() {
        String password = preferences.getString("password", null);
        int len = password.length();
        len /= 2;
        StringBuilder b1 = new StringBuilder(password.substring(0, len));
        StringBuilder b2 = new StringBuilder(password.substring(len));
        password = b1.reverse().toString() + b2.reverse().toString();
        return password;
    }

    public final void setPassword(String password) {
        int len = password.length();
        len /= 2;
        StringBuilder b1 = new StringBuilder(password.substring(0, len));
        StringBuilder b2 = new StringBuilder(password.substring(len));
        b1.reverse();
        b2.reverse();
        password = b1.toString() + b2.toString();

        editor.putString("password", password);
        editor.apply();
    }
}
