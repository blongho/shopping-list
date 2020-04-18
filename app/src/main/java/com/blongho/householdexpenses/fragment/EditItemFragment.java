package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.controller.ShoppingListController;
import com.blongho.householdexpenses.databinding.FragmentEditItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;

public class EditItemFragment extends Fragment implements OnItemSelectedListener {

  private static final String TAG = "EditItemFragment";
  private FragmentEditItemBinding binding;
  private ItemViewModel itemViewModel;
  private ItemController itemController;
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
    binding = FragmentEditItemBinding.inflate(inflater, container, false);
    binding.navigationEditItem.itemEditShoppingListNameBlock.setVisibility(View.GONE);
    binding.navigationEditItem.divider2.setVisibility(View.GONE);
    // return root;
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    spinner = (Spinner) binding.navigationEditItem.itemEditCategory;
    adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), item -> {
      binding.setItem(item);
      Log.i(TAG, "onChanged: " + item);
      spinner.setSelection(adapter.getPosition(item.getCategory()));
    });
    itemController = new ItemController(binding.navigationEditItem, itemViewModel);

    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        binding.setCurrentList(shoppingList);
      }
    });
    binding.setLifecycleOwner(getActivity());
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
      case R.id.menu_clear_item:
        itemController.clearFields();
        break;
      default:
        return super.onOptionsItemSelected(item);

    }
    return super.onOptionsItemSelected(item);
  }

  private void processItem() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final Item current = binding.getItem();
      final ShoppingList currentList = binding.getCurrentList();
      if (!itemController.isValid()) {
        return;
      }
      itemViewModel.update(binding.getItem());
      Navigation.findNavController(requireView()).navigateUp();
    });
  }

  @Override
  public void onItemSelected(final AdapterView<?> parent, final View view, final int position,
      final long id) {
    binding.getItem().setCategory((String) spinner.getSelectedItem());
    spinner.setSelection(position);
    Log.i(TAG, "onItemSelected: " + binding.getItem());
  }

  @Override
  public void onNothingSelected(final AdapterView<?> parent) {

  }
}