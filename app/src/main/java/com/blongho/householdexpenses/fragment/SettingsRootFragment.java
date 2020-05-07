package com.blongho.householdexpenses.fragment;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.BuildConfig;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.databinding.LayoutFragmentSettingsRootBinding;
import com.blongho.householdexpenses.model.ItemCategory;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemCategoryViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.List;


public class SettingsRootFragment extends Fragment {

  private static final String TAG = "SettingsRootFragment";
  private LayoutFragmentSettingsRootBinding binding;
  private UserViewModel userViewModel;
  private ItemCategoryViewModel itemCategoryViewModel;

  public SettingsRootFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemCategoryViewModel =
        new ViewModelProvider(requireActivity()).get(ItemCategoryViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentSettingsRootBinding.inflate(inflater, container, false);
    binding.setFragment(SettingsRootFragment.this);
    binding.setLifecycleOwner(requireActivity());
    itemCategoryViewModel.getAllCategories().observe(getViewLifecycleOwner(),
        new Observer<List<ItemCategory>>() {
          @Override
          public void onChanged(final List<ItemCategory> itemCategories) {
            for (final ItemCategory itemCategory : itemCategories) {
              AppLogger.info(TAG, "category " + itemCategory);
            }
          }
        });
    AppLogger.info(TAG, "Device info: \n" + AppUtils.getDeviceInfo());

    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        binding.setUser(user);
      }
    });

  }

  public void shareApp() {
    new Handler(Looper.getMainLooper()).post(() -> {
      //Toasty.info(requireContext(), getString(R.string.menu_share_app)).show();
      try {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT,
            requireContext().getResources().getString(R.string.app_name));
        String shareMessage = "\nI think you might find this useful\n\n";
        shareMessage = shareMessage + "https://play.google.com/store/apps/details?id="
            + BuildConfig.APPLICATION_ID + "\n\n";
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
        startActivity(Intent.createChooser(shareIntent, "Choose one"));
      } catch (Exception e) {
        AppLogger.error(TAG, e.getMessage());
      }
    });

  }

  @RequiresApi(api = VERSION_CODES.LOLLIPOP)
  public void rateApp() {
    new Handler(Looper.getMainLooper()).post(() -> {
      Uri uri = Uri.parse("market://details?id=" + requireContext().getPackageName());
      Intent intent = new Intent(Intent.ACTION_VIEW, uri);
      intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
          | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET
          | Intent.FLAG_ACTIVITY_NEW_DOCUMENT // requires android 5+
          | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
      try {
        startActivity(intent);
      } catch (ActivityNotFoundException e) {
        startActivity(new Intent(Intent.ACTION_VIEW,
            Uri.parse("http://play.google.com/store/apps/details?id=" + requireContext()
                .getPackageName())));
      }
    });

  }

  public void contactUs() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final Intent intent = new Intent(Intent.ACTION_SENDTO);
      intent.setData(Uri.parse("mailto:")); // only email apps should handle this
      intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.developer_email)});
      intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_from_shopping_list));
      intent.putExtra(Intent.EXTRA_TEXT,
          getString(R.string.prompt_leave_device_info, AppUtils.getDeviceInfo()));
      if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
        startActivity(intent);
      }else{
        Toasty.error(requireContext(), getString(R.string.error_sending_email)).show();
        AppLogger.error(TAG, getString(R.string.error_sending_email));
      }
    });
  }

  public void privacyPolicy() {
    Toasty.info(requireContext(), getString(R.string.menu_privacy_policy)).show();
  }

  public void aboutUs() {
    Toasty.info(requireContext(), getString(R.string.menu_about_us)).show();
  }

  public void goToSettings(View v) {
    Navigation.findNavController(v)
        .navigate(SettingsRootFragmentDirections.actionGlobalNavigationSettings());
  }

  public void toToUserProfile(View v) {
    new Handler(Looper.getMainLooper()).post(() -> {
      AppLogger.info(TAG, "toToUserProfile: before");
      Navigation.findNavController(v)
          .navigate(SettingsRootFragmentDirections.actionGlobalNavigationUserProfile());
      AppLogger.info(TAG, "toToUserProfile: after");
    });
  }
}
