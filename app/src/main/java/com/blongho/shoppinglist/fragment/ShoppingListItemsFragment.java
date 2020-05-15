package com.blongho.shoppinglist.fragment;

import android.graphics.Color;
import android.os.Bundle;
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
import com.blongho.shoppinglist.databinding.LayoutFragmentHomeBinding;
import com.blongho.shoppinglist.fragment.AddItemBottomDialog.AddItemBottomSheetListener;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.SwipeItemHelper;
import com.blongho.shoppinglist.util.SwipeItemHelper.Direction;
import com.blongho.shoppinglist.viewmodel.ItemViewModel;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.snackbar.Snackbar;
import java.util.Collections;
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

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);
    AddItemBottomDialog  bottomSheet = new AddItemBottomDialog();
    bottomSheet.setListener(this::onButtonClick);
    bottomSheet.show(getChildFragmentManager(), "add_item_bottom_sheet");

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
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
      if (homeBinding.getShoppingList() == null) {
        Navigation.findNavController(v)
            .navigate(R.id.action_global_navigation_create_shopping_list);
      } else {
        Navigation.findNavController(v)
            .navigate(R.id.action_global_navigation_add_item);
      }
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
    homeBinding.setLifecycleOwner(requireActivity());


  }

  @Override
  public void onItemClick(final Item item) {
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);
  }

  private void enableLeftSwap() {
    final SwipeItemHelper swipeItemHelper = new SwipeItemHelper(
        requireActivity().getApplicationContext(), Direction.LEFT) {
      @Override
      public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {
        final int position = viewHolder.getAdapterPosition();
        final Item item = adapterItem.getItemAt(position);
        itemViewModel.delete(item);
        adapterItem.notifyItemRemoved(position);

        Snackbar snackbar = Snackbar
            .make(requireView(), item.getName() + " deleted", Snackbar.LENGTH_LONG);
        snackbar.setAction("UNDO", v -> itemViewModel.insert(item));
        snackbar.setActionTextColor(Color.YELLOW);
        snackbar.setBackgroundTint(getResources().getColor(R.color.colorError));
        snackbar.show();
      }
    };
    ItemTouchHelper touchHelper = new ItemTouchHelper(swipeItemHelper);
    touchHelper.attachToRecyclerView(recyclerView);
  }

  private void enableSwipeRight() {

    ItemTouchHelper touchHelper = new ItemTouchHelper(
        new SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
          @Override
          public boolean onMove(@NonNull final RecyclerView recyclerView,
              @NonNull final ViewHolder viewHolder,
              @NonNull final ViewHolder target) {
            int from = viewHolder.getAdapterPosition();
            int to = target.getAdapterPosition();
            final List<Item> items = adapterItem.getCurrentList();
            Collections.swap(items, from, to);
            adapterItem.notifyItemMoved(from, to);
            return false;
          }

          @Override
          public void onSwiped(@NonNull final ViewHolder viewHolder, final int direction) {

          }
        });

    touchHelper.attachToRecyclerView(recyclerView);
  }


  @Override
  public void onButtonClick(final String itemName, final String itemDescription) {
    Item item = new Item(itemName);
    item.setDescription(itemDescription);
    itemViewModel.insert(item);
  }
}
