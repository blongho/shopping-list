package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.blongho.householdexpenses.databinding.FragmentCreateShoppingListBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;

public class CreateShoppingListFragment extends Fragment {

  private ShoppingListViewModel shoppingListViewModel;
  private ShoppingList current;
  FragmentCreateShoppingListBinding binding;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    shoppingListViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
  }

  @Nullable
  @Override
  public View onCreateView(@NonNull final LayoutInflater inflater,
      @Nullable final ViewGroup container,
      @Nullable final Bundle savedInstanceState) {
    binding = FragmentCreateShoppingListBinding
        .inflate(inflater, container, false);
      binding.setFragment(this);
    return binding.getRoot();
  }

  public void cancelAction() {
    Navigation.findNavController(requireView()).navigateUp();
  }

  public void proceedFurther() {
    shoppingListViewModel.insert(new ShoppingList(binding.navigationCreateShoppingList.editTextDialogInputValue.getText().toString(), 1L));
    Navigation.findNavController(requireView())
        .navigate(CreateShoppingListFragmentDirections
            .actionCreateShoppingListFragmentToNavigationAddItem());
  }
}
