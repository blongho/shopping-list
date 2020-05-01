package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.LayoutFragmentCreateShoppingListBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;

public class CreateShoppingListFragment extends Fragment {

  private static final String TAG = "CreateShoppingListFragm";
  private LayoutFragmentCreateShoppingListBinding binding;
  private ShoppingListViewModel shoppingListViewModel;
  private UserViewModel userViewModel;
  private ShoppingListController listController;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setRetainInstance(true);
    shoppingListViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listController = new ShoppingListController(shoppingListViewModel);
  }

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    binding = LayoutFragmentCreateShoppingListBinding
        .inflate(inflater, container, false);
    binding.setFragment(this);

    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        binding.setUser(user);
        Log.i(TAG, "onCreate: Current user " + user);
        if (user != null) {
          new AppPreferences(requireContext())
              .updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        }
      }
    });
    binding.setLifecycleOwner(requireActivity());
  }

  public void cancelAction() {
    Navigation.findNavController(requireView()).navigateUp();
    requireActivity().finish();
  }


  public void proceedFurther() {
    final String value =
        binding.navigationCreateShoppingList.editTextDialogInputValue.getText().toString();
    if (value.trim().isEmpty()) {
      binding.navigationCreateShoppingList.editTextDialogInputValue
          .setError(getString(R.string.error_empty_shopping_list));
      return;
    }

    Log.d(TAG, "proceedFurther: current user from binder " + binding.getUser());
    Log.d(TAG,
        "proceedFurther: current user from viewmodel " + userViewModel.getCurrentUser().getValue());
    final ShoppingList list = new ShoppingList(value, binding.getUser().getId());
    list.setCurrent(true);

    new AppPreferences(requireContext()).updateString(AppPreferences.CURRENT_SHOPPING_LIST,
        list.getName());
    shoppingListViewModel.insert(list);
    shoppingListViewModel.setCurrentList(shoppingListViewModel.getCurrentShoppingList());
    Toasty.success(requireContext(), list.getName() + " " + getString(R.string.info_list_created))
        .show();
    Navigation.findNavController(requireView()).navigateUp();
  }
}
