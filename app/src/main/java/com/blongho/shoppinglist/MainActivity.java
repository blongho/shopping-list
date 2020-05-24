package com.blongho.shoppinglist;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavController.OnDestinationChangedListener;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.shoppinglist.databinding.ActivityMainBinding;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppPreferences;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.navigation.NavigationView;
import es.dmoral.toasty.Toasty;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  private AppBarConfiguration mAppBarConfiguration;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    //etContentView(R.layout.activity_main);
    final ActivityMainBinding mainBinding = ActivityMainBinding
        .inflate(getLayoutInflater());
    setContentView(mainBinding.getRoot());
    Toolbar toolbar =
        findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    final UserViewModel userViewModel = new ViewModelProvider(MainActivity.this)
        .get(UserViewModel.class);
    /*
    FloatingActionButton fab = findViewById(R.id.fab);
    fab.setOnClickListener(new View.OnClickListener() {
      @Override
      public void onClick(View view) {
        Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
            .setAction("Action", null).show();
      }
    });
    */
    DrawerLayout drawer = mainBinding.drawerLayout;
    //findViewById(R.id.drawer_layout);
    NavigationView navigationView = mainBinding.navView;
    //findViewById(R.id.nav_view);

    userViewModel.getCurrentUser().observe(MainActivity.this, new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        App.PREFERENCE.updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        App.PREFERENCE.updateLong(AppPreferences.CURRENT_USER_ID, user.getId());
        ((TextView) drawer.findViewById(R.id.user_display_name))
            .setText(user.getUsername());
        ((TextView) drawer.findViewById(R.id.user_email))
            .setText(user.getEmail());
        ((Button) drawer.findViewById(R.id.user_edit_button)).setOnClickListener(
            new OnClickListener() {
              @Override
              public void onClick(final View v) {
                Toasty.info(v.getContext(), "I have been clicked. Soon i will edit you").show();
              }
            });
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
   navController.addOnDestinationChangedListener(new OnDestinationChangedListener() {
     @Override
     public void onDestinationChanged(@NonNull final NavController controller,
         @NonNull final NavDestination destination, @Nullable final Bundle arguments) {
       AppLogger.info(TAG,
           "Current location is " + destination.getId() + " label= " +destination.getLabel());
       if(destination.getId() == R.id.navigation_shopping_list_items){
         ((Button)mainBinding.getRoot().findViewById(R.id.ads_view)).setVisibility(View.GONE);
         Toasty.info(MainActivity.this, "here").show();
       }
     }
   });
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
}
