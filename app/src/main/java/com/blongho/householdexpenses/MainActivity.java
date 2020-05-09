package com.blongho.householdexpenses;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.navigation.NavController;
import androidx.navigation.NavController.OnDestinationChangedListener;
import androidx.navigation.NavDestination;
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
 public static AppPreferences APP_PREFERENCES;
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.layout_activity_main);
    APP_PREFERENCES = AppPreferences.getInstance(getApplicationContext());
    BottomNavigationView bottomNavigationView = findViewById(R.id.nav_view);
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    /*appBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_home, R.id.navigation_settings_root, R.id.navigation_shopping_list_gallery)
        .build();

     */
    appBarConfiguration = new AppBarConfiguration.Builder(
       R.id.navigation_shopping_list_gallery, R.id.navigation_fragment_shopping_list_details)
        .build();
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
    NavigationUI.setupWithNavController(bottomNavigationView, navController);
    bottomNavigationView.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);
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
    bottomNavigationView.setVisibility(View.GONE);
/*
    navController.addOnDestinationChangedListener(new OnDestinationChangedListener() {
      @Override
      public void onDestinationChanged(@NonNull final NavController controller,
          @NonNull final NavDestination destination, @Nullable final Bundle arguments) {
        final int id = destination.getId();

        if (id == R.id.navigation_home
            || id == R.id.navigation_settings_root
            || id == R.id.navigation_shopping_list_gallery) {
          bottomNavigationView.setVisibility(View.VISIBLE);
        } else {
          bottomNavigationView.setVisibility(View.GONE);
        }

      }
    });

 */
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
