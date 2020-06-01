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
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.SearchView.OnQueryTextListener;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterListItems;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListCompletedItemsBinding;
import com.blongho.shoppinglist.interfaces.OnItemMenuClickListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.BannerAdsUtil;
import com.blongho.shoppinglist.util.ItemManager;
import com.blongho.shoppinglist.util.ShoppingListManager;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import java.util.List;

public class ShoppingListCompletedItemsFragment extends Fragment implements
    OnItemMenuClickListener {

  private static final String TAG = "FragmentHome";
  private AdapterListItems adapterCompleteItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListCompletedItemsBinding binding;
  private ItemViewModel itemViewModel;
  private ItemManager itemManager;
  private ShoppingListManager listManager;
  private BannerAdsUtil adsUtil;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    binding = LayoutFragmentShoppingListCompletedItemsBinding.inflate(inflater, container, false);
    final RecyclerView recyclerView = binding.recyclerInclude.recyclerView;

    recyclerView
        .setLayoutManager(new LinearLayoutManager(requireContext().getApplicationContext()));
    adapterCompleteItem = new AdapterListItems();
    adapterCompleteItem.setListener(this);
    recyclerView.setAdapter(adapterCompleteItem);
    recyclerView.setPreserveFocusAfterLayout(true);
    listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
        .observe(getViewLifecycleOwner(), items -> {
          final List<Item> notBought = Stream.of(items)
              .filter(Item::isBought)
              .filterNot(Item::isDeleted)
              .toList();
          if (notBought.isEmpty()) {
            binding.recyclerEmptyNote.setText(getString(R.string.no_completed_items,
                binding.getShoppingList().getName()));
            binding.recyclerEmptyNote.setVisibility(View.VISIBLE);

          } else {
            binding.recyclerEmptyNote.setVisibility(View.GONE);
            adapterCompleteItem.setItems(notBought);
          }
        });
    setHasOptionsMenu(true);
    adsUtil = new BannerAdsUtil(binding.adsContainer, requireContext());
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        // todo send user to authentication
        AppLogger.error(TAG, "onChanged: Current user is null");
        //Toasty.info(requireContext(), "Exiting because of authentication").show();
      }
      binding.setUser(user);
    });
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> binding.setShoppingList(shoppingList));
    itemManager = new ItemManager(itemViewModel, binding.getRoot());
    listManager = new ShoppingListManager(listViewModel, binding.getRoot());
    binding.setLifecycleOwner(requireActivity());
    binding.adsContainer.post(()->adsUtil.loadBanner());
  }


  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
    menu.removeItem(R.id.menu_shopping_delete_all);
    MenuItem search = menu.findItem(R.id.action_search);
    SearchView searchView = (SearchView) search.getActionView();
    searchView.setOnQueryTextListener(new OnQueryTextListener() {
      @Override
      public boolean onQueryTextSubmit(final String query) {
        return false;
      }

      @Override
      public boolean onQueryTextChange(final String newText) {
        adapterCompleteItem.getFilter().filter(newText);
        return false;
      }
    });
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(),
            binding.getShoppingList().printable(requireContext()),
            requireContext().getString(R.string.title_share_shopping_list_with_friends,
                binding.getShoppingList().getName()));
        return true;
      case R.id.menu_shopping_list_edit_name:
        listManager.renameList(binding.getShoppingList());
        return true;
      default:
        return super.onOptionsItemSelected(item);
    }
  }

  @Override
  public void OnItemMenuClicked(final Item item, final MenuItem menuItem) {
    if (menuItem.getItemId() == R.id.menu_shop_item_edit) {
      itemManager.editItem(item);
    }
  }
  @Override
  public void onPause() {
    adsUtil.pause();
    super.onPause();
  }

  @Override
  public void onResume() {
    adsUtil.resume();
    super.onResume();
  }

  @Override
  public void onDestroy() {
    adsUtil.destroy();
    super.onDestroy();
  }

}
