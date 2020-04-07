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
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.databinding.FragmentEditItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;

public class EditItemFragment extends Fragment {

    private static final String TAG = "EditItemFragment";
    private FragmentEditItemBinding binding;
    private AutoCompleteTextView autoCompleteTextView;
    private ItemViewModel itemViewModel;
    private ItemController itemController;

    public EditItemFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentEditItemBinding.inflate(inflater, container, false);
        setHasOptionsMenu(true);
        autoCompleteTextView = (AutoCompleteTextView) binding.navigationEditItem.itemEditCategory;
        itemController = new ItemController(binding.navigationEditItem);
       /* binding.navigationEditItem.itemEditAddButton.setVisibility(View.GONE);
        binding.navigationEditItem.itemEditAddButton.setOnClickListener(v -> {
            if (itemController.isValid()) {
                final Item currentItem = binding.getItem();
                itemViewModel.update(currentItem);
                Navigation.findNavController(v).navigateUp();
            }
        });*/


        itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        itemViewModel.getSelectedItem().observe(getViewLifecycleOwner(), new Observer<Item>() {
            @Override
            public void onChanged(final Item item) {
                binding.setItem(item);
                final String[] choices = getResources().getStringArray(R.array.categories);
                final ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        requireActivity().getApplicationContext(),
                        android.R.layout.simple_list_item_1, choices);
                autoCompleteTextView.setAdapter(adapter);
                autoCompleteTextView.setOnClickListener(v -> autoCompleteTextView.showDropDown());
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
                    final Item currentItem = binding.getItem();
                    itemViewModel.update(currentItem);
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
}