package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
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
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.App;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.LayoutFragmentCreateShoppingListBinding;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppPreferences;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.List;

public class CreateShoppingListFragment extends Fragment implements OnEditorActionListener {

  private static final String TAG = "CreateShoppingListFragm";
  private LayoutFragmentCreateShoppingListBinding binding;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private ShoppingListController listController;
  private String action;
  public static final String EDITABLE_LIST = "list_to_edit";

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

      App.PREFERENCE.updateString(EDITABLE_LIST, shoppingList);

      binding.editTextDialogInputTitle
          .setText(getString(R.string.edit_list, binding.getShoppingList().getName()));
      binding.buttonCreateList.setText(getString(R.string.edit));
      binding.editTextDialogInputValue.setText(binding.getShoppingList().getName());
      binding.editTextDialogInputValue.addTextChangedListener(listNameWatcher);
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
          App.PREFERENCE
              .updateString(AppPreferences.CURRENT_USER_NAME, user.getUsername());
        }
      }
    });
    binding.setLifecycleOwner(requireActivity());
  }

  public void proceedFurther() {
    final String value =
        binding.editTextDialogInputValue.getText().toString();
    if (value.trim().isEmpty()) {
      binding.listNameContainer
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
        App.PREFERENCE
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
        binding.listNameContainer
            .setError(getString(R.string.error_duplicate_shopping_list));
      }
    });

  }

  /**
   * Warn if the name is empty
   * <p>If the name changed, check if there is any other list that has that name</p>
   * <p>If the name does not change, just go back</p>
   */
  private void performEdit() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final ShoppingList shoppingList = binding.getShoppingList();
      final String editedName = binding.editTextDialogInputValue.getText().toString();
      if (TextUtils.isEmpty(editedName)) {
        binding.listNameContainer.setError(getString(R.string.error_empty_shopping_list));
      } else {

        if (editedName.length() <= getResources()
            .getInteger(R.integer.max_item_name_length)) {
          binding.listNameContainer.setError(null);
        }
        if (binding.listNameContainer.getError() != null) {
          return;
        }
        final String receivedName = App.PREFERENCE.getString(EDITABLE_LIST, "");
        List<ShoppingList> lists = userViewModel.getShoppingLists((int) binding.getUser().getId());

        if (receivedName.equalsIgnoreCase(shoppingList.getName())) {
          setAction(null);
          Navigation.findNavController(binding.getRoot())
              .navigateUp();
          Toasty.info(binding.getRoot().getContext(), getString(R.string.info_no_changes_made_on,
              binding.getShoppingList().getName())).show();
        } else {
          final boolean wantToCheat =
              Stream.of(lists).anyMatch(sh -> sh.getName().equalsIgnoreCase(editedName));
          if (wantToCheat) {
            binding.listNameContainer.setError(getString(R.string.error_duplicate_shopping_list));
          } else { // name is actually changed to something else
            binding.getShoppingList().setUpdatedAt(new Date());
            listViewModel.update(binding.getShoppingList());
            setAction(null);
            Navigation.findNavController(binding.getRoot())
                .navigateUp();
          }
        }

      }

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

  private final TextWatcher listNameWatcher = new TextWatcher() {
    @Override
    public void beforeTextChanged(final CharSequence s, final int start, final int count,
        final int after) {

    }

    @Override
    public void onTextChanged(final CharSequence s, final int start, final int before,
        final int count) {
      if (s.length() == 0) {
        binding.listNameContainer.setError(getString(R.string.error_empty_shopping_list));
      }
      if (s.length() > requireContext().getResources().getInteger(R.integer.max_item_name_length)) {
        binding.listNameContainer.setError(getString(R.string.error_shopping_list_name_too_long));
      }

    }

    @Override
    public void afterTextChanged(final Editable s) {
      if (!TextUtils.isEmpty(s.toString())) {
        if (s.length() > 0 && s.length() < getResources()
            .getInteger(R.integer.max_item_name_length)) {
          binding.listNameContainer.setError(null);
        }
      }
    }
  };
}
