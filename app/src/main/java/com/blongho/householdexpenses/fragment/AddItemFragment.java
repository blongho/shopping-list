package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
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
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.databinding.FragmentAddItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.service.UpdateCrossTableService;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import es.dmoral.toasty.Toasty;


public class AddItemFragment extends Fragment implements OnItemSelectedListener {

  private static final String TAG = "FragmentAddItem";
  private ItemController itemController;
  private ItemViewModel itemViewModel;
  private ShoppingListViewModel listViewModel;
  private FragmentAddItemBinding binding;
  private Spinner spinner;

  public AddItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    if (listViewModel.count() == 0) {
      Navigation.findNavController(requireView()).navigate(AddItemFragmentDirections.actionNavigationAddItemToNavigationCreateShoppingList());
    }
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    binding = FragmentAddItemBinding.inflate(inflater, container, false);
    setHasOptionsMenu(true);

    Log.i(TAG, "onCreateView: Shopping lists: " + listViewModel.count() + " " + listViewModel
        .selectById(1));
    spinner = (Spinner) binding.navigationAddItem.itemEditCategory;
    final ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.setEditableItem(binding.getItem());
    itemViewModel.getEditableItem().observe(getViewLifecycleOwner(), binding::setItem);

    itemController = new ItemController(binding.navigationAddItem, itemViewModel);
    binding.navigationAddItem.updatedContainer.setVisibility(View.GONE);
    binding.navigationAddItem.createdBlock.setVisibility(View.GONE);

    binding.setLifecycleOwner(getActivity());
    return binding.getRoot();
  }

  @Override
  public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
    inflater.inflate(R.menu.menu_edit_item, menu);
    ((MenuItem) menu.findItem(R.id.menu_save_item)).setTitle(R.string.hint_add);
    super.onCreateOptionsMenu(menu, inflater);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_save_item:
        if (itemController.isValid()) {
          if (itemController.isUniqueItem()) {
            final Item it = binding.getItem();
            itemViewModel.insert(it);
            Navigation.findNavController(requireView()).navigateUp();
            Toasty.success(requireContext(), it + " inserted").show();
            UpdateCrossTableService
                .insert(requireActivity().getApplication(), "Shopping list", it.getName());
          }
        }
        break;
      case R.id.menu_clear_item:
        itemController.clearFields();
        break;
      default:
        return super.onOptionsItemSelected(item);

    }
    return super.onOptionsItemSelected(item);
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

}
