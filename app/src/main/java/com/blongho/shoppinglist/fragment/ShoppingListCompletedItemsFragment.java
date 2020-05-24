package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterCompleteItem;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListCompletedItemsBinding;
import com.blongho.shoppinglist.interfaces.OnItemContextMenuListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import java.util.List;

public class ShoppingListCompletedItemsFragment extends Fragment implements
    OnItemContextMenuListener {

  private static final String TAG = "FragmentHome";
  private AdapterCompleteItem adapterCompleteItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListCompletedItemsBinding binding;
  private ItemViewModel itemViewModel;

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
    final RecyclerView recyclerView = binding.recyclerView;

    recyclerView
        .setLayoutManager(new LinearLayoutManager(requireContext().getApplicationContext()));
    adapterCompleteItem = new AdapterCompleteItem();
    adapterCompleteItem.setListener(this);
    recyclerView.setAdapter(adapterCompleteItem);
    recyclerView.setPreserveFocusAfterLayout(true);
    listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
        .observe(getViewLifecycleOwner(), new Observer<List<Item>>() {
          @Override
          public void onChanged(final List<Item> items) {
            final List<Item> notBought = Stream.of(items).filter(Item::isBought)
                .filterNot(Item::isDeleted)
                .toList();
            if (notBought.isEmpty()) {
              binding.recyclerEmptyNote.setText(getString(R.string.no_completed_items,
                  binding.getShoppingList().getName()));
              binding.recyclerEmptyNote.setVisibility(View.VISIBLE);

            } else {
              binding.recyclerEmptyNote.setVisibility(View.GONE);
              adapterCompleteItem.submitList(notBought);
            }

          }


        });
    setHasOptionsMenu(true);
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
    binding.setLifecycleOwner(requireActivity());

  }


  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_shopping_list, menu);
    menu.removeItem(R.id.menu_shopping_delete_all);
    menu.removeItem(R.id.menu_shopping_complete_all);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_share:
        shareList();
        return true;
      case R.id.menu_shopping_list_edit_name:
        renameList();
        return true;
      default:
        return super.onOptionsItemSelected(item);
    }
  }

  private void renameList() {
    new Handler(Looper.getMainLooper()).post(() -> {
      final Bundle edit_bundle = new Bundle();
      edit_bundle.putString("command", "edit");
      edit_bundle.putString("list", binding.getShoppingList().getName());
      listViewModel.setCurrentList(binding.getShoppingList());
      Navigation.findNavController(binding.getRoot())
          .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
      AppLogger.info(TAG, "Editing " + binding.getShoppingList().getName());
    });
  }

  private void shareList() {
    new Handler(Looper.getMainLooper()).post(() -> {
      AppUtils.shareTextToOtherApps(requireContext(),
          binding.getShoppingList().printable(requireContext()),
          getString(R.string.title_share_shopping_list_with_friends,
              binding.getShoppingList().getName()));
    });
  }

  @Override
  public void onItemClick(final Item item, final MenuItem menuItem) {
    if (menuItem.getItemId() == R.id.menu_shop_item_edit) {
      editItem(item);
    }

  }

  private void editItem(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);
  }

}
