package com.blongho.shoppinglist;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.View;
import android.webkit.URLUtil;
import androidx.annotation.RequiresApi;
import androidx.annotation.StringRes;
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
import com.blongho.shoppinglist.database.remote.RemoteUserRepository;
import com.blongho.shoppinglist.databinding.ActivityMainBinding;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.AppUtils.LoadImageFromBitmapAsync;
import com.blongho.shoppinglist.util.LoadingDialog;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.InterstitialAd;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textview.MaterialTextView;
import com.microsoft.appcenter.AppCenter;
import com.microsoft.appcenter.analytics.Analytics;
import com.microsoft.appcenter.crashes.Crashes;
import de.hdodenhof.circleimageview.CircleImageView;
import es.dmoral.toasty.Toasty;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  private RemoteUserRepository userRepository;
  private AppBarConfiguration mAppBarConfiguration;
  private DrawerLayout drawer;
  private ActivityMainBinding mainBinding;
  private UserViewModel userViewModel;
  private InterstitialAd interstitialAd;
  private AdsUtil adsUtil;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    //etContentView(R.layout.activity_main);
    updateLocal();
    userRepository = new RemoteUserRepository();
    int openings = EntryPoint.PREFERENCE.getInteger(PreferenceUtil.APP_OPENED, 0);
    if (openings == 0) {
      EntryPoint.PREFERENCE.updateInteger(PreferenceUtil.APP_OPENED, 1);
    } else {
      openings += 1;
      EntryPoint.PREFERENCE.updateInteger(PreferenceUtil.APP_OPENED, openings);
    }
    mainBinding = ActivityMainBinding.inflate(getLayoutInflater());
    final LoadingDialog loadingDialog = LoadingDialog.getDefault(this);
    loadingDialog.show();
    setContentView(mainBinding.getRoot());
    Toolbar toolbar =
        findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    drawer = mainBinding.drawerLayout;
    prepareNavigation();

    userViewModel = new ViewModelProvider(MainActivity.this).get(UserViewModel.class);

    applyThemeColors();

    adsUtil = new AdsUtil(mainBinding.adsContainer, this);
    initAds();
    loadingDialog.close();
    AppUtils.requestReview(MainActivity.this);
    showInterstitial();
    AppCenter.start(getApplication(), "73c423a8-ac1e-4e58-8443-74083a4811b7",
        Analytics.class, Crashes.class);
  }

  @Override
  protected void onDestroy() {
    super.onDestroy();
  }

  @Override
  public boolean onSupportNavigateUp() {
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    return NavigationUI.navigateUp(navController, mAppBarConfiguration)
        || super.onSupportNavigateUp();
  }

  private void updateLocal() {
    /*Set<Currency> currencies = Currency.getAvailableCurrencies();
    List<Currency> currencyList =
        Stream.of(currencies).distinctBy(Currency::getDisplayName).sortBy(Currency::getCurrencyCode).toList();
    StringBuilder buffer = new StringBuilder();
    buffer.append("<string-array name=\"currency_list\">");
    for (final Currency currency : currencyList) {
      if (!currency.getDisplayName().contains("(")) {
        buffer.append(String.format("<item>%s - %s</item>\n", currency.getCurrencyCode(),
            AppUtils.toTitleCase(currency.getDisplayName())));
      }
    }
    buffer.append(" </string-array>");
    AppUtils.writeToFile(buffer.toString(), "currencies.xml", this);
    System.out.println(buffer.toString());*/
    AppUtils.setLocaleDefault(this);
    //AppLogger.info(TAG, locale.toLanguageTag());
  }

  private void prepareNavigation() {
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    mAppBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_shopping_list_gallery, R.id.navigation_settings,
        R.id.navigation_user_profile, R.id.navigation_shopping_list_history,
        R.id.navigation_fragment_shopping_list_details,
        R.id.navigation_about)
        .setDrawerLayout(drawer)
        .build();
    NavigationView navigationView = mainBinding.navView;
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
    NavigationUI.setupWithNavController(navigationView, navController);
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

  private void initAds() {
    MobileAds.initialize(this, initializationStatus -> {
    });
    interstitialAd = adsUtil.initInterstitialAd();
    adsUtil.buildConsentForm();

  }

  private void showInterstitial() {
    if (interstitialAd == null) {
      interstitialAd = adsUtil.initInterstitialAd();
    }
    adsUtil.loadInterstitialAd();
    final ProgressDialog progressDialog = LoadingDialog.getDefault(this);
    progressDialog.show();
    new CountDownTimer(0, 3000) {
      @Override
      public void onTick(final long millisUntilFinished) {

      }

      @Override
      public void onFinish() {
        progressDialog.cancel();
      }
    }.start();

    interstitialAd.setAdListener(new AdListener() {
      @Override
      public void onAdClosed() {
        super.onAdClosed();
        if (progressDialog.isShowing()) {
          progressDialog.cancel();
        }

      }

      @Override
      public void onAdFailedToLoad(final int i) {
        //redirectToProfile();
      }

      @Override
      public void onAdLeftApplication() {
      }

      @Override
      public void onAdOpened() {
        super.onAdOpened();
      }

      @Override
      public void onAdLoaded() {
        interstitialAd.show();
        progressDialog.cancel();
      }

      @Override
      public void onAdClicked() {
      }

      @Override
      public void onAdImpression() {
      }
    });

  }

  private void updateUserProfile() {
    userViewModel.getCurrentUser().observe(MainActivity.this, user -> {
      if (user != null) {
        userRepository.login(user);
        final MaterialTextView emailView = findViewById(R.id.user_email);
        final MaterialTextView displayNameView =
            findViewById(R.id.user_display_name);
        final CircleImageView userImage = (CircleImageView) findViewById(R.id.user_image);
        if (emailView != null) {
          emailView.setText(user.getEmail());
        }
        if (displayNameView != null) {
          displayNameView.setText(user.getUsername());
        }

        if (userImage != null) {
          new LoadImageFromBitmapAsync().execute(userImage);
        }
      } else { // what happens when user is null?
        redirectToAuth();
      }
    });
  }

  private void redirectToAuth() {
    FragmentManager fragmentManager = getSupportFragmentManager();
    Fragment fragment = fragmentManager.getPrimaryNavigationFragment();
    if (fragment != null) {
      NavHostFragment.findNavController(fragment)
          .navigate(R.id.action_global_authFragment);
    }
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
    try {
      Intent shareIntent = new Intent(Intent.ACTION_SEND);
      shareIntent.setType("text/plain");
      shareIntent.putExtra(Intent.EXTRA_SUBJECT,
          getResources().getString(R.string.app_name));
      String shareMessage = getResources().getString(R.string.info_share_app);
      shareMessage += " https://play.google.com/store/apps/details?id="
          + getApplication().getPackageName() + "\n\n";
      shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
      startActivity(Intent.createChooser(shareIntent,
          getString(R.string.menu_share_app_extended,
              getString(R.string.app_name))));
    } catch (Exception e) {
      AppLogger.error(TAG, e.getMessage());
    }
  }

  @RequiresApi(api = VERSION_CODES.LOLLIPOP)
  public void rateApp(MenuItem item) {
    Uri uri = Uri.parse("market://details?id=" + getApplication().getPackageName());
    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
    intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
        | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET
        | Intent.FLAG_ACTIVITY_NEW_DOCUMENT // requires android 5+
        | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
    try {
      startActivity(Intent.createChooser(intent, getString(R.string.menu_rate_app)));
    } catch (ActivityNotFoundException e) {
      startActivity(new Intent(Intent.ACTION_VIEW,
          Uri.parse(
              "https://play.google.com/store/apps/details?id=" + getApplication()
                  .getPackageName())));
    }
  }

  public void contactUs(MenuItem item) {
    final Intent intent = new Intent(Intent.ACTION_SENDTO);
    intent.setData(Uri.parse("mailto:")); // only email apps should handle this
    intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.developer_email)});
    final String appName = getString(R.string.app_name);
    intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_from_shopping_list, appName));
    intent.putExtra(Intent.EXTRA_TEXT,
        getString(R.string.prompt_leave_device_info, AppUtils.getDeviceInfo()));
    try {
      startActivity(intent);
    } catch (Exception exception) {
      Toasty.error(getApplicationContext(), getString(R.string.error_sending_email)).show();
      AppLogger.error(TAG, getString(R.string.error_sending_email));
    }
  }

  public void privacyPolicy(MenuItem item) {

    if (AppUtils.isNetworkAvailable(getApplicationContext())) {
      setUpNetwork();
      // Snackbar.make(drawer, getString(R.string.error_offline), Snackbar.LENGTH_SHORT).show();
    } else {
      openLink(R.string.url_privacy_policy);

    }

    closeDrawer();
  }

  private void setUpNetwork() {
    Snackbar.make(drawer, getString(R.string.error_offline), Snackbar.LENGTH_SHORT)
        .setAction(getString(R.string.enable_network),
            v -> startActivity(new Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS))
        )
        .show();
  }

  private void openLink(@StringRes int url) {
    final String mUrl = getString(url);
    if (URLUtil.isValidUrl(mUrl)) {
      Intent viewIntent =
          new Intent(Intent.ACTION_VIEW,
              Uri.parse(getString(url)));
      viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      getApplicationContext().startActivity(viewIntent);
    } else {
      Toasty.error(getApplicationContext(), getString(R.string.error_loading_page)).show();
    }
  }

  private void closeDrawer() {
    if (drawer.isDrawerOpen(GravityCompat.START)) {
      drawer.closeDrawer(GravityCompat.START);
    }
  }

  public void editProfile(View view) {
    goToUserProfile();
  }

  private void goToUserProfile() {
    boolean userHasChangedProfileBefore = EntryPoint.PREFERENCE
        .getBoolean(PreferenceUtil.USER_CHANGED_PROFILE,
            false);
    if (!userHasChangedProfileBefore) {
      new MaterialAlertDialogBuilder(this)
          .setTitle(getString(R.string.confirm_edit_profile))
          .setMessage(getString(R.string.update_user_profile_info))
          .setNegativeButton(android.R.string.no, (d, w) -> d.dismiss())
          .setPositiveButton(android.R.string.ok, (v, w) -> {
            profileSettings();
            EntryPoint.PREFERENCE.updateBoolean(PreferenceUtil.USER_CHANGED_PROFILE, true);
          })
          .setCancelable(false)
          .create()
          .show();
    } else {
      profileSettings();
    }
    closeDrawer();
  }

  private void profileSettings() {
    if (interstitialAd == null) {
      interstitialAd = adsUtil.initInterstitialAd();
    }
    adsUtil.loadInterstitialAd();
    final ProgressDialog progressDialog = LoadingDialog.getDefault(this);
    progressDialog.show();
    new CountDownTimer(0, 3000) {
      @Override
      public void onTick(final long millisUntilFinished) {

      }

      @Override
      public void onFinish() {
        progressDialog.cancel();
        redirectToProfile();
      }
    }.start();

    interstitialAd.setAdListener(new AdListener() {
      @Override
      public void onAdClosed() {
        super.onAdClosed();
        redirectToProfile();
        if (progressDialog.isShowing()) {
          progressDialog.cancel();
        }

      }

      @Override
      public void onAdFailedToLoad(final int i) {
        redirectToProfile();
      }

      @Override
      public void onAdLeftApplication() {
      }

      @Override
      public void onAdOpened() {
        super.onAdOpened();
      }

      @Override
      public void onAdLoaded() {
        interstitialAd.show();
        progressDialog.cancel();
      }

      @Override
      public void onAdClicked() {
      }

      @Override
      public void onAdImpression() {
      }
    });

  }

  private void redirectToProfile() {
    FragmentManager fragmentManager = getSupportFragmentManager();
    Fragment fragment = fragmentManager.getPrimaryNavigationFragment();
    if (fragment != null) {
      NavHostFragment.findNavController(fragment)
          .navigate(R.id.action_global_navigation_user_profile);
    }
  }

  public void termsOfService(MenuItem item) {
    if (AppUtils.isNetworkAvailable(getApplicationContext())) {
      setUpNetwork();
      //Snackbar.make(drawer, getString(R.string.error_offline), Snackbar.LENGTH_SHORT).show();
    } else {
      openLink(R.string.app_tos_url);
    }
    closeDrawer();
  }

  public void editProfile(MenuItem item) {
    goToUserProfile();
  }

  @Override
  protected void onPause() {
    super.onPause();
    persistLocale();
  }

  @Override
  protected void onResume() {
    //persistLocale();
    super.onResume();
    updateLocal();
  }

  private void persistLocale() {
    final String lang = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");
    EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_LANGUAGE, lang);
  }


}

