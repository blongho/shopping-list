package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.AdapterItemShoppingMode;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListStoreModeBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import com.google.android.material.snackbar.Snackbar;


/**
 * A simple {@link Fragment} subclass. Use the {@link ShoppingListShopMode#newInstance} factory
 * method to create an instance of this fragment.
 */
public class ShoppingListShopMode extends Fragment implements
    AdapterItemShoppingMode.OnShoppingItemClicked {

  private static final String TAG = "ShoppingListShopMode";
  // TODO: Rename parameter arguments, choose names that match
  // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
  private static final String ARG_PARAM1 = "list";

  // TODO: Rename and change types of parameters
  private String currentList;

  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItemShoppingMode adapterItemShoppingMode;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListStoreModeBinding binding;

  public ShoppingListShopMode() {
    // Required empty public constructor
  }

  /**
   * Use this factory method to create a new instance of this fragment using the provided
   * parameters.
   *
   * @param listName Parameter 1.
   * @return A new instance of fragment ScreenSlideFragment.
   */
  public static ShoppingListShopMode newInstance(String listName) {
    ShoppingListShopMode fragment = new ShoppingListShopMode();
    Bundle args = new Bundle();
    args.putString(ARG_PARAM1, listName);
    fragment.setArguments(args);
    return fragment;
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListStoreModeBinding.inflate(inflater, container, false);
    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    recyclerView = binding.shopRecyclerview;
    recyclerView.setPreserveFocusAfterLayout(true);
    recyclerView
        .setLayoutManager(new LinearLayoutManager(requireContext().getApplicationContext()));
    adapterItemShoppingMode = new AdapterItemShoppingMode();
    adapterItemShoppingMode.setListener(this);
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
        binding.setShoppingList(shoppingList);
      }
    });

    listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
        .observe(getViewLifecycleOwner(),
            items -> {
              AppLogger.info(TAG, "Items in the list are {}" + items.size());
              adapterItemShoppingMode
                  .submitList(items);
            });
    recyclerView.setAdapter(adapterItemShoppingMode);

    binding.setLifecycleOwner(requireActivity());
  }

  @Override
  public void onItemClick(final Item item, final MenuItem menuItem) {
    switch (menuItem.getItemId()) {
      case R.id.menu_shop_item_delete:
        handleDelete(item);
        break;
      case R.id.menu_shop_item_edit:
        handleEdit();
        break;
      case R.id.menu_shop_item_done:
        handleDone(item);
        break;
      default:
        AppLogger.warn(TAG, "Unexpected menu choice");
    }
  }

  private void handleDelete(final Item item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      item.setHidden(true);
      itemViewModel.update(item);
      AppLogger.info(TAG, "Item has been deleted (hidden)");
      Snackbar.make(requireView(), item.getName() + getString(R.string.deleted),
          Snackbar.LENGTH_LONG).setAction(getString(R.string.undo), v -> {
        item.setHidden(false);
        itemViewModel.update(item);
      });
    });
  }

  private void handleEdit() {
    listViewModel.setCurrentList(binding.getShoppingList());
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);
  }

  private void handleDone(final Item item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      item.setBought(true);
      itemViewModel.update(item);
      AppLogger.info(TAG, "Item marked as completed");
      Snackbar.make(requireView(), item.getName() + getString(R.string.deleted),
          Snackbar.LENGTH_LONG).setAction(getString(R.string.undo), v -> {
        item.setBought(false);
        itemViewModel.update(item);
      });
    });
  }

}
