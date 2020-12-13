package com.blongho.shoppinglist;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentProvider;
import android.content.res.Configuration;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import androidx.multidex.MultiDexApplication;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.util.Utils;
import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.BuildConfig;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Collections;

public class EntryPoint extends MultiDexApplication {

  public static final String NOTIFICATION_CHANNEL = "Shopping List Notifications";
  private static final String TAG = "App";
  public static PreferenceUtil PREFERENCE;
  private static FirebaseAnalytics ANALYTICS;

  public static void logEvent(final String id, final String itemName, final String contentType) {
    Bundle bundle = new Bundle();
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, id);
    bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, itemName);
    bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, contentType);
    ANALYTICS.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
  }

  /**
   * Called when the application is starting, before any activity, service, or receiver objects
   * (excluding content providers) have been created.
   *
   * <p>Implementations should be as quick as possible (for example using
   * lazy initialization of state) since the time spent in this function directly impacts the
   * performance of starting the first activity, service, or receiver in a process.</p>
   *
   * <p>If you override this method, be sure to call {@code super.onCreate()}.</p>
   *
   * <p class="note">Be aware that direct boot may also affect callback order on
   * Android {@link VERSION_CODES#N} and later devices. Until the user unlocks the device, only
   * direct boot aware components are allowed to run. You should consider that all direct boot
   * unaware components, including such {@link ContentProvider}, are disabled until user unlock
   * happens, especially when component callback order matters.</p>
   */
  @Override
  public void onCreate() {
    super.onCreate();
    createNotificationChannel();
    PREFERENCE = PreferenceUtil.getInstance(getApplicationContext());
    ANALYTICS = FirebaseAnalytics.getInstance(getApplicationContext());
    Utils.setLocaleDefault(this);
    FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG);
    // Initialize the Mobile Ads SDK.
    MobileAds.initialize(this, new OnInitializationCompleteListener() {
      @Override
      public void onInitializationComplete(InitializationStatus initializationStatus) {
        RequestConfiguration requestConfiguration
            = new RequestConfiguration.Builder()
            .setTestDeviceIds(Collections.singletonList("3B78CBCD103FC98DD167AF72940FD36B"))
            .build();
        MobileAds.setRequestConfiguration(requestConfiguration);
        AppLogger.info(TAG, "Initialization completed " + initializationStatus.toString());
      }
    });
    FirebaseDatabase.getInstance().setPersistenceEnabled(true);
    FacebookSdk.sdkInitialize(getApplicationContext());
    AppEventsLogger.activateApp(this);
  }

  private void createNotificationChannel() {
    if (android.os.Build.VERSION.SDK_INT >= VERSION_CODES.O) {
      NotificationChannel channel = new NotificationChannel(
          NOTIFICATION_CHANNEL,
          getResources().getString(R.string.app_name),
          NotificationManager.IMPORTANCE_HIGH
      );
      channel.setDescription(getString(R.string.app_channel_description,
          getString(R.string.app_name)));
      channel.setShowBadge(true);
      channel.canShowBadge();
      channel.enableLights(true);
      channel.setLightColor(getColor(R.color.colorPrimaryVariant));
      channel.enableVibration(true);
      channel.setVibrationPattern(new long[]{100, 200, 300, 400, 500});
      NotificationManager manager = getSystemService(NotificationManager.class);
      if (manager != null) {
        manager.createNotificationChannel(channel);
      }
    }
  }

  @Override
  public void onConfigurationChanged(@androidx.annotation.NonNull Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
  }


}
