package com.blongho.shoppinglist.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterItem;
import com.blongho.shoppinglist.controller.ShoppingListController;
import com.blongho.shoppinglist.databinding.LayoutFragmentHomeBinding;
import com.blongho.shoppinglist.fragment.AddItemBottomDialog.AddItemBottomSheetListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.service.DatabaseUpdateService;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.SwipeItemHelper;
import com.blongho.shoppinglist.util.SwipeItemHelper.Direction;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.snackbar.Snackbar;
import es.dmoral.toasty.Toasty;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class ShoppingListItemsFragment extends Fragment implements AdapterItem.OnItemClickListener,
    AddItemBottomSheetListener {

  private static final String TAG = "FragmentHome";
  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItem adapterItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentHomeBinding homeBinding;
  private AddItemBottomDialog  bottomSheet;
  private ShoppingListController listController;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listController = new ShoppingListController(listViewModel);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    homeBinding = LayoutFragmentHomeBinding.inflate(inflater, container, false);
    recyclerView = homeBinding.recyclerInclude.recyclerView;
    recyclerView
        .setLayoutManager(new LinearLayoutManager(requireContext().getApplicationContext()));
    adapterItem = new AdapterItem();
    adapterItem.setListener(this);
    recyclerView.setAdapter(adapterItem);
    recyclerView.setPreserveFocusAfterLayout(true);
    listViewModel.getItemsWithShoppingListId(listViewModel.getCurrentList().getValue().getId())
        .observe(getViewLifecycleOwner(), new Observer<List<Item>>() {
          @Override
          public void onChanged(final List<Item> items) {
            if (items.isEmpty()) {
              homeBinding.recyclerEmptyNote.setVisibility(View.VISIBLE);
            } else {
              homeBinding.recyclerEmptyNote.setVisibility(View.GONE);
            }
            adapterItem.submitList(
                Stream.of(items).filter(item -> !item.isBought() || !item.isDeleted()).toList());
          }
        });
   // enableLeftSwap();
    homeBinding.fabHome.setOnClickListener((View v) -> {
      bottomSheet.show(getChildFragmentManager(), "add_item_bottom_sheet");
/*
      if (homeBinding.getShoppingList() == null) {
        Navigation.findNavController(v)
            .navigate(R.id.action_global_navigation_create_shopping_list);
      } else {
        Navigation.findNavController(v)
            .navigate(R.id.action_global_navigation_add_item);
      }
       */

    });


    homeBinding.setLifecycleOwner(requireActivity());

    return homeBinding.getRoot();
  }


  @Override
  public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        // todo send user to authentication
        AppLogger.error(TAG, "onChanged: Current user is null");
        //Toasty.info(requireContext(), "Exiting because of authentication").show();
      }
      homeBinding.setUser(user);
    });
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(),
        shoppingList -> homeBinding.setShoppingList(shoppingList));

    bottomSheet = new AddItemBottomDialog();
    bottomSheet.setListener(this);
    bottomSheet.setCancelable(false);
    bottomSheet.show(getChildFragmentManager(), "add_item_bottom_sheet");
    homeBinding.setLifecycleOwner(requireActivity());
  }

  @Override
  public void onItemClick(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);
  }

   @Override
  public void onButtonClick(final String itemName, final String itemDescription) {
    processItem(itemName, itemDescription);
  }
  private void processItem(final String value, final String itemDescription) {
    new Handler(Looper.getMainLooper()).post(() -> {
      if (value.isEmpty()) {
        //binding.navigationAddItem.itemEditName.setError(getString(R.string
        // .error_item_name_empty));

        Toasty.warning(requireContext(), getString(R.string.error_item_name_empty)).show();
        return;
      }

      final Item it = new Item(value);
      it.setDescription(itemDescription);
      final ShoppingList list = homeBinding.getShoppingList();
      //  AppLogger.info(TAG, "ProcessItem Current list is " + list);
      if (!listController.isDuplicateItem(it.getName(), list.getId())) {
        itemViewModel.insert(it);
        list.setUpdatedAt(new Date());
        listViewModel.update(list);
        Toasty.success(requireContext(), it.getName() + " " + getString(R.string.info_inserted))
            .show();
        listViewModel.setCurrentList(list);
        DatabaseUpdateService
            .insert(requireActivity().getApplication(),
                list.getName(),
                it.getName());
        Navigation.findNavController(homeBinding.getRoot())
            .navigate(R.id.action_global_navigation_fragment_shopping_list_details);


      } else {
        Toasty.warning(requireContext(), getString(R.string.error_item_name_duplicate)).show();
      }
    });
  }
}
