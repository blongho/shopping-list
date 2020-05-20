package com.blongho.shoppinglist;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.blongho.shoppinglist.database.remote.RemoteUserRepository;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppPreferences;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomnavigation.LabelVisibilityMode;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

public class MainActivity extends AppCompatActivity {

  private static final String TAG = "MainActivity";
  AppBarConfiguration appBarConfiguration;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.layout_activity_main);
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

    RemoteUserRepository remoteUserRepository = new RemoteUserRepository(getApplication());
    remoteUserRepository.signInWithEmailAndPassWord("tasse.tufoin@gmail.com", "Faker134", null);

    remoteUserRepository.getLoginSuccess().observe(this, new Observer<Boolean>() {
      @Override
      public void onChanged(final Boolean aBoolean) {
        if (aBoolean) {
          AppLogger.info(TAG, "login successful");
        }
      }
    });
    final UserViewModel viewModel =
        new ViewModelProvider(this).get(UserViewModel.class);

    new Handler(Looper.getMainLooper()).post(() -> {
      viewModel.getCurrentUser().observe(this, user -> {
        App.PREFERENCE.updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        App.PREFERENCE.updateLong(AppPreferences.CURRENT_USER_ID, user.getId());
      });
    });
    FirebaseInstanceId.getInstance().getInstanceId()
        .addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {
          @Override
          public void onComplete(@NonNull Task<InstanceIdResult> task) {
            if (!task.isSuccessful()) {
              Log.w(TAG, "getInstanceId failed", task.getException());
              return;
            }

            // Get new Instance ID token
            String token = task.getResult().getToken();

            // Log
            String msg = getString(R.string.msg_token_fmt, token);
            Log.d(TAG, msg);
          }
        });

    if (Build.VERSION.SDK_INT >= 21) {
      getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); // Navigation
      // bar the soft bottom of some phones like nexus and some Samsung note series
      getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary)); //status bar or
      // the time bar at the top
    }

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
