package com.blongho.householdexpenses.fragment;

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
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.adapter.ShoppingListGalleryAdapter;
import com.blongho.householdexpenses.adapter.ShoppingListGalleryAdapter.ShoppingListItemListener;
import com.blongho.householdexpenses.databinding.LayoutFragmentShoppingListGalleryBinding;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.blongho.householdexpenses.viewmodel.UserViewModel;
import es.dmoral.toasty.Toasty;
import java.util.List;


public class ShoppingListGalleryFragment extends Fragment implements
    ShoppingListItemListener {

  private static final String TAG = "ShoppingListGalleryFrag";
  private ShoppingListViewModel listViewModel;
  private UserViewModel userViewModel;
  private LayoutFragmentShoppingListGalleryBinding binding;
  private RecyclerView recyclerView;
  private ShoppingListGalleryAdapter adapter;
  private ShoppingList currentList;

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
    AppLogger.info("Listo", TAG + " called");

    recyclerView.setHasFixedSize(true);
    recyclerView.setItemAnimator(new DefaultItemAnimator());
    recyclerView
        .setLayoutManager(new GridLayoutManager(requireContext(), 1));
    adapter = new ShoppingListGalleryAdapter();
    recyclerView.setAdapter(adapter);
    adapter.setListener(this);
    userViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
      if (user == null) {
        Navigation.findNavController(requireView())
            .navigate(R.id.action_global_navigation_login_fragment);

        // Navigation.findNavController(requireView()).navigate(R.id.action_global_navigation_auth);
        return;
      }
      final List<ShoppingList> shoppingLists = listViewModel
          .getShoppingListsByUserId(user.getId());
      if (shoppingLists.isEmpty()) {
        binding.galleryNoShoppingList.setVisibility(View.VISIBLE);
        binding.galleryNoShoppingList.setOnClickListener(v -> addList());
      } else {
        binding.galleryNoShoppingList.setVisibility(View.GONE);
      }
      adapter.submitList(Stream.of(shoppingLists).filter(list -> !list.isHidden()).toList());
    });

    binding.setFragment(this);
    binding.setLifecycleOwner(requireActivity());
    setHasOptionsMenu(true);
    return binding.getRoot();
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
  }

  @Override
  public void onCreateOptionsMenu(@NonNull final Menu menu, @NonNull final MenuInflater inflater) {
    inflater.inflate(R.menu.menu_settings, menu);
    super.onCreateOptionsMenu(menu, inflater);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull final MenuItem item) {
    if (item.getItemId() == R.id.navigation_settings_root) {
      Navigation.findNavController(requireView())
          .navigate(R.id.action_global_navigation_settings_root);
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  public void onMenuSelected(@NonNull final ShoppingList shoppingList, final MenuItem item) {
    AppLogger.info(TAG, "onMenuSelected: shopping list is " + shoppingList);
    listViewModel.setCurrentList(shoppingList);
    switch (item.getItemId()) {
      case R.id.menu_shopping_list_edit_name:
        editShoppingListName(shoppingList);
        break;
      case R.id.menu_shopping_list_delete:
        deleteList(shoppingList);
        break;
      case R.id.menu_shopping_list_share:
        AppUtils.shareTextToOtherApps(requireContext(), shoppingList.printable(requireContext()));
        break;
      case R.id.menu_shopping_list_details:
        detailsMode(shoppingList);
        break;
    }
  }

  /**
   * A Card has been clicked. Pass on the ShoppingList and do something with it
   *
   * @param shoppingList the ShoppingList card clicked
   */
  @Override
  public void onCardClicked(final ShoppingList shoppingList) {
    showDetails(shoppingList);
  }

  private void showDetails(final ShoppingList shoppingList) {
    listViewModel.setCurrentList(shoppingList);
    detailsMode(shoppingList);
    AppLogger.info(TAG, "Going for details of " + shoppingList.getName());
  }

  public void addList() {
    final Bundle createBundle = new Bundle();
    createBundle.putString("command", "create");
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, createBundle);
    AppLogger.info(TAG, "Adding a new list item");
  }


  private void editShoppingListName(final ShoppingList shoppingList) {
    final Bundle edit_bundle = new Bundle();
    edit_bundle.putString("command", "edit");
    edit_bundle.putString("list", shoppingList.getName());
    Navigation.findNavController(binding.getRoot())
        .navigate(R.id.action_global_navigation_create_shopping_list, edit_bundle);
    AppLogger.info(TAG, "Editing " + shoppingList.getName());
  }

  private void deleteList(final ShoppingList shoppingList) {
    shoppingList.setHidden(true);
    listViewModel.update(shoppingList);
    if (shoppingList.isCurrent()) {
      listViewModel.setCurrentList(null);
    }
    Navigation.findNavController(binding.getRoot()).navigate(
        ShoppingListGalleryFragmentDirections.actionGlobalShoppingListGalleryFragment());
    Toasty.info(binding.getRoot().getContext(),
        shoppingList.getName() + " " + R.string.deleted).show();
    AppLogger.info(TAG, shoppingList.getName() + " deleted ");
  }

  private void detailsMode(final ShoppingList shoppingList) {
    Bundle bundle = new Bundle();
    bundle.putString("list", shoppingList.getName());
    Navigation.findNavController(requireView())
        .navigate(R.id.action_global_navigation_fragment_shopping_list_details, bundle);
  }

}
