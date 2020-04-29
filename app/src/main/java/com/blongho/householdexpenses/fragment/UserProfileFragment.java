package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.databinding.LayoutFragmentUserProfileBinding;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.viewmodel.UserViewModel;


/**
 * A simple {@link Fragment} subclass.
 */
public class UserProfileFragment extends Fragment {

  private LayoutFragmentUserProfileBinding binding;
  private UserViewModel userViewModel;
  private static final String TAG = "UserProfileFragment";

  public UserProfileFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    Log.i(TAG, "onCreate: ");
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentUserProfileBinding.inflate(inflater, container, false);
    Log.i(TAG, "onCreateView: ");
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    Log.i(TAG, "onActivityCreated: ");
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        Log.i(TAG, "onChanged: Current user before null check " + user);

        if (user != null) {
          Log.i(TAG, "onChanged: Current user " + user);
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
