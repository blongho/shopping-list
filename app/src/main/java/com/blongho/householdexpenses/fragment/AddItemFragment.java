package com.blongho.householdexpenses.fragment;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Messenger;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.BR;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.LayoutFragmentAddItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.service.DatabaseUpdateService;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;

public class AddItemFragment extends Fragment implements OnItemSelectedListener {

  private static final String TAG = "AddItemFragment";
  private ItemViewModel itemViewModel;
  private ShoppingListViewModel listViewModel;
  private LayoutFragmentAddItemBinding binding;
  private Spinner spinner;
  private ShoppingListController listController;
  private UserViewModel userViewModel;

  public AddItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    listController = new ShoppingListController(listViewModel);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }


  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    binding = LayoutFragmentAddItemBinding.inflate(inflater, container, false);
    setHasOptionsMenu(true);

    spinner = (Spinner) binding.navigationAddItem.itemEditCategory;
    ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.getEditableItem().observe(getViewLifecycleOwner(), binding::setItem);
    binding.navigationAddItem.itemEditCreatedBlock.setVisibility(View.GONE);
    binding.navigationAddItem.itemEditUpdatedBlock.setVisibility(View.GONE);
    binding.navigationAddItem.itemEditBoughtBlock.setVisibility(View.GONE);
    binding.setLifecycleOwner(getActivity());
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> {
          if (shoppingList == null) {
            Navigation.findNavController(requireView())
                .navigate(AddItemFragmentDirections
                    .actionNavigationAddItemToNavigationCreateShoppingList());
          }
          binding.setCurrentList(shoppingList);
          Log.i(TAG, "onActivityCreated: current shopping list " + binding.getCurrentList());
        });

    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        binding.setUser(user);
      }
    });

    costUpdater();
  }

  @Override
  public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
    inflater.inflate(R.menu.menu_edit_item, menu);
    menu.findItem(R.id.menu_save_item).setTitle(R.string.hint_add);
    super.onCreateOptionsMenu(menu, inflater);
  }


  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_save_item:
        processItem();
        break;
      case R.id.menu_clear_item:
        binding.navigationAddItem.itemEditName.setError(null);
        binding.setVariable(BR.item, new Item());
        binding.executePendingBindings();
        break;
      default:
        return super.onOptionsItemSelected(item);

    }
    return super.onOptionsItemSelected(item);
  }

  private void processItem() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final String value = binding.navigationAddItem.itemEditName.getText().toString();
      if (value.isEmpty()) {
        binding.navigationAddItem.itemEditName.setError(getString(R.string.error_item_name_empty));
        Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }
      final Item it = binding.getItem();
      final ShoppingList list = binding.getCurrentList();
      if (!listController.isDuplicateItem(it.getName(), list.getId())) {
        itemViewModel.insert(it);
        Toasty.success(requireContext(), it.getName() + " " + getString(R.string.info_inserted))
            .show();
        DatabaseUpdateService
            .insert(requireActivity().getApplication(),
                list.getName(),
                it.getName());
        Navigation.findNavController(requireView()).navigateUp();

      } else {
        Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
      }
    });
  }

  @Override
  public void onItemSelected(final AdapterView<?> parent, final View view, final int position,
      final long id) {
    binding.getItem().setCategory((String) spinner.getSelectedItem());
    //Toasty.info(requireContext(), "Category changed to " + binding.getItem().getCategory()).show();
  }

  @Override
  public void onNothingSelected(final AdapterView<?> parent) {

  }

  @Override
  public void onViewStateRestored(@Nullable final Bundle savedInstanceState) {
    super.onViewStateRestored(savedInstanceState);
    onCreate(savedInstanceState);
  }


  private void costUpdater() {
    binding.navigationAddItem.itemEditUnitCost.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        final String quantity = binding.navigationAddItem.itemEditQuantity.getText().toString();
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

    binding.navigationAddItem.itemEditQuantity.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(final CharSequence s, final int start, final int count,
          final int after) {

      }

      @Override
      public void onTextChanged(final CharSequence s, final int start, final int before,
          final int count) {
        final String unit = binding.navigationAddItem.itemEditUnitCost.getText().toString();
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


}
