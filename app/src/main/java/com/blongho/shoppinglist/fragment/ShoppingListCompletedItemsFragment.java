package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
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
import com.blongho.shoppinglist.adapter.AdapterItem;
import com.blongho.shoppinglist.databinding.LayoutFragmentShoppingListCompletedItemsBinding;
import com.blongho.shoppinglist.model.Item;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.viewmodel.ShoppingListViewModel;
import com.blongho.shoppinglist.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import java.util.List;

public class ShoppingListCompletedItemsFragment extends Fragment implements
    AdapterItem.OnItemClickListener {

  private static final String TAG = "FragmentHome";
  private AdapterItem adapterItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListCompletedItemsBinding binding;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    binding = LayoutFragmentShoppingListCompletedItemsBinding.inflate(inflater, container, false);
    final RecyclerView recyclerView = binding.recyclerView;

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
            final List<Item> notBought = Stream.of(items).filter(Item::isBought)
                .filterNot(Item::isDeleted)
                .toList();
            if (notBought.isEmpty()) {
              binding.recyclerEmptyNote.setText(getString(R.string.no_completed_items,
                  binding.getShoppingList().getName()));
              binding.recyclerEmptyNote.setVisibility(View.VISIBLE);

            } else {
              binding.recyclerEmptyNote.setVisibility(View.GONE);
              adapterItem.submitList(notBought);
            }

          }


        });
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

    BottomSheetBehavior bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet);
  }


  @Override
  public void onItemClick(final Item item) {
    /*
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);

     */
  }
}
