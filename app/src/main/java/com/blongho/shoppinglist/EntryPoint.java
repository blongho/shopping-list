package com.blongho.shoppinglist;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentProvider;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import androidx.multidex.MultiDexApplication;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.util.Locale;

public class EntryPoint extends MultiDexApplication {

  public static final String NOTIFICATION_CHANNEL = "Shopping List Notifications";
  private static final String TAG = "App";
  public static PreferenceUtil PREFERENCE;
  private static FirebaseAnalytics ANALYTICS;
  private static EntryPoint entryPoint;

  public static void logEvent(final String id, final String itemName, final String contentType) {
    Bundle bundle = new Bundle();
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, id);
    bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, itemName);
    bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, contentType);
    ANALYTICS.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
  }

  private void createNotificationChannel() {
    if (android.os.Build.VERSION.SDK_INT >= VERSION_CODES.O) {
      NotificationChannel channel = new NotificationChannel(
          NOTIFICATION_CHANNEL,
          getResources().getString(R.string.app_name),
          NotificationManager.IMPORTANCE_DEFAULT
      );
      channel.setDescription(getString(R.string.app_channel_description,
          getString(R.string.app_name)));
      NotificationManager manager = getSystemService(NotificationManager.class);
      if (manager != null) {
        manager.createNotificationChannel(channel);
      }
    }
  }

  /**
   * Called when the application is starting, before any activity, service, or receiver objects (excluding content
   * providers) have been created.
   *
   * <p>Implementations should be as quick as possible (for example using
   * lazy initialization of state) since the time spent in this function directly impacts the performance of starting
   * the first activity, service, or receiver in a process.</p>
   *
   * <p>If you override this method, be sure to call {@code super.onCreate()}.</p>
   *
   * <p class="note">Be aware that direct boot may also affect callback order on
   * Android {@link VERSION_CODES#N} and later devices. Until the user unlocks the device, only direct boot aware
   * components are allowed to run. You should consider that all direct boot unaware components, including such {@link
   * ContentProvider}, are disabled until user unlock happens, especially when component callback order matters.</p>
   */
  @Override
  public void onCreate() {
    super.onCreate();
    entryPoint = this;
    createNotificationChannel();
    PREFERENCE = PreferenceUtil.getInstance(getApplicationContext());
    ANALYTICS = FirebaseAnalytics.getInstance(getApplicationContext());
    setLocale();
  }

  @Override
  public void onConfigurationChanged(@androidx.annotation.NonNull Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    setLocale();
  }

  public void setLocale() {
    final Resources resources = getResources();
    final Configuration configuration = resources.getConfiguration();
    final Locale locale = getLocale(this);
    if (!configuration.locale.equals(locale)) {
      configuration.setLocale(locale);
      resources.updateConfiguration(configuration, null);
    }
    for (Locale local : Locale.getAvailableLocales()) {
      System.out.println(local.getDisplayCountry() + "<- getDisplayCountry  GetLanguage=" + local.getLanguage() +
      ", GetDisplayLangue=" + local.getDisplayLanguage() + ", displayCountry" + local.getDisplayCountry());
    }
    AppLogger.info(TAG,
        "getCountry()=" + locale.getCountry() + ", getLangu " + locale.getLanguage() + ", getDisLang " + locale.getDisplayLanguage());
    PREFERENCE.updateString(PreferenceUtil.CURRENT_LANGUAGE, locale.getDisplayLanguage());
    AppLogger.info(TAG,
        "Current locale is " + locale + " language=" + PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en"));
  }


  public Locale getLocale(Context context) {
    String lang = PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");
    switch (lang.toLowerCase()) {
      case "english":
        lang = "en";
        break;
      case "french":
        lang = "es";
        break;
      case "swedish":
        lang = "sv";
        break;
    }
    return new Locale(lang);
  }

  public static EntryPoint getInstance() {
    return entryPoint;
  }
}
