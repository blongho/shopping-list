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
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.FragmentCreateShoppingListBinding;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.PreferenceUtil;
import com.blongho.shoppinglist.util.Utils;
import com.blongho.shoppinglist.viewmodel.RemoteUserViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.util.Date;
import java.util.Objects;

public class CreateShoppingListFragment extends Fragment implements OnEditorActionListener,
    RemoteDatabaseListener<ShoppingList> , AuthListener {

  public static final String EDITABLE_LIST = "list_to_edit";
  private static final String TAG = CreateShoppingListFragment.class.getSimpleName().toUpperCase();
  private FragmentCreateShoppingListBinding binding;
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
  private ShoppingListViewModel listViewModel;
  private RemoteUserViewModel userViewModel;
  //private UserViewModel userViewModel;
  private ShoppingListController listController;
  private String action;
  private AdsUtil adsUtil;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    setRetainInstance(true);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(RemoteUserViewModel.class);
    listController = new ShoppingListController(listViewModel);
  }

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    binding = FragmentCreateShoppingListBinding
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

      EntryPoint.PREFERENCE.updateString(EDITABLE_LIST, shoppingList);

      binding.editTextDialogInputTitle
          .setText(getString(R.string.edit_list, binding.getShoppingList().getName()));
      binding.buttonCreateList.setText(getString(R.string.edit));
      binding.editTextDialogInputValue.setText(binding.getShoppingList().getName());
      binding.editTextDialogInputValue.addTextChangedListener(listNameWatcher);
    }
    adsUtil = new AdsUtil(binding.adsContainer, requireContext());
    AppLogger.info(TAG, "onCreateView()");
    listViewModel.setDatabaseListener(this);
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_auth);
        AppLogger.error(TAG, "onChanged: Current user is null");
      } else {
        AppLogger.info(TAG, "Current user " + user.getId());
        binding.setUser(user);
        binding.adsContainer.post(() -> adsUtil.loadBanner());
        binding.setLifecycleOwner(requireActivity());
        binding.editTextDialogInputValue.requestFocus();
      }
    });
  }

  @Override
  public void onResume() {
    if (adsUtil != null) {
      adsUtil.resume();
    }
    super.onResume();
  }

  @Override
  public void onPause() {
    if (adsUtil != null) {
      adsUtil.pause();
    }
    super.onPause();
  }

  @Override
  public void onDestroy() {
    if (adsUtil != null) {
      adsUtil.destroy();
    }
    super.onDestroy();
  }

  /**
   * Called when an action is being performed.
   *
   * @param v        The view that was clicked.
   * @param actionId Identifier of the action.  This will be either the identifier you supplied, or
   *                 {@link EditorInfo#IME_NULL EditorInfo.IME_NULL} if being called due to the
   *                 enter key being pressed.
   * @param event    If triggered by an enter key, this is the event; otherwise, this is null.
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

  public void proceedFurther() {
    final String value =
        Objects.requireNonNull(binding.editTextDialogInputValue.getText()).toString();
    if (value.trim().isEmpty()) {
      binding.listNameContainer
          .setError(getString(R.string.error_empty_shopping_list));
      return;
    }
    String budget = Objects.requireNonNull(binding.listBudgetValue.getText()).toString();
    if (Double.parseDouble(budget.trim()) < 0) {
      binding.listBudgetContainer.setError(getString(R.string.error_list_budget_negative));
      return;
    }
    AppLogger.info(TAG, "proceedFurther: current user from binder " + binding.getUser().getId());

    switch (getAction().toLowerCase()) {
      case "create":
        createList(value, Double.parseDouble(budget.trim()));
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

  private void createList(final String value, final double budget) {
    if (listController.isValid(value)) {
      AppLogger.info(TAG, "Creating a shopping list");
      final ShoppingList list = new ShoppingList(value, binding.getUser().getId());
      list.setOwner(binding.getUser().getUsername());
      list.setBudget(budget);
      listViewModel.insert(list);
      EntryPoint.PREFERENCE
          .updateString(PreferenceUtil.CURRENT_SHOPPING_LIST,
              list.getName());

      listViewModel.setCurrentList(listViewModel.selectByName(value));
      Navigation.findNavController(binding.getRoot())
          .navigate(R.id.action_global_navigation_fragment_shopping_list_details);
      setAction(null);
    } else {
      binding.listNameContainer
          .setError(getString(R.string.error_duplicate_shopping_list));
    }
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
        shoppingList.setUpdatedAt(new Date());
        listViewModel.update(shoppingList);
        listViewModel.setCurrentList(shoppingList);
        Navigation.findNavController(binding.getRoot())
            .navigateUp();
        setAction(null);
      }

    });
  }

  /**
   * On success.
   *
   * @param shoppingList the t
   */
  @Override
  public void onSuccess(@Nullable final ShoppingList shoppingList) {
    Toasty.info(requireContext(), shoppingList.getName() + " added successfully").show();
  }

  /**
   * On failure.
   *
   * @param error the error
   */
  @Override
  public void onFailure(final String error) {
    Toasty.error(requireContext(), "An error occured " + error).show();
  }

  /**
   * On completion.
   */
  @Override
  public void onCompletion() {
    Toasty.info(requireContext(), "Task completed").show();
  }

  /***
   * A failure occured
   * @param error What is the error message
   */
  @Override
  public void onAuthFailure(final String error) {

  }

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  @Override
  public void onAuthSuccess(final FirebaseUser firebaseUser) {
    final User user = Utils.userFromFirebaseUser(firebaseUser);
    Toasty.info(requireContext(), "Current user is " + user.toString()).show();
  }

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  @Override
  public void onAuthCompleted(final String what) {

  }
}
