package com.blongho.shoppinglist;

import android.annotation.TargetApi;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.shoppinglist.databinding.ActivityMainBinding;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.AppUtils.LoadImageFromBitmapAsync;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textview.MaterialTextView;
import de.hdodenhof.circleimageview.CircleImageView;
import es.dmoral.toasty.Toasty;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  private AppBarConfiguration mAppBarConfiguration;
  private DrawerLayout drawer;
  private ActivityMainBinding mainBinding;
  private UserViewModel userViewModel;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    //etContentView(R.layout.activity_main);
    mainBinding = ActivityMainBinding.inflate(getLayoutInflater());
    setContentView(mainBinding.getRoot());
    Toolbar toolbar =
        findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    drawer = mainBinding.drawerLayout;

    prepareNavigation();

    userViewModel = new ViewModelProvider(MainActivity.this).get(UserViewModel.class);

    applyThemeColors();

    updateUserProfile();
  }

  private void applyThemeColors() {
    if (Build.VERSION.SDK_INT >= 21) {
      getWindow()
          .setNavigationBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); // Navigation
      // bar the soft bottom of some phones like nexus and some Samsung note series
      getWindow()
          .setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); //status bar or
      // the time bar at the top
    }
  }

  private void updateUserProfile() {
    userViewModel.getCurrentUser().observe(MainActivity.this, user -> {
      EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_USER_NAME, user.getUsername());
      EntryPoint.PREFERENCE.updateLong(PreferenceUtil.CURRENT_USER_ID, user.getId());
      final MaterialTextView emailView = (MaterialTextView) findViewById(R.id.user_email);
      final MaterialTextView displayNameView =
          (MaterialTextView) findViewById(R.id.user_display_name);
      final CircleImageView userImage = (CircleImageView) findViewById(R.id.imageView);
      if (emailView != null) {
        emailView.setText(user.getEmail());
      }
      if (displayNameView != null) {
        displayNameView.setText(user.getUsername());
      }

      if (userImage != null) {
        new LoadImageFromBitmapAsync().execute(userImage);
      }
    });
  }

  private void prepareNavigation() {
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    mAppBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_fragment_shopping_list_details, R.id.navigation_shopping_list_gallery)
        .setDrawerLayout(drawer)
        .build();
    NavigationView navigationView = mainBinding.navView;
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
    NavigationUI.setupWithNavController(navigationView, navController);
  }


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
        String shareMessage = getResources().getString(R.string.info_share_app);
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
  }

  public void privacyPolicy(MenuItem item) {
    if (!AppUtils.isNetworkAvailable(getApplicationContext())) {
      //Toasty.error(getApplicationContext(), getString(R.string.error_offline)).show();
      Snackbar.make(drawer, getString(R.string.error_offline), Snackbar.LENGTH_SHORT).show();
    } else {
      Bundle data = new Bundle();
      data.putString("url", getString(R.string.url_privacy_policy));
      FragmentManager fragmentManager = getSupportFragmentManager();
      Fragment supportFragment = fragmentManager.getPrimaryNavigationFragment();
      if (supportFragment != null) {
        NavHostFragment.findNavController(supportFragment)
            .navigate(R.id.action_global_webViewFragment,
                data);
      } else {
        Toasty.error(getApplicationContext(), getString(R.string.error_loading_privacy_page))
            .show();
      }
    }
    closeDrawer();
  }

  public void aboutUs(MenuItem item) {
    if (!AppUtils.isNetworkAvailable(getApplicationContext())) {
      //Toasty.error(getApplicationContext(), getString(R.string.error_offline)).show();
      Snackbar.make(drawer, getString(R.string.error_offline), Snackbar.LENGTH_SHORT).show();
    } else {
      Bundle data = new Bundle();
      data.putString("url", getString(R.string.url_about_sl));
      FragmentManager fragmentManager = getSupportFragmentManager();
      Fragment fragment = fragmentManager.getPrimaryNavigationFragment();
      if (fragment != null) {
        NavHostFragment.findNavController(fragment).navigate(R.id.action_global_webViewFragment,
            data);
      } else {
        Toasty.error(getApplicationContext(), getString(R.string.error_loading_privacy_page))
            .show();
      }
    }
    closeDrawer();
  }

  private void closeDrawer() {
    if (drawer.isDrawerOpen(GravityCompat.START)) {
      drawer.closeDrawer(GravityCompat.START);
    }
  }

  public void showLicences(MenuItem item) {
    OssLicensesMenuActivity.setActivityTitle(getString(R.string.licences));
    startActivity(new Intent(this, OssLicensesMenuActivity.class));
  }

  public void editProfile(View view) {
    FragmentManager fragmentManager = getSupportFragmentManager();
    Fragment fragment = fragmentManager.getPrimaryNavigationFragment();
    if (fragment != null) {
      NavHostFragment.findNavController(fragment)
          .navigate(R.id.action_global_navigation_user_profile);
    }
    closeDrawer();
  }

  @Override
  protected void onResume() {
    super.onResume();
    updateUserProfile();
  }

  @Override
  protected void attachBaseContext(Context base) {
    super.attachBaseContext(updateBaseContextLocale(base));
  }

  private Context updateBaseContextLocale(Context context) {
    final String language = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "");
    Locale locale = new Locale(language);
    Locale.setDefault(locale);

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      return updateResourcesLocale(context, locale);
    }

    return updateResourcesLocaleLegacy(context, locale);
  }

  @TargetApi(Build.VERSION_CODES.N)
  private Context updateResourcesLocale(Context context, Locale locale) {
    Configuration configuration = context.getResources().getConfiguration();
    configuration.setLocale(locale);
    return context.createConfigurationContext(configuration);
  }

  private Context updateResourcesLocaleLegacy(Context context, Locale locale) {
    Resources resources = context.getResources();
    Configuration configuration = resources.getConfiguration();
    configuration.locale = locale;
    resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    return context;
  }
}

