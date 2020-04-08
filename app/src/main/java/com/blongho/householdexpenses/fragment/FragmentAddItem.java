package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.databinding.FragmentAddItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import es.dmoral.toasty.Toasty;


public class FragmentAddItem extends Fragment {

  private static final String TAG = "AddItemFragment";
  private ItemController itemController;
  private ItemViewModel itemViewModel;
  private FragmentAddItemBinding binding;

  public FragmentAddItem() {
    // Required empty public constructor
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentAddItemBinding.inflate(inflater, container, false);
    setHasOptionsMenu(true);
    itemViewModel =
        new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    final String[] choices = getResources().getStringArray(R.array.categories);
    final ArrayAdapter<String> adapter = new ArrayAdapter<>(
        requireActivity().getApplicationContext(),
        android.R.layout.simple_list_item_1, choices);
    final AutoCompleteTextView textView = binding.navigationAddItem.itemEditCategory;
    textView.setAdapter(adapter);
    textView.setOnClickListener(v -> textView.showDropDown());
    //itemViewModel.setEditableItem(new Item());
    binding.setItem(new Item());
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
            Toasty.success(requireContext(), "Item [" + it.getName() + "] inserted").show();
            itemViewModel.refresh();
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

}
