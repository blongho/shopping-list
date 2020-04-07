package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.controller.ItemController;
import com.blongho.householdexpenses.databinding.FragmentAddItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;

import es.dmoral.toasty.Toasty;


public class AddItemFragment extends Fragment {
    private static final String TAG = "AddItemFragment";

    public AddItemFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        FragmentAddItemBinding binding = FragmentAddItemBinding.inflate(inflater, container, false);
        final ItemViewModel itemViewModel =
                new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
        final String[] choices = getResources().getStringArray(R.array.categories);
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                requireActivity().getApplicationContext(),
                android.R.layout.simple_list_item_1, choices);
        final AutoCompleteTextView textView = binding.navigationAddItem.itemEditCategory;
        textView.setAdapter(adapter);
        textView.setOnClickListener(v-> textView.showDropDown());
        binding.setItem(new Item());
        itemViewModel.getEditableItem().observe(getViewLifecycleOwner(), binding::setItem);

        ItemController controller = new ItemController(binding.navigationAddItem);

        ((Button) binding.navigationAddItem.itemEditAddButton).setText(R.string.add);
        ((Button) binding.navigationAddItem.itemEditAddButton).setOnClickListener(v -> {
            if (controller.isValid()) {
                Item it = binding.getItem();
                itemViewModel.insert(it);
                Navigation.findNavController(v).navigateUp();
                Toasty.success(requireContext(), "Item [" + it.getName() + "] inserted").show();
            }
        });
        binding.setLifecycleOwner(getActivity());
        return binding.getRoot();
    }
}
