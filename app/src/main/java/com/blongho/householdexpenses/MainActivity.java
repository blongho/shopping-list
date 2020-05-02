package com.blongho.householdexpenses;

import android.os.Bundle;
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
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;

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
        R.id.navigation_home, R.id.navigation_settings_root, R.id.navigation_shopping_list, R.id.navigation_shopping_list_gallery)
        .build();

    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
    NavigationUI.setupWithNavController(navView, navController);
    navView.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);
    final RemoteUserRepository remoteUserRepository = RemoteUserRepository.getInstance();
    setListener();
    remoteUserRepository.setListener(listener);
    remoteUserRepository.getCurrentUser().observe(this, new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        AppLogger.info(TAG, "onChanged: Current user is " + user);
      }
    });

    remoteUserRepository.insert(new User("tasse", "tasse.tufoin@gmail.com"));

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
        AppLogger.info(TAG, "onSuccess: " + (String) object);
      }

      @Override
      public void onFailure(final String failure) {
       AppLogger.error(TAG, "onFailure: " + failure);
      }
    };
  }

  @Override
  protected void onResume() {
    super.onResume();
  }

}
