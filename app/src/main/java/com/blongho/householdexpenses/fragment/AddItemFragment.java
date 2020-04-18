package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.blongho.householdexpenses.databinding.FragmentAddItemBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.service.ShoppingListItemJointTable;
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
  private ShoppingListController listController;

  public AddItemFragment() {
    // Required empty public constructor
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);
    listController = new ShoppingListController(listViewModel);
  }


  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {

    // Inflate the layout for this fragment
    binding = FragmentAddItemBinding.inflate(inflater, container, false);
    setHasOptionsMenu(true);

    spinner = (Spinner) binding.navigationAddItem.itemEditCategory;
    final ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
        R.array.categories, android.R.layout.simple_spinner_item);
    adapter.setDropDownViewResource(android.R.layout.select_dialog_item);
    spinner.setAdapter(adapter);
    spinner.setOnItemSelectedListener(this);
    itemViewModel.getEditableItem().observe(getViewLifecycleOwner(), binding::setItem);
    itemController = new ItemController(binding.navigationAddItem, itemViewModel);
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
        new Observer<ShoppingList>() {
          @Override
          public void onChanged(final ShoppingList shoppingList) {
            if (shoppingList == null) {
              Navigation.findNavController(requireView())
                  .navigate(AddItemFragmentDirections
                      .actionNavigationAddItemToNavigationCreateShoppingList());
            }
            binding.setCurrentList(shoppingList);
          }
        });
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
      if (!itemController.isValid()) {
        return;
      }
      final Item it = binding.getItem();
      final ShoppingList list = binding.getCurrentList();
      if (!listController.isDuplicateItem(it.getName(), list.getId())) {
        itemViewModel.insert(it);
        Toasty.success(requireContext(), it.getName() + " " + getString(R.string.info_inserted))
            .show();
        ShoppingListItemJointTable
            .insert(requireActivity().getApplication(),
                list.getName(),
                it.getName());
        Navigation.findNavController(requireView()).navigateUp();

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

}
