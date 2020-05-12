package com.blongho.householdexpenses.fragment;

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
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.LayoutFragmentEditItemBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import es.dmoral.toasty.Toasty;
import java.util.Date;

public class EditItemFragment extends Fragment implements OnItemSelectedListener,
    OnEditorActionListener {

  private static final String TAG = "EditItemFragment";
  private LayoutFragmentEditItemBinding binding;
  private ItemViewModel itemViewModel;
  private ShoppingListController listController;
  private ShoppingListViewModel listViewModel;
  private ArrayAdapter<CharSequence> adapter;
  private Spinner spinner;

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
    spinner = binding.navigationEditItem.itemEditCategory;
    adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), item -> {
      binding.setItem(item);
      AppLogger.info(TAG, "onChanged: " + item);
      spinner.setSelection(adapter.getPosition(item.getCategory()));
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
    costUpdater();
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
        binding.navigationEditItem.itemEditName.setError(getString(R.string.error_item_name_empty));
        Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }
      binding.getItem().setUpdatedAt(new Date());
      itemViewModel.update(binding.getItem());
      Navigation.findNavController(requireView()).navigateUp();
    });
  }

  @Override
  public void onItemSelected(final AdapterView<?> parent, final View view, final int position,
      final long id) {
    binding.getItem().setCategory((String) spinner.getSelectedItem());
    spinner.setSelection(position);
    AppLogger.info(TAG, "onItemSelected: " + binding.getItem());
  }

  @Override
  public void onNothingSelected(final AdapterView<?> parent) {

  }

  private void costUpdater() {
    binding.navigationEditItem.itemEditUnitCost.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        final String quantity = binding.navigationEditItem.itemEditQuantity.getText().toString();
        final double items = quantity.isEmpty() ? 0 : Double.parseDouble(quantity);
        final double unitCost = s.toString().isEmpty() ? 0 : Double.parseDouble(s.toString());
        binding.getItem().setUnitCost(unitCost);
        binding.getItem().setQuantity((int) items);
        binding.getItem().setCost(unitCost * items);
      }

      @Override
      public void afterTextChanged(final Editable s) {

      }
    });

    binding.navigationEditItem.itemEditQuantity.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        final String unit = binding.navigationEditItem.itemEditUnitCost.getText().toString();
        final double unitCost = unit.isEmpty() ? 0 : Double.parseDouble(unit);
        final double quantity = s.toString().isEmpty() ? 0 : Double.parseDouble(s.toString());
        binding.getItem().setUnitCost(unitCost);
        binding.getItem().setQuantity((int) quantity);
        binding.getItem().setCost(unitCost * quantity);
      }

      @Override
      public void afterTextChanged(final Editable s) {

      }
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
}