package com.blongho.householdexpenses;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  AppBarConfiguration appBarConfiguration;
  public static AppPreferences PREFERENCE;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.layout_activity_main);
    PREFERENCE = AppPreferences.getInstance(getApplicationContext());
    BottomNavigationView bottomNavigationView = findViewById(R.id.nav_view);
    // Passing each menu ID as a set of Ids because each
    // menu should be considered as top level destinations.
    appBarConfiguration = new AppBarConfiguration.Builder(
        R.id.navigation_shopping_list_gallery)
        .build();
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
    NavigationUI.setupWithNavController(bottomNavigationView, navController);
    bottomNavigationView.setLabelVisibilityMode(LabelVisibilityMode.LABEL_VISIBILITY_LABELED);
    bottomNavigationView.setVisibility(View.GONE);
    final UserViewModel viewModel =
        new ViewModelProvider(MainActivity.this).get(UserViewModel.class);

    new Handler(Looper.getMainLooper()).post(()->{
      viewModel.getCurrentUser().observe(this, user -> {
        PREFERENCE.updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        PREFERENCE.updateLong(AppPreferences.CURRENT_USER_ID, user.getId());
      });
    });

  }

  @Override
  public boolean onSupportNavigateUp() {
    NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
    return NavigationUI.navigateUp(navController, appBarConfiguration)
        || super.onSupportNavigateUp();
  }

  @Override
  protected void onResume() {
    super.onResume();
  }

}
