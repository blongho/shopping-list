package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;
import com.blongho.householdexpenses.databinding.FragmentEditItemBinding;
import com.blongho.householdexpenses.model.Item.ItemCategory;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class EditItemFragment extends Fragment {

  FragmentEditItemBinding binding;
  private AutoCompleteTextView autoCompleteTextView;
  private ItemViewModel itemViewModel;
  private final List<String> choices = new ArrayList<String>();

  public EditItemFragment() {
    // Required empty public constructor
  }


  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = FragmentEditItemBinding.inflate(inflater, container, false);
    autoCompleteTextView = (AutoCompleteTextView) binding.navigationEditItem.itemEditCategory;

    //View root = inflater.inflate(R.layout.fragment_edit_item, container, false);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);

    itemViewModel.getSelectedItem().observe(requireActivity(), item -> binding.setItem(item));
    populateChoices();
    // return root;
    return binding.getRoot();
  }

  private void populateChoices() {
    final Field[] categories = ItemCategory.class.getDeclaredFields();
    for (final Field category : categories) {
      choices.add(AppUtils.toSentenceCase(category.getName()));
    }
    final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
        requireActivity().getApplicationContext(),
        android.R.layout.simple_dropdown_item_1line, choices);
    autoCompleteTextView.setAdapter(adapter);
    autoCompleteTextView.setListSelection(choices.indexOf(binding.getItem().getCategory()));
  }

  public void update() {
    itemViewModel.update(binding.getItem());
  }
}
