package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.databinding.LayoutFragmentSettingsRootBinding;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;


public class SettingsRootFragment extends Fragment {

  private static final String TAG = "SettingsRootFragment";
  private LayoutFragmentSettingsRootBinding binding;
  private UserViewModel userViewModel;

  public SettingsRootFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentSettingsRootBinding.inflate(inflater, container, false);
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
    binding.setFragment(SettingsRootFragment.this);
    binding.setLifecycleOwner(requireActivity());
  }

  public void shareApp() {
    Toasty.info(requireContext(), getString(R.string.menu_share_app)).show();
  }

  public void rateApp() {
    Toasty.info(requireContext(), getString(R.string.menu_rate_app)).show();

  }

  public void contactUs() {
    Toasty.info(requireContext(), getString(R.string.menu_contact_us)).show();

  }

  public void privacyPolicy() {
    Toasty.info(requireContext(), getString(R.string.menu_privacy_policy)).show();
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_shoppingListGalleryFragment);
  }

  public void aboutUs() {
    Toasty.info(requireContext(), getString(R.string.menu_about_us)).show();
  }

  public void goToSettings(View v) {
    Navigation.findNavController(v)
        .navigate(SettingsRootFragmentDirections.actionGlobalNavigationSettings());
  }

  public void toToUserProfile(View v) {
    AppLogger.info(TAG, "toToUserProfile: before");
    Navigation.findNavController(v)
        .navigate(SettingsRootFragmentDirections.actionGlobalNavigationUserProfile());
    AppLogger.info(TAG, "toToUserProfile: after");
  }
}
