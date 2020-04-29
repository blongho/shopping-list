package com.blongho.householdexpenses;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.householdexpenses.database.remote.RemoteUserRepository;
import com.blongho.householdexpenses.database.remote.RemoteUserRepository.RemoteUserRepositoryListener;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.util.AppUtils;
import com.github.javafaker.Faker;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  AppBarConfiguration appBarConfiguration;
  private RemoteUserRepositoryListener listener;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.layout_activity_main);
    final AppPreferences appPreferences = new AppPreferences(getApplicationContext());
    BottomNavigationView navView = findViewById(R.id.nav_view);
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    appBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_home, R.id.navigation_settings_root, R.id.navigation_shopping_list)
        .build();

    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
    NavigationUI.setupWithNavController(navView, navController);
    final RemoteUserRepository remoteUserRepository = RemoteUserRepository.getInstance();
    setListener();
    remoteUserRepository.setListener(listener);
    remoteUserRepository.getCurrentUser().observe(this, new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        Log.i(TAG, "onChanged: Current user is " + user);
      }
    });

    remoteUserRepository.insert(new User("tasse", "tasse.tufoin@gmail.com"));
    if (!appPreferences.getBoolean(AppPreferences.APP_LANGUAGE_SET, false)) {
      updateLanguage();
      recreate();
      appPreferences.updateBoolean(AppPreferences.APP_LANGUAGE_SET, true);
    }
  }

  @Override
  public boolean onSupportNavigateUp() {
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    return NavigationUI.navigateUp(navController, appBarConfiguration)
        || super.onSupportNavigateUp();
  }

  private void setListener() {
    listener = new RemoteUserRepositoryListener() {
      @Override
      public void onSuccess(final Object object) {
        Log.i(TAG, "onSuccess: " + (String) object);
      }

      @Override
      public void onFailure(final String failure) {
        Log.e(TAG, "onFailure: " + failure);
      }
    };
  }

  @Override
  protected void onResume() {
    super.onResume();
    updateLanguage();
  }

  private void updateLanguage() {
    final String lang = new AppPreferences(MainActivity.this)
        .getString(AppPreferences.CURRENT_LANGUAGE, Locale.getDefault().getLanguage());
    AppUtils.setLocale(MainActivity.this, lang);

  }
}
