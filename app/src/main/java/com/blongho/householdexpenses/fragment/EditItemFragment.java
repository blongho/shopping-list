package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.databinding.FragmentEditItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import es.dmoral.toasty.Toasty;
import java.util.ArrayList;
import java.util.List;

public class EditItemFragment extends Fragment {

  private static final String TAG = "EditItemFragment";
  private FragmentEditItemBinding binding;
  private AutoCompleteTextView autoCompleteTextView;
  private ItemViewModel itemViewModel;
  public EditItemFragment() {
    // Required empty public constructor
  }


  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentEditItemBinding.inflate(inflater, container, false);
    autoCompleteTextView = (AutoCompleteTextView) binding.navigationEditItem.itemEditCategory;

    //View root = inflater.inflate(R.layout.fragment_edit_item, container, false);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), new Observer<Item>() {
      @Override
      public void onChanged(final Item item) {
        binding.setItem(item);
        final String[] choices = getResources().getStringArray(R.array.categories);
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
            requireActivity().getApplicationContext(),
            android.R.layout.simple_dropdown_item_1line, choices);
        autoCompleteTextView.setAdapter(adapter);
      }
    });
    //populateChoices();
    // return root;
    return binding.getRoot();
  }

  public void update() {
    Toasty.success(requireContext(), binding.getItem().toString()).show();
    itemViewModel.update(binding.getItem());
    Log.i(TAG, "update: " + binding.getItem().toString());
    binding.navigationEditItem.itemEditName.setText("empty");

    AppUtils.info(binding.getItem().toString());

  }
}