package com.blongho.householdexpenses.fragment;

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
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.AdapterItem;
import com.blongho.householdexpenses.databinding.LayoutFragmentHomeBinding;
import com.blongho.householdexpenses.model.Item;
import com.blongho.householdexpenses.util.AppLogger;
import com.blongho.householdexpenses.viewmodel.ItemViewModel;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import java.util.List;

public class ShoppingListCompletedItemsFragment extends Fragment implements
    AdapterItem.OnItemClickListener {

  private static final String TAG = "FragmentHome";
  private ItemViewModel itemViewModel;
  private RecyclerView recyclerView;
  private AdapterItem adapterItem;
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentHomeBinding binding;

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    itemViewModel = new ViewModelProvider(requireActivity()).get(ItemViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity())
        .get(ShoppingListViewModel.class);

    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
  }

  public View onCreateView(@NonNull LayoutInflater inflater,
      ViewGroup container, Bundle savedInstanceState) {
    binding = LayoutFragmentHomeBinding.inflate(inflater, container, false);
    recyclerView = binding.navigationHome.recyclerView;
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
              final List<Item> notBought = Stream.of(items).filter(Item::isBought).toList();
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
    binding.fabHome.setVisibility(View.GONE);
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
  public void onItemClick(final Item item) {
    /*
    itemViewModel.setSelectedItem(item);
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_edit_item);

     */
  }
}
