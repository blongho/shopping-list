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
import com.blongho.householdexpenses.databinding.LayoutFragmentUserProfileBinding;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppLogger;
import com.blongho.householdexpenses.viewmodel.UserViewModel;


/**
 * A simple {@link Fragment} subclass.
 */
public class UserProfileFragment extends Fragment {

  private static final String TAG = "UserProfileFragment";
  private LayoutFragmentUserProfileBinding binding;
  private UserViewModel userViewModel;

  public UserProfileFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    AppLogger.info(TAG, "onCreate: ");
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentUserProfileBinding.inflate(inflater, container, false);
    AppLogger.info(TAG, "onCreateView: ");
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    AppLogger.info(TAG, "onActivityCreated: ");
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        AppLogger.info(TAG, "onChanged: Current user before null check " + user);

        if (user != null) {
          if (user.getUsername().equalsIgnoreCase("username")) {
            Navigation.findNavController(requireView())
                .navigate(R.id.action_global_navigation_auth);
          }
          AppLogger.info(TAG, "onChanged: Current user " + user);
          binding.setUser(user);
          //userViewModel.setCurrentUser(user);
        }
      }
    });
    binding.setLifecycleOwner(requireActivity());

    binding.layoutUserProfile.userProfileButtonSave.setOnClickListener(v -> {
          userViewModel.update(binding.getUser());
          Navigation.findNavController(v).navigateUp();
        }
    );
  }
}
