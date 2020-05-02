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
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.LayoutFragmentCreateShoppingListBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;

public class CreateShoppingListFragment extends Fragment {

  private static final String TAG = "CreateShoppingListFragm";
  private LayoutFragmentCreateShoppingListBinding binding;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private ShoppingListController listController;
  private String action;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    setRetainInstance(true);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listController = new ShoppingListController(listViewModel);
  }

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {

    binding = LayoutFragmentCreateShoppingListBinding
        .inflate(inflater, container, false);
    binding.setFragment(this);
    binding.setShoppingList(new ShoppingList());
    final String action = CreateShoppingListFragmentArgs.fromBundle(getArguments()).getCommand();
    AppLogger.info(TAG, "onCreateView: action here is = " + action);
    setAction(action);
    if (action.equalsIgnoreCase("edit")) {
      final String shoppingList = CreateShoppingListFragmentArgs.fromBundle(getArguments())
          .getList();
      final ShoppingList list = listViewModel.selectByName(shoppingList.toLowerCase());
      binding.setShoppingList(list);
      binding.editTextDialogInputTitle
          .setText(getString(R.string.edit_list, binding.getShoppingList().getName()));
      binding.buttonCreateList.setText(getString(R.string.edit));
      binding.editTextDialogInputValue.setText(binding.getShoppingList().getName());
    }
    return binding.getRoot();
  }


  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);

    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        binding.setUser(user);
        AppLogger.info(TAG, "onCreate: Current user " + user);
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
        binding.editTextDialogInputValue.getText().toString();
    if (value.trim().isEmpty()) {
      binding.editTextDialogInputValue
          .setError(getString(R.string.error_empty_shopping_list));
      return;
    }
    AppLogger.info(TAG, "proceedFurther: current user from binder " + binding.getUser());
    AppLogger.info(TAG,
        "proceedFurther: current user from viewmodel " + userViewModel.getCurrentUser().getValue());

    final ShoppingList list = new ShoppingList(value, binding.getUser().getId());
    if (listController.isValid(value)) {
      switch (getAction().toLowerCase()) {
        case "create":
          AppLogger.info(TAG, "Creating a shopping list");
          if (!list.isCurrent()) {  // This
            list.setCurrent(true);
          }
          listViewModel.insert(list);
          new AppPreferences(requireContext()).updateString(AppPreferences.CURRENT_SHOPPING_LIST,
              list.getName());
          listViewModel.setCurrentList(listViewModel.getCurrentShoppingList());
          Toasty
              .success(requireContext(),
                  list.getName() + " " + getString(R.string.info_list_created))
              .show();
          Navigation.findNavController(binding.getRoot()).navigateUp();
          setAction(null);
          break;
        case "edit":
          AppLogger.info(TAG, "proceedFurther: Editing a shopping list");
          //final String arg = binding.getShoppingList().getName();
          final ShoppingList shoppingList = binding.getShoppingList();
          AppLogger.info(TAG, "Current shopping list is " + shoppingList);
          listViewModel.update(binding.getShoppingList());
          if (shoppingList.isCurrent()) {
            listViewModel.setCurrentList(shoppingList);
          }
          setAction(null);
          Navigation.findNavController(binding.getRoot())
              .navigate(R.id.action_global_shoppingListGalleryFragment);
      }

    } else {
      binding.editTextDialogInputValue
          .setError(getString(R.string.error_duplicate_shopping_list));
      Toasty.warning(binding.getRoot().getContext(), R.string.error_duplicate_shopping_list).show();
    }

  }

  private String getAction() {
    return action;
  }

  private void setAction(final String action) {
    this.action = action;
  }
}
