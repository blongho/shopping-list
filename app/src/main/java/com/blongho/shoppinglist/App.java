package com.blongho.shoppinglist;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentProvider;
import android.os.Build.VERSION_CODES;
import androidx.multidex.MultiDexApplication;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppPreferences;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.tabs.TabLayout.TabGravity;

public class App extends MultiDexApplication {

  public static AppPreferences PREFERENCE;
  private static final String TAG = "App";
  public static final String NOTIFICATION_CHANNEL = "Shopping List Notifications";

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
    PREFERENCE = AppPreferences.getInstance(getApplicationContext());
    MobileAds.initialize(getApplicationContext(), initializationStatus -> {
      AppLogger.info(TAG, "Ad initialization called");
    });

  }

  private void createNotificationChannel() {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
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
}
