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
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.databinding.FragmentEditItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;

public class EditItemFragment extends Fragment implements OnItemSelectedListener {

  private static final String TAG = "EditItemFragment";
  private FragmentEditItemBinding binding;
  private ItemViewModel itemViewModel;
  private ItemController itemController;
  private ArrayAdapter<CharSequence> adapter;
  private  Spinner spinner;
  public EditItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentEditItemBinding.inflate(inflater, container, false);
    setHasOptionsMenu(true);
    itemController = new ItemController(binding.navigationEditItem, itemViewModel);
    spinner =(Spinner) binding.navigationEditItem.itemEditCategory;
    adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), new Observer<Item>() {
      @Override
      public void onChanged(final Item item) {
        binding.setItem(item);
        spinner.setSelection(adapter.getPosition(item.getCategory()));
      }
    });
    // return root;
    binding.setLifecycleOwner(getActivity());
    return binding.getRoot();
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
        if (itemController.isValid()) {
          itemViewModel.update(binding.getItem());
          Navigation.findNavController(requireView()).navigateUp();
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
    binding.getItem().setCategory((String)spinner.getSelectedItem());
    Log.i(TAG, "onItemSelected: " + spinner.getSelectedItem());
  }

  @Override
  public void onNothingSelected(final AdapterView<?> parent) {

  }
}