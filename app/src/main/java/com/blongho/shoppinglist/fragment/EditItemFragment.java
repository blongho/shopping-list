package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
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
import com.blongho.shoppinglist.databinding.FragmentEditItemBinding;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AdsUtil;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import es.dmoral.toasty.Toasty;

public class EditItemFragment extends Fragment implements
    OnEditorActionListener, RemoteDatabaseListener<Item> {

  public static final String CURRENT_ITEM = "current_item";
  private static final String TAG = Class.class.getSimpleName().toUpperCase();
  private FragmentEditItemBinding binding;
  private ItemViewModel itemViewModel;
  private ShoppingListViewModel listViewModel;
  private AdsUtil adsUtil;
  private final RemoteDatabaseListener<ShoppingList> remoteDatabaseListenerDbListener = new RemoteDatabaseListener<ShoppingList>() {
    @Override
    public void onSuccess(@Nullable final String message) {
      Toasty.success(requireContext(), message).show();
    }

    @Override
    public void onFailure(final String error) {
      Toasty.error(requireContext(), error).show();
    }

    @Override
    public void onCompletion(final String actionCompleted) {
      Toasty.success(requireContext(), actionCompleted).show();
    }
  };
  private final TextWatcher costWatcher = new TextWatcher() {
    @Override
    public void beforeTextChanged(final CharSequence s, final int start, final int count,
        final int after) {

    }

    @Override
    public void onTextChanged(final CharSequence s, final int start, final int before,
        final int count) {

    }

    @Override
    public void afterTextChanged(final Editable s) {
      final String quantity = binding.navigationEditItem.itemEditQuantity.getText().toString();
      if (quantity.isEmpty() || quantity == null) {
        binding.navigationEditItem.itemEditQuantity.setText("1");
      }
      final String unit_cost = binding.navigationEditItem.itemEditUnitCost.getText().toString();
      if (unit_cost.isEmpty() || unit_cost == null) {
        binding.navigationEditItem.itemEditUnitCost.setText("0");
      }
      double items = 0;
      double unitCost = 0;
      try {
        items = Double.parseDouble(quantity);
        unitCost = Double.parseDouble(unit_cost);
      } catch (NumberFormatException e) {
        AppLogger.error(TAG, "Bad character for number entered");
        /*binding.navigationEditItem.itemEditQuantityHint
            .setError(getString(R.string.error_bad_number_format));*/
      }

      binding.getItem().setUnitCost(unitCost);
      binding.getItem().setQuantity(items);
      binding.getItem().setCost(unitCost * items);
    }
  };

  public EditItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    setHasOptionsMenu(true);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentEditItemBinding.inflate(inflater, container, false);
    adsUtil = new AdsUtil(binding.adsContainer, requireContext());
    // return root;
    itemViewModel.setDatabaseListener(this);
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), item -> {
      binding.setItem(item);
      EntryPoint.PREFERENCE.updateString(CURRENT_ITEM, item.getName());
      //AppLogger.info(TAG, "onChanged: " + item);
    });

    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> binding.setCurrentList(shoppingList));
    binding.setLifecycleOwner(getActivity());
    binding.navigationEditItem.itemEditUnitCost.setOnEditorActionListener(this);
    binding.navigationEditItem.itemEditQuantity.setOnEditorActionListener(this);
    binding.navigationEditItem.itemEditUnitCost.addTextChangedListener(costWatcher);
    binding.navigationEditItem.itemEditQuantity.addTextChangedListener(costWatcher);
    binding.navigationEditItem.itemEditDescription.requestFocus();

    itemNameWatcher();
    binding.adsContainer.post(() -> adsUtil.loadBanner());
    listViewModel.setDatabaseListener(remoteDatabaseListenerDbListener);
  }

  private void itemNameWatcher() {
    binding.navigationEditItem.itemEditName.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {
      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        if (s.length() > getResources().getInteger(R.integer.max_item_name_length)) {
          binding.navigationEditItem.itemEditNameField
              .setError(getString(R.string.error_item_name_long));
        }
        if (s.length() == 0) {
          binding.navigationEditItem.itemEditNameField
              .setError(getString(R.string.error_item_name_empty));
        }
      }

      @Override
      public void afterTextChanged(final Editable s) {
        if (s.length() > 0 && s.length() < getResources()
            .getInteger(R.integer.max_item_name_length)) {
          binding.navigationEditItem.itemEditNameField.setError(null);
        }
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

  @Override
  public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
    inflater.inflate(R.menu.menu_edit_item, menu);
    super.onCreateOptionsMenu(menu, inflater);

  }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    if (item.getItemId() == R.id.menu_save_item) {
      processItem();
      return true;
    } else {
      return super.onOptionsItemSelected(item);
    }
  }

  private void processItem() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final String value = binding.navigationEditItem.itemEditName.getText().toString();
      if (value.isEmpty()) {
        //binding.navigationEditItem.itemEditName.setError(getString(R.string
        // .error_item_name_empty));
        binding.navigationEditItem.itemEditNameField
            .setError(getString(R.string.error_item_name_empty));
        // Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }
      if (value.length() <= getResources().getInteger(R.integer.max_item_name_length)) {
        binding.navigationEditItem.itemEditNameField.setError(null);
      }
      if (binding.navigationEditItem.itemEditNameField.getError() != null) {
        return;
      }
      if (binding.navigationEditItem.itemEditDescription.getText().length()
          > getResources().getInteger(R.integer.max_item_description_length)) {
        binding.navigationEditItem.itemEditDescription
            .setError(getString(R.string.error_item_description_too_long));
        return;
      }

      // binding.getItem().setUpdatedAt(new Date());
      itemViewModel.update(binding.getItem());
      Navigation.findNavController(requireView()).navigateUp();
    });
  }

  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE
        || actionId == EditorInfo.IME_ACTION_GO) {
      processItem();
      return true;
    }
    return false;
  }


  /**
   * On success.
   *
   * @param message the success message
   */
  @Override
  public void onSuccess(@Nullable final String message) {
    Toasty.success(requireContext(), message).show();
  }

  /**
   * On failure.
   *
   * @param error the error
   */
  @Override
  public void onFailure(final String error) {
    Toasty.error(requireContext(), error).show();
  }

  /**
   * On completion.
   */
  @Override
  public void onCompletion(final String actionCompleted) {
    Toasty.info(requireContext(), actionCompleted).show();
  }
}