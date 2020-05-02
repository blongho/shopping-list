package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListGalleryAdapter;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.List;


public class ShoppingListGalleryFragment extends Fragment implements
    ShoppingListGalleryAdapter.OnShoppingListMenuItemClicked {

  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListGalleryBinding binding;
  private RecyclerView recyclerView;
  private ShoppingListGalleryAdapter adapter;

  private static final String TAG = "ShoppingListGalleryFrag";

  public ShoppingListGalleryFragment() {
    // Required empty public constructor
  }


  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    listViewModel = new ViewModelProvider(requireActivity()).get(ShoppingListViewModel.class);

  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListGalleryBinding.inflate(inflater, container, false);
    recyclerView = binding.galleryRecycler;

    recyclerView.setHasFixedSize(true);
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      final List<ShoppingList> shoppingLists = listViewModel
          .getShoppingListsByUserId(user.getId());
      for (final ShoppingList shoppingList : shoppingLists) {
        shoppingList
            .setItemCount(listViewModel.getItemsInShoppingList(shoppingList.getId()).size());
      }
      if (shoppingLists.size() > 1) {
        recyclerView
            .setLayoutManager(new GridLayoutManager(requireContext(), 2));
      } else {
        recyclerView
            .setLayoutManager(new GridLayoutManager(requireContext(), 1));
      }
      adapter.submitList(shoppingLists);

    });

    binding.setFragment(this);
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);

    binding.setLifecycleOwner(requireActivity());
  }

  @Override
  public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
    // todo implement actions when menu item in shopping list item is clicked
    AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList);
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_edit_name:
        final Bundle edit_bundle = new Bundle();
        edit_bundle.putString("command", "edit");
        edit_bundle.putString("list", shoppingList.getName());
        Navigation.findNavController(binding.getRoot())
            .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
        Toasty.info(binding.getRoot().getContext(), getString(R.string.editing) + " " + shoppingList.getName())
            .show();
        AppLogger.info(TAG, "Editing " + shoppingList.getName());
        break;
      case R.id.menu_shopping_list_delete:
        listViewModel.delete(shoppingList);
        if (shoppingList.isCurrent()) {
          listViewModel.setCurrentList(null);
        }
        Navigation.findNavController(binding.getRoot()).navigate(
            ShoppingListGalleryFragmentDirections.actionGlobalShoppingListGalleryFragment());
        Toasty.info(binding.getRoot().getContext(),
            shoppingList.getName() + " " + R.string.item_deleted).show();
        AppLogger.info(TAG, shoppingList.getName() + " deleted ");
        break;
      case R.id.menu_shopping_list_detail:
        shoppingList.setCurrent(true);
        listViewModel.setCurrentList(shoppingList);
        Navigation.findNavController(binding.getRoot())
            .navigate(ShoppingListGalleryFragmentDirections.actionGlobalNavigationShoppingList());
        AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
        break;


    }
  }

  public void addList() {
    final Bundle createBundle = new Bundle();
    createBundle.putString("command", "create");
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, createBundle);
    AppLogger.info(TAG, "Adding a new list item");
  }
}
