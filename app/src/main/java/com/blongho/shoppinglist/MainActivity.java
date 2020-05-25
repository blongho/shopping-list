package com.blongho.shoppinglist;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.shoppinglist.databinding.ActivityMainBinding;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textview.MaterialTextView;
import de.hdodenhof.circleimageview.CircleImageView;
import es.dmoral.toasty.Toasty;

public class MainActivity extends AppCompatActivity {

  private ActivityMainBinding mainBinding;
  private AdView adView;
  private static final String TAG = "MainActivity";
  private AppBarConfiguration mAppBarConfiguration;
  private DrawerLayout drawer;
  private AdListener AD_LISTENER = new AdListener() {
    @Override
    public void onAdClosed() {
      AppLogger.info(TAG, "onAdClosed");
    }

    @Override
    public void onAdFailedToLoad(final int i) {
      AppLogger.info(TAG, "onAdFailedToLoad code " + i);
    }

    @Override
    public void onAdLeftApplication() {
      AppLogger.info(TAG, "onAdLeftApplication");
    }

    @Override
    public void onAdOpened() {
      AppLogger.info(TAG, "onAdOpened");

    }

    @Override
    public void onAdLoaded() {
      AppLogger.info(TAG, " onAdLoaded");
    }

    @Override
    public void onAdClicked() {
      AppLogger.info(TAG, " onAdClicked");
    }

    @Override
    public void onAdImpression() {
      AppLogger.info(TAG, " onAdImpression");
    }
  };

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    //etContentView(R.layout.activity_main);
    mainBinding = ActivityMainBinding
        .inflate(getLayoutInflater());
    setContentView(mainBinding.getRoot());
    Toolbar toolbar =
        findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    final UserViewModel userViewModel = new ViewModelProvider(MainActivity.this)
        .get(UserViewModel.class);

    MobileAds.initialize(getApplicationContext(), initializationStatus -> {
    });
    drawer = mainBinding.drawerLayout;
    //findViewById(R.id.drawer_layout);
    NavigationView navigationView = mainBinding.navView;
    //findViewById(R.id.nav_view);

    userViewModel.getCurrentUser().observe(MainActivity.this, user -> {
      App.PREFERENCE.updateString(PreferenceUtil.CURRENT_USER_NAME, user.getUsername());
      App.PREFERENCE.updateLong(PreferenceUtil.CURRENT_USER_ID, user.getId());
      ((MaterialTextView) drawer.findViewById(R.id.user_email)).setText(user.getEmail());
      ((MaterialTextView) drawer.findViewById(R.id.user_display_name)).setText(user.getUsername());
      Bitmap currentImage = AppUtils.getCurrentImage();
      if (currentImage != null) {
        ((CircleImageView) drawer.findViewById(R.id.imageView)).setImageBitmap(currentImage);
      }
    });
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    mAppBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_fragment_shopping_list_details, R.id.navigation_shopping_list_gallery)
        .setDrawerLayout(drawer)
        .build();
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
    NavigationUI.setupWithNavController(navigationView, navController);

    if (Build.VERSION.SDK_INT >= 21) {
      getWindow()
          .setNavigationBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); // Navigation
      // bar the soft bottom of some phones like nexus and some Samsung note series
      getWindow()
          .setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); //status bar or
      // the time bar at the top
    }
    adView = findViewById(R.id.adView);
    new Handler(Looper.getMainLooper()).postDelayed(() -> {
      AdRequest adRequest = new AdRequest.Builder().build();
      adView.loadAd(adRequest);
      adView.setAdListener(AD_LISTENER);
    }, 3000);
  }

  /*
  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    // Inflate the menu; this adds items to the action bar if it is present.
    getMenuInflater().inflate(R.menu.main, menu);
    return true;
  }
*/
  @Override
  public boolean onSupportNavigateUp() {
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    return NavigationUI.navigateUp(navController, mAppBarConfiguration)
        || super.onSupportNavigateUp();
  }


  @Override
  public void onBackPressed() {
    if (drawer.isDrawerOpen(GravityCompat.START)) {
      drawer.closeDrawer(GravityCompat.START);
    } else {
      super.onBackPressed();
    }
  }

  public void shareApp(MenuItem item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      try {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT,
            getResources().getString(R.string.app_name));
        String shareMessage = "\nI think you might find this useful\n\n";
        shareMessage = shareMessage + "https://play.google.com/store/apps/details?id="
            + BuildConfig.APPLICATION_ID + "\n\n";
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
        startActivity(Intent.createChooser(shareIntent,
            getString(R.string.menu_share_app_extended,
                getString(R.string.app_name))));
      } catch (Exception e) {
        AppLogger.error(TAG, e.getMessage());
      }
    });

  }

  @RequiresApi(api = VERSION_CODES.LOLLIPOP)
  public void rateApp(MenuItem item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      Uri uri = Uri.parse("market://details?id=" + getPackageName());
      Intent intent = new Intent(Intent.ACTION_VIEW, uri);
      intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
          | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET
          | Intent.FLAG_ACTIVITY_NEW_DOCUMENT // requires android 5+
          | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
      try {
        startActivity(Intent.createChooser(intent, getString(R.string.menu_rate_app)));
      } catch (ActivityNotFoundException e) {
        startActivity(new Intent(Intent.ACTION_VIEW,
            Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
      }
    });

  }

  public void contactUs(MenuItem item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      final Intent intent = new Intent(Intent.ACTION_SENDTO);
      intent.setData(Uri.parse("mailto:")); // only email apps should handle this
      intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.developer_email)});
      intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_from_shopping_list));
      intent.putExtra(Intent.EXTRA_TEXT,
          getString(R.string.prompt_leave_device_info, AppUtils.getDeviceInfo()));
      if (intent.resolveActivity(getPackageManager()) != null) {
        startActivity(intent);
      } else {
        Toasty.error(getApplicationContext(), getString(R.string.error_sending_email)).show();
        AppLogger.error(TAG, getString(R.string.error_sending_email));
      }
    });
  }

  public void privacyPolicy(MenuItem item) {
    Toasty.info(getApplicationContext(), getString(R.string.menu_privacy_policy)).show();
  }

  public void aboutUs(MenuItem item) {
    Toasty.info(getApplicationContext(), getString(R.string.menu_about_us)).show();
  }

  @Override
  protected void onResume() {
    if (adView != null) {
      adView.resume();
    }
    super.onResume();
  }

  @Override
  protected void onPause() {
    if (adView != null) {
      adView.pause();
    }
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    if (adView != null) {
      adView.destroy();
    }
    super.onDestroy();
  }

}

