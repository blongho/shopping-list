package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterItemShoppingMode;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListStoreModeBinding;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import java.util.List;


public class ShoppingListShopMode extends Fragment implements
    OnItemMenuClickListener {

  private static final String TAG = "ShoppingListShopMode";
  private ItemManager itemManager;

  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItemShoppingMode adapterItemShoppingMode;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListStoreModeBinding binding;
  private ShoppingListManager listManager;

  public ShoppingListShopMode() {
    // Required empty public constructor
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
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListStoreModeBinding.inflate(inflater, container, false);

    return binding.getRoot();
  }

  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    recyclerView = binding.recyclerInclude.recyclerView;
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
              if (items.isEmpty()) {
                binding.shopRecyclerEmptyNote.setVisibility(View.VISIBLE);
              } else {
                binding.shopRecyclerEmptyNote.setVisibility(View.GONE);
                AppLogger.info(TAG, "Items in the list are " + items.size());
                final List<Item> notBought =
                    Stream.of(items)
                        .filterNot(Item::isBought)
                        .filterNot(Item::isDeleted)
                        .toList();
                if (notBought.isEmpty()) {
                  binding.shopRecyclerEmptyNote.setText(getString(R.string.all_items_bought,
                      binding.getShoppingList().getName()));
                  binding.shopRecyclerEmptyNote.setVisibility(View.VISIBLE);
                }
                adapterItemShoppingMode
                    .submitList(notBought);
              }

            });
    recyclerView.setAdapter(adapterItemShoppingMode);
    setHasOptionsMenu(true);
    listManager = new ShoppingListManager(listViewModel, binding.getRoot());
    itemManager = new ItemManager(itemViewModel, binding.getRoot());
    binding.setLifecycleOwner(requireActivity());
  }

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_share:
        shareList();
        return true;
      case R.id.menu_shopping_list_edit_name:
        listManager.renameList(binding.getShoppingList());
        return true;
        /*
      case R.id.menu_shopping_complete_all:
        completeAllItems();
        return true;
         */
      default:
        return super.onOptionsItemSelected(item);
    }
  }

  private void shareList() {
    AppUtils.shareTextToOtherApps(requireContext(),
        binding.getShoppingList().printable(requireContext()),
        requireContext().getString(R.string.title_share_shopping_list_with_friends,
            binding.getShoppingList().getName()));
  }


  @Override
  public void OnItemMenuClicked(final Item item, final MenuItem menuItem) {
    switch (menuItem.getItemId()) {
      case R.id.menu_shop_item_edit:
        itemManager.editItem(item);
        break;
      case R.id.menu_shop_item_delete:
        itemManager.deleteItem(item);
        break;
      case R.id.menu_shop_item_done:
        itemManager.markItemComplete(item);
        break;
    }
  }
}
