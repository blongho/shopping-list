package com.blongho.shoppinglist.fragment;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.adapter.AdapterItemShoppingMode;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListStoreModeBinding;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;


public class ShoppingListShopMode extends Fragment implements
    AdapterItemShoppingMode.OnShoppingItemClicked {

  private static final String TAG = "ShoppingListShopMode";


  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItemShoppingMode adapterItemShoppingMode;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListStoreModeBinding binding;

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

    binding.setLifecycleOwner(requireActivity());
  }

  @Override
  public void onItemClick(final Item item) {
    handleDone(item);
  }

  private void handleDone(final Item item) {
    new Handler(Looper.getMainLooper()).post(() -> {
      item.setBought(true);
      itemViewModel.update(item);
      AppLogger.info(TAG, "Item marked as completed");
      Snackbar.make(requireView(), item.getName() + getString(R.string.bought),
          Snackbar.LENGTH_LONG).setAction(getString(R.string.undo), v -> {
        item.setBought(false);
        itemViewModel.update(item);
      });
    });
  }

}
