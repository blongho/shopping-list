package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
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
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.shoppinglist.App;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.LayoutFragmentEditItemBinding;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import java.util.Date;

public class EditItemFragment extends Fragment implements
    OnEditorActionListener {

  public static final String CURRENT_ITEM = "current_item";
  private static final String TAG = "EditItemFragment";
  private LayoutFragmentEditItemBinding binding;
  private ItemViewModel itemViewModel;
  private ShoppingListController listController;
  private ShoppingListViewModel listViewModel;

  public EditItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    listController = new ShoppingListController(listViewModel);
    setHasOptionsMenu(true);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentEditItemBinding.inflate(inflater, container, false);

    // return root;
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), item -> {
      binding.setItem(item);
      App.PREFERENCE.updateString(CURRENT_ITEM, item.getName());
      //AppLogger.info(TAG, "onChanged: " + item);
    });

    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        binding.setCurrentList(shoppingList);
      }
    });
    binding.setLifecycleOwner(getActivity());
    binding.navigationEditItem.itemEditUnitCost.setOnEditorActionListener(this);
    binding.navigationEditItem.itemEditQuantity.setOnEditorActionListener(this);
    binding.navigationEditItem.itemEditUnitCost.addTextChangedListener(costWatcher);
    binding.navigationEditItem.itemEditQuantity.addTextChangedListener(costWatcher);
    itemNameWatcher();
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
        if (!TextUtils.isEmpty(s.toString())) {
          if (s.length() > 0 && s.length() < getResources()
              .getInteger(R.integer.max_item_name_length)) {
            binding.navigationEditItem.itemEditNameField.setError(null);
          }
        }
      }
    });
  }


  @Override
  public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
    inflater.inflate(R.menu.menu_edit_item, menu);
    super.onCreateOptionsMenu(menu, inflater);

  }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_save_item:
        processItem();
        break;
      default:
        return super.onOptionsItemSelected(item);

    }
    return super.onOptionsItemSelected(item);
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
      final String received = App.PREFERENCE.getString(CURRENT_ITEM, "");

      if (!binding.getItem().getName().trim().contentEquals(received.trim())) {
        //AppLogger.info(TAG, "Content equals false");
        if (listController
            .isDuplicateItem(binding.getItem().getName(), binding.getCurrentList().getId())) {
          binding.navigationEditItem.itemEditNameField
              .setError(getString(R.string.error_item_name_duplicate));
          //AppLogger.info(TAG, "Is duplicate");
        }
      } else {
        binding.getItem().setUpdatedAt(new Date());
        itemViewModel.update(binding.getItem());
        Navigation.findNavController(requireView()).navigateUp();
      }
    });
  }

  private final TextWatcher costWatcher = new TextWatcher() {
    @Override
    public void beforeTextChanged(final CharSequence s, final int start, final int count,
        final int after) {

    }

    @Override
    public void onTextChanged(final CharSequence s, final int start, final int before,
        final int count) {
      final String quantity = binding.navigationEditItem.itemEditQuantity.getText().toString();
      final String unit_cost = binding.navigationEditItem.itemEditUnitCost.getText().toString();
      final double items = quantity.trim().isEmpty() ? 0 : Double.parseDouble(quantity);
      final double unitCost = unit_cost.trim().isEmpty() ? 0 : Double.parseDouble(unit_cost);
      binding.getItem().setUnitCost(unitCost);
      binding.getItem().setQuantity((int) items);
      binding.getItem().setCost(unitCost * items);
    }

    @Override
    public void afterTextChanged(final Editable s) {

    }
  };

  @Override
  public boolean onEditorAction(final TextView v, final int actionId, final KeyEvent event) {
    if (actionId == EditorInfo.IME_ACTION_DONE
        || actionId == EditorInfo.IME_ACTION_GO) {
      processItem();
      return true;
    }
    return false;
  }
}