package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.MainActivity;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.LayoutFragmentCreateShoppingListBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppLogger;
import com.blongho.householdexpenses.util.AppPreferences;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;

public class CreateShoppingListFragment extends Fragment implements OnEditorActionListener {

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
    final String action = CreateShoppingListFragmentArgs.fromBundle(requireArguments())
        .getCommand();
    AppLogger.info(TAG, "onCreateView: action here is = " + action);
    binding.editTextDialogInputValue.setOnEditorActionListener(this);
    setAction(action);
    if (action.equalsIgnoreCase("edit")) {
      final String shoppingList = CreateShoppingListFragmentArgs.fromBundle(requireArguments())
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
          MainActivity.PREFERENCE
              .updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        }
      }
    });
    binding.setLifecycleOwner(requireActivity());
  }

  public void cancelAction() {
    Navigation.findNavController(requireView())
        .navigate(CreateShoppingListFragmentDirections.actionNavigationCreateShoppingListPop());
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

    final ShoppingList list = new ShoppingList(value, binding.getUser().getId());
    switch (getAction().toLowerCase()) {
      case "create":
        performCreate(value, list);
        break;
      case "edit":
        performEdit();
        break;
    }
  }

  private String getAction() {
    return action;
  }

  private void setAction(final String action) {
    this.action = action;
  }


  private void performCreate(final String value, final ShoppingList list) {
    new Handler(Looper.getMainLooper()).post(() -> {
      if (listController.isValid(value)) {
        AppLogger.info(TAG, "Creating a shopping list");
        listViewModel.insert(list);
        MainActivity.PREFERENCE
            .updateString(AppPreferences.CURRENT_SHOPPING_LIST,
                list.getName());
        //listViewModel.setCurrentList(listViewModel.getCurrentShoppingList());
        Toasty
            .success(requireContext(),
                list.getName() + " " + getString(R.string.info_list_created))
            .show();
        Navigation.findNavController(binding.getRoot()).navigateUp();
        setAction(null);
      } else {
        binding.editTextDialogInputValue
            .setError(getString(R.string.error_duplicate_shopping_list));
        Toasty.warning(binding.getRoot().getContext(), R.string.error_duplicate_shopping_list)
            .show();
      }
    });

  }

  private void performEdit() {
    new Handler(Looper.getMainLooper()).post(() -> {
      AppLogger.info(TAG, "proceedFurther: Editing a shopping list");
      //final String arg = binding.getShoppingList().getName();
      final ShoppingList shoppingList = binding.getShoppingList();
      AppLogger.info(TAG, "Current shopping list is " + shoppingList);
      listViewModel.update(binding.getShoppingList());
      setAction(null);
      Navigation.findNavController(binding.getRoot())
          .navigate(R.id.action_global_shoppingListGalleryFragment);
    });
  }

  /**
   * Called when an action is being performed.
   *
   * @param v The view that was clicked.
   * @param actionId Identifier of the action.  This will be either the identifier you supplied, or
   * {@link EditorInfo#IME_NULL EditorInfo.IME_NULL} if being called due to the enter key being
   * pressed.
   * @param event If triggered by an enter key, this is the event; otherwise, this is null.
   * @return Return true if you have consumed the action, else false.
   */
  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE
        || actionId == EditorInfo.IME_ACTION_GO) {
      proceedFurther();
      return true;
    }
    return false;
  }
}
