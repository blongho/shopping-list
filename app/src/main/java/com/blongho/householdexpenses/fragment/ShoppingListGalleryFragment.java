package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListGalleryAdapter;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.model.User;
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
    Log.i(TAG, "onCreate: ");
  }

  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    // Inflate the layout for this fragment
    binding = LayoutFragmentShoppingListGalleryBinding.inflate(inflater, container, false);
    recyclerView = binding.galleryRecycler;
    recyclerView
        .setLayoutManager(new GridLayoutManager(requireContext(), 1));
    recyclerView.setHasFixedSize(true);
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), new Observer<User>() {
      @Override
      public void onChanged(final User user) {
        final List<ShoppingList> shoppingLists = listViewModel
            .getShoppingListsByUserId(user.getId());
        for (final ShoppingList shoppingList : shoppingLists) {
          shoppingList
              .setItemCount(listViewModel.getItemsInShoppingList(shoppingList.getId()).size());
        }
        adapter.submitList(shoppingLists);
        Log.i(TAG, "onChanged: ");
      }
    });
    listViewModel.getCurrentList().observe(getViewLifecycleOwner(), new Observer<ShoppingList>() {
      @Override
      public void onChanged(final ShoppingList shoppingList) {
      }
    });
    binding.setFragment(this);
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);

    binding.setLifecycleOwner(requireActivity());
    Log.i(TAG, "onActivityCreated: ");
  }

  @Override
  public void onMenuSelected(final MenuItem item) {
    // todo implement actions when menu item in shopping list item is clicked
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_edit_name:
        Toasty.info(binding.getRoot().getContext(), "Editing list name").show();
        break;
      case R.id.menu_shopping_list_delete:
        Toasty.info(binding.getRoot().getContext(), "Deleting item").show();
        break;
      case R.id.menu_shopping_list_detail:
        Toasty.info(binding.getRoot().getContext(), "Going for details").show();
        break;


    }
  }

  public void addList(){
    Toasty.info(binding.getRoot().getContext(), "Adding a new list item").show();
  }
}
